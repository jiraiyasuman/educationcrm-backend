package com.educationcrm_global.controller;

import com.educationcrm_global.dto.CrmDtos.*;
import com.educationcrm_global.dto.ControllerDtos.*;
import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.enums.*;
import com.educationcrm_global.service.*;
import com.educationcrm_global.util.CrmFormValidator;
import com.educationcrm_global.util.CustomFormValidator;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import com.educationcrm_global.auth.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.access.AccessDeniedException;

@RestController
@RequestMapping("/api/v1/employee")
public class EmployeeAuthController {
private static final UserRole ROLE = UserRole.EMPLOYEE;
private final AuthService auth;
private final MemberProvisioningService provisioning;
private final PasswordResetDispatcher resets;
private final RedisSecurityStore redis;
private final CustomFormValidator validator;
public EmployeeAuthController(AuthService auth, PasswordResetDispatcher resets,
        RedisSecurityStore redis, CustomFormValidator validator, MemberProvisioningService provisioning) {
    this.auth = auth; this.resets = resets; this.redis = redis; this.validator = validator; this.provisioning = provisioning;
}

@PostMapping("/register")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<AuthDtos.ProvisionMemberResponse> register(@RequestBody AuthDtos.ProvisionMemberRequest input) {
    validator.validateProvisionMember(input);
    return ResponseEntity.status(HttpStatus.CREATED).cacheControl(CacheControl.noStore())
            .body(provisioning.provision(ROLE,input));
}
@PostMapping("/login")
public ResponseEntity<AuthDtos.AuthResponse> login(@RequestBody AuthDtos.LoginRequest input) {
    validator.validateLogin(input);
    return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(auth.login(ROLE,input));
}
@PostMapping("/forgot-password")
public ResponseEntity<AuthDtos.MessageResponse> forgot(@RequestBody AuthDtos.ForgotPasswordRequest input) {
    validator.validateForgotPassword(input);
    resets.send(ROLE,input.email());
    return ResponseEntity.accepted().cacheControl(CacheControl.noStore())
            .body(new AuthDtos.MessageResponse("If the account exists, password reset instructions will be sent."));
}
@PostMapping("/reset-password")
public ResponseEntity<AuthDtos.MessageResponse> reset(@RequestBody AuthDtos.ResetPasswordRequest input) {
    validator.validateResetPassword(input);
    auth.resetPassword(ROLE,input);
    return ResponseEntity.ok().cacheControl(CacheControl.noStore())
            .body(new AuthDtos.MessageResponse("Password updated. Please log in again."));
}
@PostMapping("/logout")
@PreAuthorize("hasRole('EMPLOYEE')")
public ResponseEntity<Void> logout(@AuthenticationPrincipal AccountPrincipal principal) {
    requireRole(principal);
    redis.blacklist(principal);
    return ResponseEntity.noContent().cacheControl(CacheControl.noStore()).build();
}
@GetMapping("/me")
@PreAuthorize("hasRole('EMPLOYEE')")
public AuthDtos.MessageResponse me(@AuthenticationPrincipal AccountPrincipal principal) {
    requireRole(principal);
    return new AuthDtos.MessageResponse("Authenticated as " + principal.subject());
}
private void requireRole(AccountPrincipal principal) {
    if (principal == null || principal.role() != ROLE) throw new AccessDeniedException("Access denied");
}
}
