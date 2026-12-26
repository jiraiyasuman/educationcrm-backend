package com.educationcrm_global.exception;

public class RecoveryRateLimitExceededException extends RuntimeException {
    private final long retryAfterSeconds;
    public RecoveryRateLimitExceededException(long seconds) {
        super("Too many recovery requests");
        this.retryAfterSeconds = seconds;
    }
    public long getRetryAfterSeconds() { return retryAfterSeconds; }
}
