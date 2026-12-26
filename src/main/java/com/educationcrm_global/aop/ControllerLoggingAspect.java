package com.educationcrm_global.aop;

import com.educationcrm_global.exception.ExistDataException;
import com.educationcrm_global.exception.FormValidationException;
import com.educationcrm_global.exception.ResourceNotFoundException;
import com.educationcrm_global.exception.ValidationException;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;
import org.springframework.web.server.ResponseStatusException;

@Aspect
@Component
@Order(AopConstants.CONTROLLER_ORDER)
@ConditionalOnProperty(name = "crm.aop.controller.enabled", havingValue = "true", matchIfMissing = true)
public class ControllerLoggingAspect {
    private static final Logger LOG = LoggerFactory.getLogger(ControllerLoggingAspect.class);

    @Around("com.educationcrm_global.aop.CrmPointcuts.controllers()")
    public Object logController(ProceedingJoinPoint point) throws Throwable {
        String controller = ClassUtils.getUserClass(point.getTarget()).getSimpleName();
        String operation = point.getSignature().getName();
        LOG.debug("controller.enter controller={} operation={}", controller, operation);
        try {
            return point.proceed();
        } catch (Throwable failure) {
            // Do not log exception messages or stack traces; they may contain user data.
            String errorType = failure.getClass().getSimpleName();
            if (isExpected(failure)) {
                LOG.debug("controller.rejected controller={} operation={} errorType={}",
                    controller, operation, errorType);
            } else {
                LOG.warn("controller.failed controller={} operation={} errorType={}",
                    controller, operation, errorType);
            }
            throw failure; // Existing @RestControllerAdvice remains in charge.
        }
    }

    private boolean isExpected(Throwable failure) {
        return failure instanceof FormValidationException
            || failure instanceof ValidationException
            || failure instanceof ExistDataException
            || failure instanceof ResourceNotFoundException
            || failure instanceof AccessDeniedException
            || (failure instanceof ResponseStatusException status && status.getStatusCode().is4xxClientError());
    }
}
