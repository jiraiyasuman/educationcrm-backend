package com.educationcrm_global.exception;

public class TooManyLoginRequestsException extends RuntimeException {
    private final long retryAfterSeconds;
    public TooManyLoginRequestsException(long retryAfterSeconds) {
        super("Too many login attempts. Try again later.");
        this.retryAfterSeconds = retryAfterSeconds;
    }
    public long getRetryAfterSeconds() { return retryAfterSeconds; }
}
