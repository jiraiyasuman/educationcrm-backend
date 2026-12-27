package com.educationcrm_global.payment;

import java.util.UUID;

public final class PaymentDtos {
    private PaymentDtos() {}
    public record CheckoutRequest(UUID courseId) {}
    public record VerifyRequest(UUID checkoutId, String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {}
    public record CheckoutResponse(UUID checkoutId, String status, String orderId, String keyId,
                                   Long amount, String currency, String courseName, String message) {}
}
