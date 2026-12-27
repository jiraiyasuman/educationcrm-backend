package com.educationcrm_global.auth;

import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.service.AuthService;
import com.educationcrm_global.service.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class AuthFilter extends OncePerRequestFilter {

    private static final Logger logger =
            LoggerFactory.getLogger(AuthFilter.class);

    private final JwtDecoder decoder;

    private final RedisSecurityStore redis;

    private final AuthService service;

    private final ObjectMapper mapper;

    // Public authentication endpoints

    public static final Set<String> PUBLIC_POST = Set.of(

        // Admin
        "/api/v1/admin/login",
        "/api/v1/admin/forgot-password",
        "/api/v1/admin/reset-password",

        // Employee
        "/api/v1/employee/login",
        "/api/v1/employee/forgot-password",
        "/api/v1/employee/reset-password",

        // Student
        "/api/v1/student/register",
        "/api/v1/student/login",
        "/api/v1/student/forgot-password",
        "/api/v1/student/reset-password"
    );

    private static final Set<String> LOGOUT = Set.of(
        "/api/v1/admin/logout",
        "/api/v1/employee/logout",
        "/api/v1/student/logout"
    );

    public AuthFilter(
            JwtDecoder decoder,
            RedisSecurityStore redis,
            AuthService service,
            ObjectMapper mapper) {

        this.decoder = decoder;
        this.redis = redis;
        this.service = service;
        this.mapper = mapper;
    }

    // Skip non-API requests and CORS preflight requests

    @Override
    protected boolean shouldNotFilter(
            HttpServletRequest request) {

        return !request.getServletPath().startsWith("/api/")
                || "OPTIONS".equals(request.getMethod())
                || ("POST".equals(request.getMethod()) && "/api/v1/payments/razorpay/webhook".equals(request.getServletPath()));
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String path = request.getServletPath();

        boolean publicPost =
                "POST".equals(request.getMethod())
                && PUBLIC_POST.contains(path);

        // --------------------------------------------
        // 1. IP-based rate limiting for public APIs
        // --------------------------------------------

        if (publicPost) {

            try {

                String ipAddress = request.getRemoteAddr();

                String rateLimitKey =
                        "ip:" + Secrets.sha256(ipAddress);

                if (!allow(rateLimitKey, response)) {
                    return;
                }

            } catch (RuntimeException ex) {

                logger.error("Authentication IP rate-limit check failed", ex);

                ApiErrors.write(
                    mapper,
                    response,
                    503,
                    "Authentication temporarily unavailable"
                );

                return;
            }

            chain.doFilter(request, response);

            return;
        }

        // --------------------------------------------
        // 2. Extract Authorization header
        // --------------------------------------------

        String header =
                request.getHeader("Authorization");

        if (header == null
                || !header.startsWith("Bearer ")
                || header.length() > 8192) {

            unauthorized(response);

            return;
        }

        AccountPrincipal principal;

        long version;

        // --------------------------------------------
        // 3. Decode and validate JWT
        // --------------------------------------------

        try {

            String token = header.substring(7);

            Jwt jwt = decoder.decode(token);

            Instant expiry = jwt.getExpiresAt();

            Instant issuedAt = jwt.getIssuedAt();

            // Validate exact JWT lifetime of 15 minutes

            if (expiry == null
                    || issuedAt == null
                    || !Instant.now().isBefore(expiry)
                    || !expiry.equals(
                        issuedAt.plusSeconds(
                            JwtService.LIFETIME_SECONDS
                        )
                    )) {

                throw new IllegalArgumentException(
                    "Invalid token lifetime"
                );
            }

            // Extract JWT unique identifier

            String jti = UUID.fromString(
                jwt.getId()
            ).toString();

            // Extract user role

            UserRole role = UserRole.valueOf(
                jwt.getClaimAsString("role")
            );

            // Extract token subject

            String subject = jwt.getSubject();

            if (subject == null
                    || !subject.startsWith(
                        role.name() + ":"
                    )) {

                throw new IllegalArgumentException(
                    "Invalid subject"
                );
            }

            // Extract UUID account ID
            // IMPORTANT: UUID instead of Long

            UUID id = UUID.fromString(
                subject.substring(
                    role.name().length() + 1
                )
            );

            // Validate subject and token version

            if (!subject.equals(role.name() + ":" + id)
                    || !(jwt.getClaims().get("ver")
                            instanceof Number number)) {

                throw new IllegalArgumentException(
                    "Invalid claims"
                );
            }

            version = number.longValue();

            // Create authenticated account principal

            principal = new AccountPrincipal(
                id,
                role,
                jti,
                expiry
            );

        } catch (
                JwtException
                | IllegalArgumentException
                | NullPointerException ex) {

            unauthorized(response);

            return;
        }

        // --------------------------------------------
        // 4. Check JWT blacklist and account status
        // --------------------------------------------

        try {

            boolean blacklisted =
                    redis.isBlacklisted(principal.jti());

            if (blacklisted
                    || !service.tokenStillValid(
                        principal.role(),
                        principal.id(),
                        version
                    )) {

                unauthorized(response);

                return;
            }

            // ----------------------------------------
            // 5. Account-based rate limiting
            // ----------------------------------------

            // Allow logout even if the user has
            // exhausted the rate-limit budget.

            boolean logout =
                    "POST".equals(request.getMethod())
                    && LOGOUT.contains(path)
                    && path.equals(
                        "/api/v1/"
                        + principal.role()
                            .name()
                            .toLowerCase(Locale.ROOT)
                        + "/logout"
                    );

            String accountRateLimitKey =
                    "account:" + principal.subject();

            if (!logout
                    && !allow(
                        accountRateLimitKey,
                        response
                    )) {

                return;
            }

        } catch (RuntimeException ex) {

            // Fail closed if Redis or database
            // validation is unavailable.

            logger.error("Authentication revocation, account-status or rate-limit check failed", ex);

            ApiErrors.write(
                mapper,
                response,
                503,
                "Authentication temporarily unavailable"
            );

            return;
        }

        // --------------------------------------------
        // 6. Set Spring Security authentication
        // --------------------------------------------

        UsernamePasswordAuthenticationToken auth =
                new UsernamePasswordAuthenticationToken(

                    principal,

                    null,

                    List.of(
                        new SimpleGrantedAuthority(
                            "ROLE_"
                            + principal.role().name()
                        )
                    )
                );

        SecurityContextHolder
            .getContext()
            .setAuthentication(auth);

        try {

            chain.doFilter(request, response);

        } finally {

            SecurityContextHolder.clearContext();
        }
    }

    // --------------------------------------------
    // 7. Rate limiter validation
    // --------------------------------------------

    private boolean allow(
            String key,
            HttpServletResponse response)
            throws IOException {

        long retry = redis.retryAfter(key);

        if (retry == 0) {

            return true;
        }

        response.setHeader(
            "Retry-After",
            Long.toString(retry)
        );

        ApiErrors.write(
            mapper,
            response,
            429,
            "Too many requests. Try again later."
        );

        return false;
    }

    // --------------------------------------------
    // 8. Unauthorized response
    // --------------------------------------------

    private void unauthorized(
            HttpServletResponse response)
            throws IOException {

        response.setHeader(
            "WWW-Authenticate",
            "Bearer"
        );

        ApiErrors.write(
            mapper,
            response,
            401,
            "Invalid, expired or revoked access token"
        );
    }
}