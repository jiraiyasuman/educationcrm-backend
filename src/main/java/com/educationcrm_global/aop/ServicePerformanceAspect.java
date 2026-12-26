package com.educationcrm_global.aop;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.ClassUtils;

import java.util.concurrent.TimeUnit;

/** Measures actual proxied service invocations, including transaction commit time. */
@Aspect
@Component
@Order(AopConstants.SERVICE_ORDER)
@ConditionalOnProperty(name = "crm.aop.performance.enabled", havingValue = "true", matchIfMissing = true)
public class ServicePerformanceAspect {
    private static final Logger LOG = LoggerFactory.getLogger(ServicePerformanceAspect.class);
    private final MeterRegistry registry;
    private final long slowThresholdMillis;

    public ServicePerformanceAspect(MeterRegistry registry,
            @Value("${crm.aop.slow-service-ms:500}") long slowThresholdMillis) {
        if (slowThresholdMillis < 1) {
            throw new IllegalArgumentException("crm.aop.slow-service-ms must be positive");
        }
        this.registry = registry;
        this.slowThresholdMillis = slowThresholdMillis;
    }

    @Around("com.educationcrm_global.aop.CrmPointcuts.services()")
    public Object measure(ProceedingJoinPoint point) throws Throwable {
        String service = ClassUtils.getUserClass(point.getTarget()).getSimpleName();
        String operation = point.getSignature().getName();
        long start = System.nanoTime();
        String outcome = "error";

        try {
            Object result = point.proceed();
            outcome = "success";
            return result; // Never inspect or log the result.
        } finally {
            long elapsed = System.nanoTime() - start;
            try {
                Timer.builder(AopConstants.SERVICE_METRIC)
                    .description("CRM service invocation duration")
                    .tags("service", service, "operation", operation, "outcome", outcome)
                    .register(registry)
                    .record(elapsed, TimeUnit.NANOSECONDS);
            } catch (RuntimeException metricFailure) {
                // Instrumentation failure must not replace the original result or exception.
                LOG.warn("service.metrics.unavailable service={} operation={} errorType={}",
                    service, operation, metricFailure.getClass().getSimpleName());
            }

            long elapsedMs = TimeUnit.NANOSECONDS.toMillis(elapsed);
            if (elapsedMs >= slowThresholdMillis) {
                LOG.warn("service.slow service={} operation={} durationMs={} outcome={}",
                    service, operation, elapsedMs, outcome);
            } else {
                LOG.debug("service.completed service={} operation={} durationMs={} outcome={}",
                    service, operation, elapsedMs, outcome);
            }
        }
    }
}
