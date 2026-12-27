package com.educationcrm_global.dto;

import com.educationcrm_global.enums.UserRole;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/** Plain DTOs; input constraints are handled by CustomFormValidator. */
public final class AuthDtos {

    private AuthDtos() {}

    public record RegisterRequest(
        String name, String email, String password, String phoneno, String city
    ) {}

    /** Administrator-provisioned account: no password is accepted from the client. */
    public record ProvisionMemberRequest(String name, String email, String phoneno, String city) {}

    public record ProvisionMemberResponse(UUID id, String name, String email,
                                          UserRole role, boolean emailSent) {}

    public record LoginRequest(String email, String password) {}

    public record ForgotPasswordRequest(String email) {}

    public record ResetPasswordRequest(String token, String password) {}

    public record AuthResponse(
        String accessToken, String tokenType, long expiresIn,
        Instant expiresAt, UserRole role
    ) {}

    public record AccountResponse(UUID id, String name, String email, UserRole role) {}

    public record MessageResponse(String message) {}

    public record ValidationErrorResponse(String message, Map<String, String> errors) {}
}
