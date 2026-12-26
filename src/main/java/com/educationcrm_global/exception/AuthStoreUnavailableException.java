package com.educationcrm_global.exception;

public class AuthStoreUnavailableException extends RuntimeException {
    public AuthStoreUnavailableException(Throwable cause) {
        super("Authentication store unavailable", cause);
    }
}
