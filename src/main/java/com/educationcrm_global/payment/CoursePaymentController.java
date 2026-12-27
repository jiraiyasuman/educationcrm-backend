package com.educationcrm_global.payment;

import com.educationcrm_global.payment.PaymentDtos.*;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.io.IOException;
import java.util.UUID;

@RestController
@ConditionalOnProperty(name="crm.payment.enabled",havingValue="true")
public class CoursePaymentController {
    private final CoursePaymentService service;
    private final RazorpayGateway gateway;
    private final ObjectMapper mapper;
    public CoursePaymentController(CoursePaymentService service,RazorpayGateway gateway,ObjectMapper mapper) {
        this.service=service;this.gateway=gateway;this.mapper=mapper;
    }
    @PostMapping("/api/v1/student/payments/checkout")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CheckoutResponse> checkout(@RequestBody CheckoutRequest input) {
        return response(service.checkout(input));
    }
    @PostMapping("/api/v1/student/payments/verify")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CheckoutResponse> verify(@RequestBody VerifyRequest input) {
        return response(service.verify(input));
    }
    @PostMapping("/api/v1/student/payments/{id}/status")
    @PreAuthorize("hasRole('STUDENT')")
    public ResponseEntity<CheckoutResponse> status(@PathVariable("id") UUID id) { return response(service.status(id)); }

    // No browser bearer token on provider webhooks; validate raw bytes instead.
    @PostMapping(value="/api/v1/payments/razorpay/webhook",consumes=MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<Void> webhook(@RequestBody byte[] body,
            @RequestHeader(value="X-Razorpay-Signature",required=false) String signature) throws IOException {
        if(body.length>262144 || !gateway.verifyWebhook(body,signature))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid webhook");
        JsonNode event=mapper.readTree(body);
        String kind=event.path("event").asText();
        if("payment.captured".equals(kind) || "order.paid".equals(kind)) {
            String orderId=event.path("payload").path("payment").path("entity").path("order_id").asText();
            if(orderId.isEmpty()) orderId=event.path("payload").path("order").path("entity").path("id").asText();
            if(!RazorpayGateway.validOrderId(orderId)) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Invalid order");
            service.webhook(orderId);
        }
        return ResponseEntity.noContent().build();
    }
    private ResponseEntity<CheckoutResponse> response(CheckoutResponse body) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(body);
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<java.util.Map<String,String>> statusError(ResponseStatusException ex) {
        return ResponseEntity.status(ex.getStatusCode()).cacheControl(CacheControl.noStore())
            .body(java.util.Map.of("message",ex.getReason()==null?"Payment request failed":ex.getReason()));
    }
}
