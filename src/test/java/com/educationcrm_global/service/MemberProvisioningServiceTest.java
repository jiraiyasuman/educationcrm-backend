package com.educationcrm_global.service;

import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.exception.FormValidationException;
import com.educationcrm_global.util.CustomFormValidator;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MemberProvisioningServiceTest {
    private final AuthService auth = mock(AuthService.class);
    private final GmailApiService gmail = mock(GmailApiService.class);
    private final CustomFormValidator validator = new CustomFormValidator();
    private final MemberProvisioningService service = new MemberProvisioningService(auth, gmail, validator);
    private final AuthDtos.ProvisionMemberRequest input =
        new AuthDtos.ProvisionMemberRequest("Test Member", "member@example.com", "9876543210", "Kolkata");

    private void stubAccount(UserRole role) {
        when(auth.register(eq(role), any(AuthDtos.RegisterRequest.class))).thenReturn(
            new AuthDtos.AccountResponse(UUID.randomUUID(), input.name(), input.email(), role));
    }

    @Test void generatesUniqueValidPasswordsAndSendsEmailAfterRegistration() {
        for (UserRole role : new UserRole[]{UserRole.ADMIN, UserRole.EMPLOYEE}) {
            stubAccount(role);
            assertTrue(service.provision(role, input).emailSent());
        }
        var capture = ArgumentCaptor.forClass(AuthDtos.RegisterRequest.class);
        var order = inOrder(auth, gmail);
        order.verify(auth).register(eq(UserRole.ADMIN), capture.capture());
        order.verify(gmail).sendWelcome(input.email(), UserRole.ADMIN);
        order.verify(auth).register(eq(UserRole.EMPLOYEE), capture.capture());
        order.verify(gmail).sendWelcome(input.email(), UserRole.EMPLOYEE);
        var passwords = capture.getAllValues().stream().map(AuthDtos.RegisterRequest::password).toList();
        assertEquals(43, passwords.get(0).length());
        assertTrue(CustomFormValidator.isValidNewPassword(passwords.get(0)));
        assertTrue(CustomFormValidator.isValidNewPassword(passwords.get(1)));
        assertNotEquals(passwords.get(0), passwords.get(1));
    }

    @Test void mailFailureStillReturnsCreatedAccount() {
        stubAccount(UserRole.EMPLOYEE);
        doThrow(new IllegalStateException("mail unavailable")).when(gmail).sendWelcome(input.email(), UserRole.EMPLOYEE);
        var result = service.provision(UserRole.EMPLOYEE, input);
        assertNotNull(result.id());
        assertFalse(result.emailSent());
    }

    @Test void databaseFailureDoesNotSendMail() {
        when(auth.register(eq(UserRole.ADMIN), any())).thenThrow(new ResponseStatusException(HttpStatus.CONFLICT));
        assertThrows(ResponseStatusException.class, () -> service.provision(UserRole.ADMIN, input));
        verifyNoInteractions(gmail);
    }

    @Test void invalidDetailsAndStudentRoleAreRejected() {
        assertThrows(FormValidationException.class, () -> service.provision(UserRole.ADMIN,
            new AuthDtos.ProvisionMemberRequest("Test Member", "invalid", "123", "Kolkata")));
        assertThrows(IllegalArgumentException.class, () -> service.provision(UserRole.STUDENT, input));
        verifyNoInteractions(auth, gmail);
    }
}
