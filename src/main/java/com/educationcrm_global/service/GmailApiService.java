package com.educationcrm_global.service;

import com.educationcrm_global.util.CustomFormValidator;
import com.fasterxml.jackson.databind.JsonNode;


import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class GmailApiService {
    private final RestClient client;
    private final String clientId, clientSecret, refreshToken, sender, resetPage;

    public GmailApiService(@Value("${app.gmail.client-id}") String clientId,
                          @Value("${app.gmail.client-secret}") String clientSecret,
                          @Value("${app.gmail.refresh-token}") String refreshToken,
                          @Value("${app.gmail.sender}") String sender,
                          @Value("${app.reset-page}") String resetPage) {
        this.clientId = clientId; this.clientSecret = clientSecret; this.refreshToken = refreshToken;
        this.sender = sender; this.resetPage = resetPage;
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); factory.setReadTimeout(10000);
        this.client = RestClient.builder().requestFactory(factory).build();
        URI page = URI.create(resetPage);
        boolean local = "http".equals(page.getScheme()) && Set.of("localhost", "127.0.0.1").contains(page.getHost());
        if ((!local && !"https".equals(page.getScheme())) || page.getHost() == null || page.getFragment() != null)
            throw new IllegalArgumentException("Reset page must be HTTPS (or local HTTP) and have no fragment");
    }

    public void sendReset(AuthService.ResetDelivery delivery) {
        if (clientId.isBlank() || clientSecret.isBlank() || refreshToken.isBlank() || sender.isBlank())
            throw new IllegalStateException("Gmail OAuth credentials must be configured");
        String role = delivery.role().name().toLowerCase(Locale.ROOT);
        String link = resetPage + "#role=" + role + "&token=" + delivery.token();
        String content = "A password reset was requested for your Education CRM " + role + " account.\r\n\r\n"
            + "Open this link within 15 minutes:\r\n" + link
            + "\r\n\r\nIf you did not request this, ignore this message.";
        String encodedBody = Base64.getMimeEncoder(76, new byte[]{13,10})
            .encodeToString(content.getBytes(StandardCharsets.UTF_8));
        String mime = "From: " + safeAddress(sender) + "\r\nTo: " + safeAddress(delivery.email())
            + "\r\nSubject: Education CRM password reset\r\nDate: "
            + DateTimeFormatter.RFC_1123_DATE_TIME.format(ZonedDateTime.now(java.time.ZoneOffset.UTC))
            + "\r\nMIME-Version: 1.0\r\nContent-Type: text/plain; charset=UTF-8"
            + "\r\nContent-Transfer-Encoding: base64\r\n\r\n" + encodedBody + "\r\n";
        String raw = Base64.getUrlEncoder().withoutPadding().encodeToString(mime.getBytes(StandardCharsets.UTF_8));
        client.post().uri("https://gmail.googleapis.com/gmail/v1/users/me/messages/send")
            .headers(h -> h.setBearerAuth(accessToken())).contentType(MediaType.APPLICATION_JSON)
            .body(Map.of("raw", raw)).retrieve().toBodilessEntity();
    }

    private String accessToken() {
        var form = new LinkedMultiValueMap<String, String>();
        form.add("client_id", clientId); form.add("client_secret", clientSecret);
        form.add("refresh_token", refreshToken); form.add("grant_type", "refresh_token");
        JsonNode body = client.post().uri("https://oauth2.googleapis.com/token")
            .contentType(MediaType.APPLICATION_FORM_URLENCODED).body(form).retrieve().body(JsonNode.class);
        if (body == null || body.path("access_token").asText().isBlank())
            throw new IllegalStateException("Gmail OAuth did not return an access token");
        return body.path("access_token").asText();
    }

    // Disallow MIME header injection and multiple recipients.
    private String safeAddress(String value) {
        if (!CustomFormValidator.isValidEmail(value))
            throw new IllegalArgumentException("Invalid mail address");
        return value;
    }
}
