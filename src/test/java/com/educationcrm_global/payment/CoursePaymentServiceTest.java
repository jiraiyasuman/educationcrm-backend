package com.educationcrm_global.payment;

import com.educationcrm_global.auth.AccountPrincipal;
import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.repository.*;
import com.educationcrm_global.service.OrderService;
import com.educationcrm_global.service.impl.CrmAccess;
import com.educationcrm_global.payment.PaymentStore.Intent;
import com.educationcrm_global.payment.PaymentDtos.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.UUID;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class CoursePaymentServiceTest {
    private final PaymentStore store=mock(PaymentStore.class);
    private final RazorpayGateway gateway=mock(RazorpayGateway.class);
    private final CourseRepository courses=mock(CourseRepository.class);
    private final OrdersRepository orders=mock(OrdersRepository.class);
    private final OrderService orderService=mock(OrderService.class);
    private final CrmAccess access=mock(CrmAccess.class);
    private final CoursePaymentService service=new CoursePaymentService(store,gateway,courses,orders,orderService,access);
    private final UUID student=UUID.randomUUID(), course=UUID.randomUUID(), id=UUID.randomUUID();
    private final Intent intent=new Intent(id,student,course,"student@example.com","Java",320000,"order_abc",null,"PENDING");
    private void owned() {
        when(access.require(UserRole.STUDENT)).thenReturn(new AccountPrincipal(student,UserRole.STUDENT,"jti",Instant.now().plusSeconds(900)));
        when(store.lockId(id)).thenReturn(Optional.of(intent));
    }
    @Test void amountIsExactAndHmacRejectsTampering() {
        assertEquals(320001,CoursePaymentService.toPaise("3200.01"));
        assertThrows(RuntimeException.class,()->CoursePaymentService.toPaise("3200.001"));
        assertTrue(RazorpayGateway.verifyHmac("key","The quick brown fox jumps over the lazy dog".getBytes(java.nio.charset.StandardCharsets.UTF_8),
            "f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8"));
        assertFalse(RazorpayGateway.verifyHmac("key",new byte[]{1},"f7bc83f430538424b13298e6aa6fb143ef4d59a14946175997479dbc2d1a3cd8"));
    }
    @Test void pendingAndAuthorizedDoNotFulfill() throws Exception {
        owned();
        when(gateway.payments("order_abc")).thenReturn(new ObjectMapper().readTree("[]"));
        assertEquals("PENDING",service.status(id).status());
        when(gateway.payments("order_abc")).thenReturn(new ObjectMapper().readTree("[{\"status\":\"authorized\"}]"));
        assertEquals("PROCESSING",service.status(id).status());
        verifyNoInteractions(orderService);
    }
    @Test void capturedMustBeCorrectAndFulfillmentPrecedesConfirmation() throws Exception {
        owned();
        when(gateway.payments("order_abc")).thenReturn(new ObjectMapper().readTree("""
            [{"id":"pay_abc","status":"captured","order_id":"order_abc","amount":320000,"currency":"INR","amount_refunded":0}]
            """));
        assertEquals("CONFIRMED",service.status(id).status());
        var sequence=inOrder(orderService,store);
        sequence.verify(orderService).storeUserOrders(any());
        sequence.verify(store).confirm(id,"pay_abc");
    }
    @Test void fulfillmentFailureDoesNotMarkConfirmed() throws Exception {
        owned();
        when(gateway.payments("order_abc")).thenReturn(new ObjectMapper().readTree("""
            [{"id":"pay_abc","status":"captured","order_id":"order_abc","amount":320000,"currency":"INR","amount_refunded":0}]
            """));
        when(orderService.storeUserOrders(any())).thenThrow(new IllegalStateException("simulated database failure"));
        assertThrows(IllegalStateException.class,()->service.status(id));
        verify(store,never()).confirm(any(),any());
    }
    @Test void wrongSignatureAndWrongStudentAreRejected() {
        owned();
        assertThrows(RuntimeException.class,()->service.verify(new VerifyRequest(id,"order_abc","pay_abc","bad")));
        verify(gateway,never()).payments(any());
        when(access.require(UserRole.STUDENT)).thenReturn(new AccountPrincipal(UUID.randomUUID(),UserRole.STUDENT,"jti",Instant.now().plusSeconds(900)));
        assertThrows(RuntimeException.class,()->service.status(id));
    }
}
