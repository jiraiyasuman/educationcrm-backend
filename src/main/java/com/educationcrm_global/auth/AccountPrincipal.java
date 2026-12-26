package com.educationcrm_global.auth;

import java.time.Instant;
import java.util.UUID;

import com.educationcrm_global.enums.UserRole;

public record AccountPrincipal(

    UUID id,
    UserRole role,
    String jti,
    Instant expiresAt

) {

    public String subject() {

        return role.name() + ":" + id;
    }
}