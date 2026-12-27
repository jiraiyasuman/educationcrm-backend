package com.educationcrm_global.config;

import com.educationcrm_global.auth.ApiErrors;
import com.educationcrm_global.auth.AuthFilter;
import com.educationcrm_global.auth.RedisSecurityStore;
import com.educationcrm_global.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Duration;
import java.util.Base64;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.CorsUtils;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    SecretKey crmJwtSecret(@Value("${app.jwt.secret-base64}") String encoded) {
        byte[] key;
        try { key = Base64.getDecoder().decode(encoded.strip()); }
        catch (IllegalArgumentException ex) { throw new IllegalStateException("JWT key must be valid Base64"); }
        if (key.length < 32) throw new IllegalStateException("JWT key must contain at least 32 random bytes");
        return new SecretKeySpec(key, "HmacSHA256");
    }

    @Bean
    JwtEncoder jwtEncoder(@Qualifier("crmJwtSecret") SecretKey key) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(key));
    }

    @Bean
    JwtDecoder jwtDecoder(@Qualifier("crmJwtSecret") SecretKey key,
                          @Value("${app.jwt.issuer}") String issuer,
                          @Value("${app.jwt.audience}") String audience) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key)
                .macAlgorithm(MacAlgorithm.HS256).build();

        OAuth2TokenValidator<Jwt> audienceValidator = jwt ->
                jwt.getAudience() != null && jwt.getAudience().contains(audience)
                        ? OAuth2TokenValidatorResult.success()
                        : OAuth2TokenValidatorResult.failure(
                            new OAuth2Error("invalid_token", "Invalid audience", null));
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(
                new JwtTimestampValidator(Duration.ZERO), new JwtIssuerValidator(issuer),
                audienceValidator));
        return decoder;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http, JwtDecoder decoder,
            RedisSecurityStore redis, AuthService auth, ObjectMapper mapper,
            @Qualifier("crmCorsConfigurationSource") CorsConfigurationSource cors) throws Exception {

        // Created here, not as a servlet Filter bean: avoid double execution.
        AuthFilter filter = new AuthFilter(decoder, redis, auth, mapper);

        return http
            .cors(config -> config.configurationSource(cors))
            // Only bearer headers are used; there are no cookie-based authenticated sessions.
            .csrf(AbstractHttpConfigurer::disable)
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .requestCache(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .logout(AbstractHttpConfigurer::disable)
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint((request, response, failure) -> {
                    response.setHeader("WWW-Authenticate", "Bearer");
                    ApiErrors.write(mapper, response, 401, "Authentication required");
                })
                .accessDeniedHandler((request, response, failure) ->
                    ApiErrors.write(mapper, response, 403, "Access denied")))
            .authorizeHttpRequests(rules -> rules
                .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                .requestMatchers(CorsUtils::isPreFlightRequest).permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/payments/razorpay/webhook").permitAll()
                .requestMatchers(HttpMethod.POST, AuthFilter.PUBLIC_POST.toArray(String[]::new)).permitAll()
                .requestMatchers(HttpMethod.POST, "/api/v1/employee/register", "/api/v1/admin/register")
                    .hasRole("ADMIN")
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/student/**").hasRole("STUDENT")
                .requestMatchers("/api/v1/employee/**").hasRole("EMPLOYEE")
                .requestMatchers(HttpMethod.GET, "/api/v1/courses", "/api/v1/courses/**").hasAnyRole("ADMIN", "EMPLOYEE", "STUDENT")
                .requestMatchers("/api/v1/courses", "/api/v1/courses/**").hasRole("ADMIN")
                .requestMatchers("/api/v1/inquiries", "/api/v1/inquiries/**").hasAnyRole("ADMIN", "EMPLOYEE")
                .requestMatchers(HttpMethod.GET, "/uploads/*").permitAll()
                .anyRequest().denyAll())
            .addFilterBefore(filter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }
}
