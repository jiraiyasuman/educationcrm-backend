package com.educationcrm_global.aop;

import com.educationcrm_global.auth.AccountPrincipal;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;

/**
 * Logs authenticated mutations and public authentication endpoints reached by MVC.
 * Does not read request arguments, response bodies, tokens, email addresses or headers.
 * Structured stdout is intentionally separate from the JPA audit tables.
 */
@Aspect
@Component
@Order(AopConstants.AUDIT_ORDER)
@ConditionalOnProperty(name = "crm.aop.audit.enabled", havingValue = "true", matchIfMissing = true)
public class SecurityAuditAspect {
    private static final Logger AUDIT = LoggerFactory.getLogger(AopConstants.SECURITY_AUDIT_LOGGER);
    private final boolean includeActorId;

    public SecurityAuditAspect(@Value("${crm.aop.audit.include-actor-id:false}") boolean includeActorId) {
        this.includeActorId = includeActorId;
    }

    @Around("com.educationcrm_global.aop.CrmPointcuts.mutationEndpoints()")
    public Object audit(ProceedingJoinPoint point) throws Throwable {
        String controller = ClassUtils.getUserClass(point.getTarget()).getSimpleName();
        String operation = point.getSignature().getName();
        String targetRole = authenticationPortal(controller);
        AuditAction action = action(targetRole, operation);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        AccountPrincipal principal = authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof AccountPrincipal p ? p : null;
        String actorRole = principal == null ? "ANONYMOUS" : principal.role().name();
        String actorId = includeActorId && principal != null ? principal.id().toString() : "-";

        try {
            Object result = point.proceed();
            int status = result instanceof ResponseEntity<?> response
                    ? response.getStatusCode().value() : 0;
            // A forgot-password acceptance does not establish account existence or email delivery.
            String outcome = status >= 400 ? "rejected"
                : action == AuditAction.FORGOT_PASSWORD ? "accepted" : "returned";
            AUDIT.info("crm.audit action={} controller={} operation={} portal={} actorRole={} actorId={} outcome={} responseStatus={}",
                    action, controller, operation, targetRole, actorRole, actorId, outcome, status);
            return result;
        } catch (Throwable failure) {
            AUDIT.info("crm.audit action={} controller={} operation={} portal={} actorRole={} actorId={} outcome=failed errorType={}",
                    action, controller, operation, targetRole, actorRole, actorId,
                    failure.getClass().getSimpleName());
            throw failure;
        }
    }

    private static String authenticationPortal(String controller) {
        return switch (controller) {
            case "AdminAuthController" -> "ADMIN";
            case "EmployeeAuthController" -> "EMPLOYEE";
            case "StudentAuthController" -> "STUDENT";
            default -> "CRM";
        };
    }

    private static AuditAction action(String portal, String operation) {
        if ("CRM".equals(portal)) return AuditAction.BUSINESS_MUTATION;
        return switch (operation) {
            case "login" -> AuditAction.LOGIN;
            case "register" -> AuditAction.REGISTER;
            case "forgot" -> AuditAction.FORGOT_PASSWORD;
            case "reset" -> AuditAction.RESET_PASSWORD;
            case "logout" -> AuditAction.LOGOUT;
            default -> AuditAction.BUSINESS_MUTATION;
        };
    }
}
