package com.educationcrm_global.payment;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.Map;

@Component
@ConditionalOnProperty(name="crm.payment.enabled", havingValue="true")
public class RazorpayGateway {
    private final RestClient client;
    private final String keyId, secret, webhookSecret;

    public RazorpayGateway(@Value("${crm.payment.key-id}") String keyId,
                           @Value("${crm.payment.key-secret}") String secret,
                           @Value("${crm.payment.webhook-secret}") String webhookSecret) {
        if (keyId.isBlank() || secret.isBlank() || webhookSecret.isBlank())
            throw new IllegalArgumentException("Razorpay keys and webhook secret are required when payments are enabled");
        this.keyId = keyId;
        this.secret = secret;
        this.webhookSecret = webhookSecret;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        client = RestClient.builder().baseUrl("https://api.razorpay.com/v1")
            .requestFactory(factory).defaultHeaders(h -> h.setBasicAuth(keyId, secret)).build();
    }

    public String keyId() { return keyId; }

    public String createOrder(long paise, String receipt) {
        try {
            JsonNode result = client.post().uri("/orders").contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("amount",paise,"currency","INR","receipt",receipt,"partial_payment",false))
                .retrieve().body(JsonNode.class);
            if (result == null || !validOrderId(result.path("id").asText()) ||
                result.path("amount").asLong(-1) != paise || !"INR".equals(result.path("currency").asText()))
                throw unavailable();
            return result.path("id").asText();
        } catch (RestClientException ex) { throw unavailable(); }
    }

    public JsonNode payments(String orderId) {
        if (!validOrderId(orderId)) throw unavailable();
        try {
            JsonNode result = client.get().uri("/orders/{id}/payments",orderId).retrieve().body(JsonNode.class);
            if (result == null || !result.path("items").isArray()) throw unavailable();
            return result.path("items");
        } catch (RestClientException ex) { throw unavailable(); }
    }

    public boolean verifyCheckout(String orderId, String paymentId, String signature) {
        return validOrderId(orderId) && validPaymentId(paymentId) &&
            verifyHmac(secret, (orderId+"|"+paymentId).getBytes(StandardCharsets.UTF_8),signature);
    }
    public boolean verifyWebhook(byte[] body,String signature) {
        return verifyHmac(webhookSecret,body,signature);
    }
    static boolean verifyHmac(String key, byte[] body, String signature) {
        if(signature==null || !signature.matches("[0-9a-fA-F]{64}")) return false;
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key.getBytes(StandardCharsets.UTF_8),"HmacSHA256"));
            return MessageDigest.isEqual(mac.doFinal(body),HexFormat.of().parseHex(signature));
        } catch (java.security.GeneralSecurityException ex) { throw new IllegalStateException("HMAC unavailable",ex); }
    }
    static boolean validOrderId(String value) { return value!=null && value.matches("order_[A-Za-z0-9]{1,64}"); }
    static boolean validPaymentId(String value) { return value!=null && value.matches("pay_[A-Za-z0-9]{1,64}"); }
    private static ResponseStatusException unavailable() {
        return new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE,"Payment gateway temporarily unavailable; retry safely from the catalog");
    }
}
