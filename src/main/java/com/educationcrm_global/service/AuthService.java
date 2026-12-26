package com.educationcrm_global.service;

import org.springframework.http.HttpStatus;



import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.educationcrm_global.auth.AccountDirectory;
import com.educationcrm_global.auth.Secrets;
import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.entity.Account;
import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.util.CustomFormValidator;

import java.time.*;
import java.util.*;

@Service
public class AuthService {
    private final AccountDirectory accounts;
    private final PasswordEncoder encoder;
    private final JwtService jwt;
    private final String dummyHash;
    private final CustomFormValidator formValidator;
    public AuthService(AccountDirectory accounts, PasswordEncoder encoder, JwtService jwt, CustomFormValidator formValidator) {
        this.accounts = accounts; this.encoder = encoder; this.jwt = jwt;
        this.formValidator = formValidator;
        this.dummyHash = encoder.encode("dummy-password-for-comparison");
    }
    public static String normalize(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }
    @Transactional
    public AuthDtos.AccountResponse register(UserRole role, AuthDtos.RegisterRequest request) {
        formValidator.validateRegistration(request);
        String email = normalize(request.email());
        if (accounts.repository(role).existsByEmail(email))
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Account already exists");
        Account account = accounts.create(role);
        account.setName(request.name().strip()); account.setEmail(email);
        account.setPassword(encoder.encode(request.password()));
        account.setPhoneno(request.phoneno()); account.setCity(request.city());
        account = accounts.save(account);
        return new AuthDtos.AccountResponse(account.getId(), account.getName(), account.getEmail(), role);
    }
    @Transactional(readOnly = true)
    public AuthDtos.AuthResponse login(UserRole role, AuthDtos.LoginRequest request) {
        formValidator.validateLogin(request);
        Account account = accounts.repository(role).findByEmail(normalize(request.email())).orElse(null);
        // Similar password-hash work for unknown email and an existing account.
        boolean matches = encoder.matches(request.password(), account == null ? dummyHash : account.getPassword());
        if (account == null || !matches || account.isBanStatus()) throw invalidLogin();
        return jwt.issue(account);
    }
    private ResponseStatusException invalidLogin() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password");
    }
    // Validate synchronously before a controller submits the async email job.
    public void validateForgotPassword(AuthDtos.ForgotPasswordRequest request) {
        formValidator.validateForgotPassword(request);
    }

    public record ResetDelivery(UserRole role, String email, String token) {}

    @Transactional
    public Optional<ResetDelivery> createReset(UserRole role, String email) {
        formValidator.validateForgotPassword(new AuthDtos.ForgotPasswordRequest(email));
        Account account = accounts.repository(role).lockByEmail(normalize(email)).orElse(null);
        if (account == null || account.isBanStatus()) return Optional.empty();
        String token = Secrets.resetToken();
        account.setResetToken(Secrets.sha256(token), Instant.now().plusSeconds(900));
        return Optional.of(new ResetDelivery(role, account.getEmail(), token));
    }

    @Transactional
    public void resetPassword(UserRole role, AuthDtos.ResetPasswordRequest request) {
        formValidator.validateResetPassword(request);
        String hash = Secrets.sha256(request.token());
        Account account = accounts.repository(role).lockByResetTokenHash(hash).orElse(null);
        if (account == null || account.isBanStatus() || account.getResetExpiresAt() == null
                || !hash.equals(account.getResetTokenHash()) || !Instant.now().isBefore(account.getResetExpiresAt()))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid or expired reset token");
        account.setPassword(encoder.encode(request.password()));
        account.clearResetToken();
        account.invalidateAllTokens();
    }

    @Transactional(readOnly = true)
    public boolean tokenStillValid(UserRole role, UUID id, long version) {
        return accounts.find(role, id).filter(a -> !a.isBanStatus() && a.getTokenVersion() == version).isPresent();
    }
}