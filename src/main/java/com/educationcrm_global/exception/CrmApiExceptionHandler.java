package com.educationcrm_global.exception;

import com.educationcrm_global.dto.ControllerDtos.ErrorResponse;
import java.io.IOException;
import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class CrmApiExceptionHandler {
    // Existing targeted AuthExceptionHandler and CacheExceptionAdvice run first.

    @ExceptionHandler(FormValidationException.class)
    public ResponseEntity<ErrorResponse> invalidForm(FormValidationException ex) {
        return response(400,"Request validation failed",ex.getErrors());
    }
    @ExceptionHandler({HttpMessageNotReadableException.class, ServletRequestBindingException.class,
        MissingServletRequestPartException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ErrorResponse> malformed(Exception ex) {
        return response(400,"Invalid or missing request data",Map.of("request","Check the request format and required parameters"));
    }
    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<ErrorResponse> validation(ValidationException ex) {
        return response(400,ex.getMessage() == null ? "Invalid request" : ex.getMessage(),Map.of());
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> badArgument(IllegalArgumentException ex) {
        return response(400,"Invalid argument",Map.of());
    }
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> missing(ResourceNotFoundException ex) {
        return response(404,"Requested record was not found",Map.of());
    }
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> unknownRoute(NoResourceFoundException ex) {
        return response(404,"Resource not found",Map.of());
    }
    @ExceptionHandler(ExistDataException.class)
    public ResponseEntity<ErrorResponse> conflict(ExistDataException ex) {
        return response(409,ex.getMessage() == null ? "Record conflict" : ex.getMessage(),Map.of());
    }
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> constraint(DataIntegrityViolationException ex) {
        return response(409,"Request conflicts with existing data",Map.of());
    }
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponse> forbidden(AccessDeniedException ex) {
        return response(403,"Access denied",Map.of());
    }
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ErrorResponse> uploadSize(MaxUploadSizeExceededException ex) {
        return response(413,"File exceeds upload size limit",Map.of());
    }
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ErrorResponse> unsupported(HttpMediaTypeNotSupportedException ex) {
        return response(415,"Unsupported content type",Map.of());
    }
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> method(HttpRequestMethodNotSupportedException ex) {
        ResponseEntity.BodyBuilder builder = ResponseEntity.status(405).cacheControl(CacheControl.noStore());
        if (ex.getSupportedHttpMethods() != null)
            builder.allow(ex.getSupportedHttpMethods().toArray(HttpMethod[]::new));
        return builder.body(new ErrorResponse(405,"Method not allowed",Map.of()));
    }
    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> status(ResponseStatusException ex) {
        int code = ex.getStatusCode().value();
        HttpStatus status = HttpStatus.resolve(code);
        return response(code,status == null ? "Request failed" : status.getReasonPhrase(),Map.of());
    }
    @ExceptionHandler({DataAccessResourceFailureException.class, TransientDataAccessException.class})
    public ResponseEntity<ErrorResponse> dbUnavailable(DataAccessException ex) {
        return response(503,"Data service temporarily unavailable",Map.of());
    }
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> dbError(DataAccessException ex) {
        return response(500,"Unable to process database request",Map.of());
    }
    @ExceptionHandler(IOException.class)
    public ResponseEntity<ErrorResponse> storage(IOException ex) {
        return response(500,"Unable to process file",Map.of());
    }

    private ResponseEntity<ErrorResponse> response(int status,String message,Map<String,String> errors) {
        return ResponseEntity.status(status).cacheControl(CacheControl.noStore())
                .body(new ErrorResponse(status,message,errors));
    }
}
