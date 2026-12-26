package com.educationcrm_global.cache;

import java.util.Map;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
public class CacheExceptionAdvice {
    @ExceptionHandler(CacheBusyException.class)
    public ResponseEntity<Map<String, String>> busy(CacheBusyException ex) {
        return ResponseEntity.status(503).header("Retry-After", "2")
                .body(Map.of("message", ex.getMessage()));
    }
}
