package com.educationcrm_global.aop;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

/** Observes existing Redis operations; does not alter rate limiting or cache semantics. */
@Aspect
@Component
@Order(AopConstants.SERVICE_ORDER)
@ConditionalOnProperty(name = "crm.aop.infrastructure.enabled", havingValue = "true", matchIfMissing = true)
public class InfrastructureMetricsAspect {
    private static final Logger LOG = LoggerFactory.getLogger(InfrastructureMetricsAspect.class);
    private final MeterRegistry registry;

    public InfrastructureMetricsAspect(MeterRegistry registry) {
        this.registry = registry;
    }

    @Around("execution(public long com.educationcrm_global.auth.RedisSecurityStore.retryAfter(..))")
    public Object rateLimit(ProceedingJoinPoint point) throws Throwable {
        String result = "error";
        try {
            Object returned = point.proceed();
            result = ((Number) returned).longValue() == 0 ? "allowed" : "rejected";
            return returned;
        } finally {
            try {
                registry.counter("crm.auth.rate.limit", "result", result).increment();
            } catch (RuntimeException ex) {
                LOG.warn("rate.limit.metrics.unavailable errorType={}", ex.getClass().getSimpleName());
            }
        }
    }

    @Around("execution(public * com.educationcrm_global.auth.RedisSecurityStore.blacklist(..))"
        + " || execution(public * com.educationcrm_global.auth.RedisSecurityStore.isBlacklisted(..))"
        + " || execution(public * com.educationcrm_global.cache.RedisSWRCache.get(..))"
        + " || execution(public * com.educationcrm_global.cache.RedisSWRCache.invalidate(..))")
    public Object redisOperation(ProceedingJoinPoint point) throws Throwable {
        long start = System.nanoTime();
        String outcome = "error";
        String operation = point.getSignature().getName();
        try {
            Object result = point.proceed();
            outcome = "success";
            return result;
        } finally {
            try {
                Timer.builder("crm.redis.operation.duration")
                    .tags("operation", operation, "outcome", outcome)
                    .register(registry)
                    .record(System.nanoTime() - start, TimeUnit.NANOSECONDS);
            } catch (RuntimeException ex) {
                LOG.warn("redis.metrics.unavailable operation={} errorType={}",
                    operation, ex.getClass().getSimpleName());
            }
        }
    }
}
