package com.educationcrm_global.aop;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.servlet.HandlerMapping;

import java.io.IOException;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * Runs before Spring Security, including requests rejected before MVC.
 * Intentionally never uses query parameters, raw URLs, IP addresses or untrusted request IDs.
 * Existing Micrometer trace/span MDC entries are not overwritten.
 */
@Component
@Order(AopConstants.REQUEST_FILTER_ORDER)
@ConditionalOnProperty(name = "crm.aop.access.enabled", havingValue = "true", matchIfMissing = true)
public class RequestCorrelationFilter extends OncePerRequestFilter {
    private static final Logger ACCESS = LoggerFactory.getLogger(AopConstants.ACCESS_LOGGER);
    private static final Set<String> METHODS = Set.of("GET", "POST", "PUT", "PATCH", "DELETE", "HEAD", "OPTIONS");

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return !(path.startsWith("/api/") || path.startsWith("/uploads/"));
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
            FilterChain chain) throws ServletException, IOException {
        String previous = MDC.get(AopConstants.REQUEST_ID);
        String requestId = UUID.randomUUID().toString();
        long start = System.nanoTime();
        String method = METHODS.contains(request.getMethod()) ? request.getMethod() : "OTHER";
        boolean completed = false;
        MDC.put(AopConstants.REQUEST_ID, requestId);
        try {
            response.setHeader(AopConstants.REQUEST_ID_HEADER, requestId);
            chain.doFilter(request, response);
            completed = true;
        } finally {
            try {
                // MVC's route pattern is application-defined and omits actual path variable values.
                Object pattern = request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
                String route = pattern == null ? "UNMATCHED_OR_FILTERED" : pattern.toString();
                long durationMs = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);
                if (completed) {
                    ACCESS.info("http.completed method={} route={} status={} durationMs={}",
                            method, route, response.getStatus(), durationMs);
                } else {
                    // Container error dispatch may set the final status later.
                    ACCESS.warn("http.aborted method={} route={} durationMs={}", method, route, durationMs);
                }
            } finally {
                if (previous == null) MDC.remove(AopConstants.REQUEST_ID);
                else MDC.put(AopConstants.REQUEST_ID, previous);
            }
        }
    }
}
