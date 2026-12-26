package com.educationcrm_global.aop;

/** Fixed actions prevent arbitrary client input becoming audit labels. */
public enum AuditAction {
    LOGIN,
    REGISTER,
    FORGOT_PASSWORD,
    RESET_PASSWORD,
    LOGOUT,
    BUSINESS_MUTATION
}
