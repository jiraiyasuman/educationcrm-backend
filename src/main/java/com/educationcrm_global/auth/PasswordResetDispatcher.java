package com.educationcrm_global.auth;


import org.slf4j.*;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.service.AuthService;
import com.educationcrm_global.service.GmailApiService;

@Service
public class PasswordResetDispatcher {
    private static final Logger LOG = LoggerFactory.getLogger(PasswordResetDispatcher.class);
    private final AuthService auth;
    private final GmailApiService gmail;
    public PasswordResetDispatcher(AuthService auth, GmailApiService gmail) { this.auth = auth; this.gmail = gmail; }

    // The transactional token write commits before the mail is sent.
    @Async("resetExecutor")
    public void send(UserRole role, String email) {
        try { auth.createReset(role, email).ifPresent(gmail::sendReset); }
        catch (RuntimeException ex) {
            // Never log token, email body, OAuth credentials, or upstream response payload.
            LOG.warn("Password reset delivery failed for role {} ({})", role, ex.getClass().getSimpleName());
        }
    }
}
