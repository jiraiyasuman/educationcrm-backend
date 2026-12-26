package com.educationcrm_global.service;


import org.springframework.beans.factory.annotation.Value;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.entity.Account;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class JwtService {
    public static final long LIFETIME_SECONDS = 900;
    private final JwtEncoder encoder;
    private final String issuer, audience;

    public JwtService(JwtEncoder encoder, @Value("${app.jwt.issuer}") String issuer,
                      @Value("${app.jwt.audience}") String audience) {
        this.encoder = encoder; this.issuer = issuer; this.audience = audience;
    }
    public AuthDtos.AuthResponse issue(Account account) {
        Instant now = Instant.now().truncatedTo(ChronoUnit.SECONDS);
        Instant expiry = now.plusSeconds(LIFETIME_SECONDS);
        JwtClaimsSet claims = JwtClaimsSet.builder()
            .issuer(issuer).audience(List.of(audience))
            .subject(account.getRole().name() + ":" + account.getId())
            .id(UUID.randomUUID().toString()).issuedAt(now).notBefore(now).expiresAt(expiry)
            .claim("role", account.getRole().name())
            .claim("ver", account.getTokenVersion()).build();
        String jwt = encoder.encode(JwtEncoderParameters.from(
            JwsHeader.with(MacAlgorithm.HS256).type("JWT").build(), claims)).getTokenValue();
        return new AuthDtos.AuthResponse(jwt, "Bearer", LIFETIME_SECONDS, expiry, account.getRole());
    }
}
