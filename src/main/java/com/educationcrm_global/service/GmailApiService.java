package com.educationcrm_global.service;

import com.educationcrm_global.util.CustomFormValidator;
import com.fasterxml.jackson.databind.JsonNode;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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

    private static final Logger logger =
            LoggerFactory.getLogger(GmailApiService.class);
    public GmailApiService(
            @Value("${app.gmail.client-id}") String clientId,

            @Value("${app.gmail.client-secret}") String clientSecret,

            @Value("${app.gmail.refresh-token}") String refreshToken,

            @Value("${app.gmail.sender}") String sender,

            @Value("${app.reset-page}") String resetPage) {

        this.clientId = clientId;
        this.clientSecret = clientSecret;
        this.refreshToken = refreshToken;
        this.sender = sender;
        this.resetPage = resetPage;

        var factory = new SimpleClientHttpRequestFactory();

        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);

        this.client = RestClient.builder()
                .requestFactory(factory)
                .build();

        URI page = URI.create(resetPage);

        boolean local = "http".equals(page.getScheme())
                && Set.of("localhost", "127.0.0.1")
                      .contains(page.getHost());

        if ((!local && !"https".equals(page.getScheme()))
                || page.getHost() == null
                || page.getFragment() != null) {

            throw new IllegalArgumentException(
                "Reset page must be HTTPS "
                + "(or local HTTP) and have no fragment"
            );
        }

        logger.info(
            "Password reset frontend URL configured: {}",
            this.resetPage
        );
    }

    public void sendReset(AuthService.ResetDelivery delivery) {
        String role = delivery.role().name().toLowerCase(Locale.ROOT);
        String link = resetPage + "#role=" + role + "&token=" + delivery.token();
        String content = "A password reset was requested for your Education CRM " + role + " account.\r\n\r\n"
            + "Open this link within 15 minutes:\r\n" + link
            + "\r\n\r\nIf you did not request this, ignore this message.";
        sendPlainText(delivery.email(), "Education CRM password reset", content);
    }

    public void sendWelcome(String email, com.educationcrm_global.enums.UserRole memberRole) {
        String role = memberRole.name().toLowerCase(Locale.ROOT);
        String link = URI.create(resetPage).resolve("forgot-password.html").toASCIIString()
            + "?role=" + role;
        String content = "Welcome to EDLaunch Global (Education CRM).\r\n\r\n"
            + "An administrator has created your " + role + " account.\r\n"
            + "Registered email: " + safeAddress(email) + "\r\n\r\n"
            + "To set your own password before signing in:\r\n"
            + "1. Open the Forgot Password page: " + link + "\r\n"
            + "2. Enter your registered email and submit the request.\r\n"
            + "3. Open the password reset email within 15 minutes and choose a new password.\r\n"
            + "4. Sign in using your registered email and new password.\r\n\r\n"
            + "Your initial password is generated securely and is not shared.\r\n"
            + "If you were not expecting this account, contact your administrator.";
        sendPlainText(email, "Welcome to EDLaunch Global - Set your password", content);
    }

    private void sendPlainText(String email, String subject, String content) {
        if (clientId.isBlank() || clientSecret.isBlank() || refreshToken.isBlank() || sender.isBlank())
            throw new IllegalStateException("Gmail OAuth credentials must be configured");
        String encodedBody = Base64.getMimeEncoder(76, new byte[]{13,10})
            .encodeToString(content.getBytes(StandardCharsets.UTF_8));
        String mime = "From: " + safeAddress(sender) + "\r\nTo: " + safeAddress(email)
            + "\r\nSubject: " + subject + "\r\nDate: "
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
