package com.educationcrm_global.exception;

import java.util.Map;
import java.util.concurrent.RejectedExecutionException;

import com.educationcrm_global.controller.AdminAuthController;
import com.educationcrm_global.controller.EmployeeAuthController;
import com.educationcrm_global.controller.StudentAuthController;
import com.educationcrm_global.dto.AuthDtos;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;

import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.http.converter.HttpMessageNotReadableException;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import org.springframework.web.server.ResponseStatusException;

import static com.educationcrm_global.util.ValidationConstants.*;

@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(assignableTypes = {
    AdminAuthController.class,
    EmployeeAuthController.class,
    StudentAuthController.class
})
public class AuthExceptionHandler {

    // ========================================
    // Response status exceptions
    // ========================================

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<AuthDtos.MessageResponse>
            handleResponseStatusException(
                ResponseStatusException ex) {

        return ResponseEntity
            .status(ex.getStatusCode())
            .body(
                new AuthDtos.MessageResponse(
                    ex.getReason()
                )
            );
    }

    // ========================================
    // Custom form validation exceptions
    // ========================================

    @ExceptionHandler(FormValidationException.class)
    public ResponseEntity<AuthDtos.ValidationErrorResponse>
            handleFormValidationException(
                FormValidationException ex) {

        return validationResponse(
            ex.getErrors()
        );
    }

    
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<AuthDtos.ValidationErrorResponse>
            handleMalformedRequest(
                HttpMessageNotReadableException ex) {

        return validationResponse(
            Map.of("request", INVALID_REQUEST)
        );
    }

    
    private ResponseEntity<AuthDtos.ValidationErrorResponse>
            validationResponse(Map<String, String> errors) {

        return ResponseEntity
            .badRequest()
            .cacheControl(CacheControl.noStore())
            .body(
                new AuthDtos.ValidationErrorResponse(
                    VALIDATION_FAILED,
                    errors
                )
            );
    }

    
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<AuthDtos.MessageResponse>
            handleDataIntegrityViolation(
                DataIntegrityViolationException ex) {

        return ResponseEntity
            .status(HttpStatus.CONFLICT)
            .body(
                new AuthDtos.MessageResponse(
                    "Registration conflict"
                )
            );
    }

    
    @ExceptionHandler({
        DataAccessException.class,
        RejectedExecutionException.class,
        IllegalStateException.class
    })
    public ResponseEntity<AuthDtos.MessageResponse>
            handleServiceUnavailable(
                RuntimeException ex) {

        return ResponseEntity
            .status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(
                new AuthDtos.MessageResponse(
                    "Authentication temporarily unavailable"
                )
            );
    }
}