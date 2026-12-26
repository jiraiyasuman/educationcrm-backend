package com.educationcrm_global.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ServiceMetricsAspect {
    private final MeterRegistry registry;
    public ServiceMetricsAspect(MeterRegistry registry) { this.registry = registry; }

    @Around("execution(public * com.educationcrm_global.service.impl.*ServiceImpl.*(..)) || execution(public * com.educationcrm_global.service.AuthService.*(..))")
    public Object time(ProceedingJoinPoint point) throws Throwable {
        Timer.Sample sample = Timer.start(registry);
        String outcome = "error";
        try {
            Object result = point.proceed();
            outcome = "success";
            return result;
        } finally {
            sample.stop(Timer.builder("crm.service.duration")
                .tag("service", point.getTarget().getClass().getSimpleName())
                .tag("operation", point.getSignature().getName())
                .tag("outcome", outcome)
                .register(registry));
        }
    }
}
