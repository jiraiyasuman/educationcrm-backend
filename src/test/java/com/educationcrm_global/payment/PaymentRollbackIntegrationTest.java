package com.educationcrm_global.payment;

import com.educationcrm_global.auth.AccountPrincipal;
import com.educationcrm_global.dto.CrmDtos.VerifiedOrder;
import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.repository.CourseRepository;
import com.educationcrm_global.repository.OrdersRepository;
import com.educationcrm_global.service.OrderService;
import com.educationcrm_global.service.impl.CrmAccess;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.transaction.annotation.EnableTransactionManagement;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * Isolated real-PostgreSQL rollback/commit test with mocked Razorpay.
 * No production DB, application context secrets or external payment calls.
 * The order writer is a JDBC stand-in for the existing transactional JPA order service.
 */
@Testcontainers(disabledWithoutDocker = true)
class PaymentRollbackIntegrationTest {
    @Container
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    @Configuration(proxyBeanMethods = false)
    @EnableTransactionManagement
    static class TxConfig {}

    @Test
    void capturedPaymentWithFailedLocalWriteRollsBackThenReconcilesExactlyOnce() throws Exception {
        var ds = new DriverManagerDataSource(postgres.getJdbcUrl(),postgres.getUsername(),postgres.getPassword());
        var jdbc = new JdbcTemplate(ds);
        new ResourceDatabasePopulator(
            new ClassPathResource("db/migration/V1__initial_crm_schema.sql"),
            new ClassPathResource("db/migration/V3__razorpay_checkout.sql")).execute(ds);
        UUID student = UUID.randomUUID(), course = UUID.randomUUID();
        jdbc.update("INSERT INTO student(id,name,email,password) VALUES (?,?,?,?)",student,"Test Student","student@example.com","not-a-real-login");
        jdbc.update("""
            INSERT INTO course(id,created_at,updated_at,created_by,updated_by,name,description,original_price,discounted_price,updated_on,image_url)
            VALUES (?,now(),now(),'test','test','Java','Test course','3200','3200','test','test')
            """,course);

        var gateway=mock(RazorpayGateway.class);
        var courses=mock(CourseRepository.class);
        var orders=mock(OrdersRepository.class);
        var orderService=mock(OrderService.class);
        var access=mock(CrmAccess.class);
        var store=new PaymentStore(jdbc);
        store.insert(student,course,"student@example.com","Java",320000L);
        UUID id=store.lockPair(student,course).orElseThrow().id();
        store.bind(id,"order_test");
        when(access.require(UserRole.STUDENT)).thenReturn(
            new AccountPrincipal(student,UserRole.STUDENT,"test",Instant.now().plusSeconds(900)));
        when(gateway.payments("order_test")).thenReturn(new ObjectMapper().readTree("""
            [{"id":"pay_test","status":"captured","order_id":"order_test","amount":320000,"currency":"INR","amount_refunded":0}]
            """));

        AtomicBoolean failAfterInsert=new AtomicBoolean(true);
        when(orderService.storeUserOrders(any())).thenAnswer(invocation->{
            VerifiedOrder v=invocation.getArgument(0);
            jdbc.update("""
                INSERT INTO orders(created_at,updated_at,created_by,updated_by,course_name,course_amount,user_email,payment_id,order_id)
                VALUES (now(),now(),'test','test',?,?,?,?,?)
                """,v.courseName(),v.paidAmount().toPlainString(),v.studentEmail(),v.paymentId(),v.orderId());
            if(failAfterInsert.get())throw new IllegalStateException("Simulated interruption after DB insert");
            return null;
        });

        try(var context=new AnnotationConfigApplicationContext()){
            context.getEnvironment().getPropertySources().addFirst(new org.springframework.core.env.MapPropertySource(
                "payment-test",java.util.Map.of("crm.payment.enabled","true")));
            context.register(TxConfig.class);
            context.registerBean(javax.sql.DataSource.class,()->ds);
            context.registerBean("transactionManager",DataSourceTransactionManager.class,()->new DataSourceTransactionManager(ds));
            context.registerBean(CoursePaymentService.class,()->new CoursePaymentService(store,gateway,courses,orders,orderService,access));
            context.refresh();
            var service=context.getBean(CoursePaymentService.class);
            assertThrows(IllegalStateException.class,()->service.status(id));
            assertEquals(0L,jdbc.queryForObject("SELECT count(*) FROM orders",Long.class));
            assertEquals("PENDING",jdbc.queryForObject("SELECT state FROM course_payment WHERE id=?",String.class,id));

            failAfterInsert.set(false);
            service.webhook("order_test");
            assertEquals("CONFIRMED",service.status(id).status());
            service.webhook("order_test");
            assertEquals(1L,jdbc.queryForObject("SELECT count(*) FROM orders",Long.class));
            assertEquals("CONFIRMED",jdbc.queryForObject("SELECT state FROM course_payment WHERE id=?",String.class,id));
            verify(orderService,times(2)).storeUserOrders(any());
        }
    }
}
