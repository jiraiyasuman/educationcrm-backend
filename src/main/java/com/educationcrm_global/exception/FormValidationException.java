package com.educationcrm_global.exception;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/** Unchecked exception, safe to map to HTTP 400. Never store rejected input values. */
public final class FormValidationException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    private final Map<String, String> errors;

    public FormValidationException(Map<String, String> errors) {
        super("Request validation failed");
        this.errors = Collections.unmodifiableMap(new LinkedHashMap<>(errors));
    }

    public Map<String, String> getErrors() {
        return errors;
    }
}
