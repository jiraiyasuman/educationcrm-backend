package com.educationcrm_global.service.impl;

import com.educationcrm_global.auth.AccountPrincipal;
import com.educationcrm_global.auth.AccountDirectory;
import com.educationcrm_global.entity.Account;
import com.educationcrm_global.enums.UserRole;
import java.time.Instant;
import java.util.Arrays;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CrmAccess {
    private final AccountDirectory accounts;
    public CrmAccess(AccountDirectory accounts) { this.accounts = accounts; }

    public AccountPrincipal require(UserRole... roles) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof AccountPrincipal principal)
                || principal.expiresAt() == null || !Instant.now().isBefore(principal.expiresAt())
                || !Arrays.asList(roles).contains(principal.role()))
            throw new AccessDeniedException("Access denied");
        return principal;
    }
    public Account current(UserRole... roles) {
        AccountPrincipal p = require(roles);
        return accounts.find(p.role(), p.id()).filter(a -> !a.isBanStatus())
                .orElseThrow(() -> new AccessDeniedException("Access denied"));
    }
    public String actor(UserRole... roles) { return current(roles).getEmail(); }
    public String studentScope(String requestedEmail) {
        AccountPrincipal p = require(UserRole.ADMIN, UserRole.STUDENT);
        String own = actor(p.role());
        if (p.role() == UserRole.ADMIN) return ServiceChecks.email(requestedEmail);
        if (requestedEmail != null && !own.equals(ServiceChecks.email(requestedEmail)))
            throw new AccessDeniedException("Access denied");
        return own;
    }
}
