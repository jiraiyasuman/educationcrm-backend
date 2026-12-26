package com.educationcrm_global.cache;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
public class CacheBusyException extends RuntimeException {
    public CacheBusyException() { super("Data is being refreshed. Please retry shortly."); }
}
