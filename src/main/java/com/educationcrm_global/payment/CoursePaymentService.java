package com.educationcrm_global.payment;

import com.educationcrm_global.auth.AccountPrincipal;
import com.educationcrm_global.dto.CrmDtos.VerifiedOrder;
import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.repository.CourseRepository;
import com.educationcrm_global.repository.OrdersRepository;
import com.educationcrm_global.service.OrderService;
import com.educationcrm_global.service.impl.CrmAccess;
import com.educationcrm_global.payment.PaymentDtos.*;
import com.educationcrm_global.payment.PaymentStore.Intent;
import com.fasterxml.jackson.databind.JsonNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Service
@ConditionalOnProperty(name="crm.payment.enabled", havingValue="true")
public class CoursePaymentService {
    private static final Logger LOG=LoggerFactory.getLogger(CoursePaymentService.class);
    private final PaymentStore store;
    private final RazorpayGateway gateway;
    private final CourseRepository courses;
    private final OrdersRepository orders;
    private final OrderService orderService;
    private final CrmAccess access;

    public CoursePaymentService(PaymentStore store,RazorpayGateway gateway,CourseRepository courses,
            OrdersRepository orders,OrderService orderService,CrmAccess access) {
        this.store=store;this.gateway=gateway;this.courses=courses;this.orders=orders;this.orderService=orderService;this.access=access;
    }

    @Transactional(rollbackFor=Exception.class)
    public CheckoutResponse checkout(CheckoutRequest input) {
        if(input==null || input.courseId()==null) throw bad("Course ID is required");
        AccountPrincipal principal=access.require(UserRole.STUDENT);
        String email=access.actor(UserRole.STUDENT);
        var existing=store.lockPair(principal.id(),input.courseId());
        if(existing.isPresent()) return reconcile(existing.get());
        var course=courses.findById(input.courseId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Course not found"));
        if(orders.existsByUserEmailAndCourseName(email,course.getName()))
            return new CheckoutResponse(null,"CONFIRMED",null,null,null,"INR",course.getName(),"Course already purchased");
        long paise=toPaise(course.getDiscountedPrice());
        store.insert(principal.id(),course.getId(),email,course.getName(),paise);
        Intent intent=store.lockPair(principal.id(),course.getId()).orElseThrow();
        return reconcile(intent);
    }

    @Transactional(rollbackFor=Exception.class)
    public CheckoutResponse verify(VerifyRequest input) {
        if(input==null || input.checkoutId()==null) throw bad("Checkout ID required");
        Intent i=owned(input.checkoutId());
        if(i.orderId()==null || !i.orderId().equals(input.razorpayOrderId()) ||
            !gateway.verifyCheckout(i.orderId(),input.razorpayPaymentId(),input.razorpaySignature()))
            throw bad("Invalid payment signature or order");
        CheckoutResponse result=reconcile(i);
        // A genuine success callback can arrive before the provider's capture/status update.
        // In that window the browser must wait rather than immediately offer another attempt.
        return "PENDING".equals(result.status())
            ? response(i,"PROCESSING",null,"Payment callback verified; waiting for capture. Do not pay again.")
            : result;
    }

    @Transactional(rollbackFor=Exception.class)
    public CheckoutResponse status(UUID id) { return reconcile(owned(id)); }

    private Intent owned(UUID id) {
        UUID student=access.require(UserRole.STUDENT).id();
        return store.lockId(id).filter(i->student.equals(i.studentId()))
            .orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Checkout not found"));
    }

    @Transactional(rollbackFor=Exception.class)
    public void webhook(String orderId) {
        var found=store.lockGateway(orderId);
        if(found.isPresent()) reconcile(found.get());
    }

    @Transactional(rollbackFor=Exception.class)
    public void scheduledCheck(UUID id) {
        store.lockDue(id).ifPresent(this::reconcile);
    }

    // A separate transaction after a failed reconciliation keeps the queue retryable.
    @Transactional
    public void defer(UUID id) { store.defer(id); }

    private CheckoutResponse reconcile(Intent i) {
        if("CONFIRMED".equals(i.state())) return response(i,"CONFIRMED",null,"Course purchased");
        if("REVIEW".equals(i.state())) return response(i,"REVIEW",null,"Payment requires support review. Do not pay again.");
        if(i.orderId()==null) {
            // No browser can pay until the order ID and transaction are committed.
            String order=gateway.createOrder(i.amount(),i.id().toString());
            store.bind(i.id(),order);
            return response(i,"PENDING",order,"Ready for payment");
        }
        boolean authorized=false, refunded=false;
        for(JsonNode payment:gateway.payments(i.orderId())) {
            String state=payment.path("status").asText();
            if("authorized".equals(state)) authorized=true;
            if("refunded".equals(state)) {
                refunded=true;
                continue;
            }
            if(!"captured".equals(state)) continue;
            String payId=payment.path("id").asText();
            if(!RazorpayGateway.validPaymentId(payId) ||
                !i.orderId().equals(payment.path("order_id").asText()) ||
                payment.path("amount").asLong(-1)!=i.amount() ||
                !"INR".equals(payment.path("currency").asText()) ||
                payment.path("amount_refunded").asLong(-1)!=0) {
                store.review(i.id());
                LOG.error("Captured payment requires review checkoutId={}",i.id());
                return response(i,"REVIEW",null,"Payment requires support review. Do not pay again.");
            }
            // Check against legacy/manual purchases before booking a second entitlement.
            if(orders.existsByUserEmailAndCourseName(i.email(),i.course()) && orders.findByOrderId(i.orderId()).isEmpty()) {
                store.review(i.id());
                LOG.error("Existing purchase conflicts with captured payment checkoutId={}",i.id());
                return response(i,"REVIEW",null,"Payment requires support review. Do not pay again.");
            }
            // Existing order service joins this transaction. Any exception rolls back BOTH writes.
            orderService.storeUserOrders(new VerifiedOrder(i.orderId(),payId,i.email(),i.course(),
                BigDecimal.valueOf(i.amount(),2),LocalDateTime.now(ZoneOffset.UTC),null));
            store.confirm(i.id(),payId);
            return response(i,"CONFIRMED",null,"Payment verified and course purchased");
        }
        if(refunded && !authorized) {
            store.review(i.id());
            return response(i,"REVIEW",null,"Payment was refunded or requires review; contact support");
        }
        store.defer(i.id());
        return response(i,authorized?"PROCESSING":"PENDING",authorized?null:i.orderId(),
            authorized?"Payment is authorized, waiting for capture. Do not pay again.":"Payment not captured. You can safely resume checkout.");
    }

    private CheckoutResponse response(Intent i,String state,String order,String message) {
        return new CheckoutResponse(i.id(),state,order,order==null?null:gateway.keyId(),i.amount(),"INR",i.course(),message);
    }
    static long toPaise(String price) {
        try {
            long value=new BigDecimal(price).movePointRight(2).longValueExact();
            if(value<100 || value>100000000) throw new ArithmeticException();
            return value;
        } catch(ArithmeticException|NumberFormatException|NullPointerException ex) { throw bad("Course price is outside the supported payment range"); }
    }
    private static ResponseStatusException bad(String reason) { return new ResponseStatusException(HttpStatus.BAD_REQUEST,reason); }
}
