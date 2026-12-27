package com.educationcrm_global.service;

import com.educationcrm_global.auth.Secrets;
import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.util.CustomFormValidator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Provisions staff using the existing transactional registration service.
 * No plaintext initial password leaves the backend.
 */
@Service
public class MemberProvisioningService {
    private static final Logger LOG = LoggerFactory.getLogger(MemberProvisioningService.class);
    private final AuthService auth;
    private final GmailApiService gmail;
    private final CustomFormValidator validator;

    public MemberProvisioningService(AuthService auth, GmailApiService gmail,
                                     CustomFormValidator validator) {
        this.auth = auth;
        this.gmail = gmail;
        this.validator = validator;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @Transactional(propagation = Propagation.NEVER)
    public AuthDtos.ProvisionMemberResponse provision(UserRole role, AuthDtos.ProvisionMemberRequest input) {
        if (role != UserRole.ADMIN && role != UserRole.EMPLOYEE)
            throw new IllegalArgumentException("Only staff accounts may be provisioned");
        validator.validateProvisionMember(input);
        // 32 cryptographically random bytes, encoded as 43 ASCII characters.
        // AuthService validates and BCrypt-hashes this password.
        AuthDtos.AccountResponse account = auth.register(role, new AuthDtos.RegisterRequest(
            input.name(), input.email(), Secrets.resetToken(), input.phoneno(), input.city()));

        // AuthService's transaction has committed before sending the email.
        // Mail failure must not claim the account creation failed or trigger duplicate creation.
        boolean sent = false;
        try {
            gmail.sendWelcome(account.email(), account.role());
            sent = true;
        } catch (RuntimeException ex) {
            LOG.warn("Staff account created; onboarding email failed (accountId={}, errorType={})",
                account.id(), ex.getClass().getSimpleName());
        }
        return new AuthDtos.ProvisionMemberResponse(account.id(), account.name(),
            account.email(), account.role(), sent);
    }
}
