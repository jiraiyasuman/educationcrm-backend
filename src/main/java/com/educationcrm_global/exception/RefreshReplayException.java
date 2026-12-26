package com.educationcrm_global.exception;

import org.springframework.security.authentication.BadCredentialsException;

public class RefreshReplayException extends BadCredentialsException {
    public RefreshReplayException() { super("Invalid session"); }
}
