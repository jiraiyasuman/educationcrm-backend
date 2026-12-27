package com.educationcrm_global.config;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class CorsConfig {

    @Bean("crmCorsConfigurationSource")
    CorsConfigurationSource crmCorsConfigurationSource(
            @Value("${app.cors.allowed-origins:https://educationcrm-frontend-an3y.vercel.app,http://localhost:5500}") String origins) {
        List<String> allowed = Arrays.stream(origins.split(",")).map(String::strip)
            .filter(s -> !s.isEmpty()).distinct().toList();
        if (allowed.isEmpty()) throw new IllegalStateException("Configure at least one frontend origin");
        for (String origin : allowed) {
            URI u = URI.create(origin);
            if (origin.contains("*") || u.getHost() == null || u.getUserInfo() != null ||
                    !("http".equals(u.getScheme()) || "https".equals(u.getScheme())) ||
                    (u.getRawPath() != null && !u.getRawPath().isEmpty()) ||
                    u.getRawQuery() != null || u.getRawFragment() != null)
                throw new IllegalStateException("CORS must contain explicit HTTP(S) origins without a path");
        }

        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(allowed);
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));
        config.setExposedHeaders(List.of("Retry-After", "WWW-Authenticate", "Location"));
        config.setAllowCredentials(false);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", config);
        source.registerCorsConfiguration("/uploads/**", config);
        return source;
    }
}
