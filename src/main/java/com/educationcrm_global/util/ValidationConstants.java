package com.educationcrm_global.util;

/** Shared form validation rules and safe, user-facing messages. */
public final class ValidationConstants {
    private ValidationConstants() {}

    public static final int NAME_MAX_LENGTH = 100;
    public static final int EMAIL_MAX_LENGTH = 254;
    public static final int EMAIL_LOCAL_MAX_LENGTH = 64;
    public static final int PASSWORD_MIN_LENGTH = 12;
    public static final int PASSWORD_MAX_LENGTH = 72;
    public static final int PASSWORD_MAX_UTF8_BYTES = 72;
    public static final int PHONE_LENGTH = 10;
    public static final int CITY_MAX_LENGTH = 100;
    public static final int RESET_TOKEN_LENGTH = 43;

    public static final int NAME_MIN_LENGTH = 3;
    // English letters and ordinary spaces only. No digits, punctuation or tabs.
    public static final String ALPHABET_REGEX = " *[A-Za-z]+(?: +[A-Za-z]+)* *";
    public static final String NAME_REGEX = ALPHABET_REGEX;
    public static final String EMAIL_REGEX =
        "[A-Za-z0-9.!#$%&'*+/=?^_{`|}~-]+@(?:[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?\\.)+[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?";
    public static final String PHONE_REGEX = "[0-9]{" + PHONE_LENGTH + "}";
    public static final String CITY_REGEX = "(?:" + ALPHABET_REGEX + "| *)";
    public static final String RESET_TOKEN_REGEX = "[A-Za-z0-9_-]{" + RESET_TOKEN_LENGTH + "}";

    public static final String VALIDATION_FAILED = "Request validation failed";
    public static final String REQUEST_REQUIRED = "Request body is required";
    public static final String INVALID_REQUEST = "Invalid or malformed request body";

    public static final String NAME_REQUIRED = "Name is required";
    public static final String NAME_TOO_SHORT = "Name must contain at least 3 characters";
    public static final String NAME_TOO_LONG = "Name must not exceed 100 characters";
    public static final String NAME_INVALID = "Name must contain only English letters and spaces";

    public static final String EMAIL_REQUIRED = "Email is required";
    public static final String EMAIL_INVALID = "Enter a valid email address";
    public static final String EMAIL_TOO_LONG = "Email must not exceed 254 characters";

    public static final String PASSWORD_REQUIRED = "Password is required";
    public static final String PASSWORD_LENGTH_INVALID = "Password must be between 12 and 72 characters";
    public static final String PASSWORD_TOO_LONG = "Password must not exceed 72 characters";
    public static final String PASSWORD_BYTES_INVALID = "Password must not exceed 72 UTF-8 bytes";

    public static final String PHONE_REQUIRED = "Phone number is required";
    public static final String PHONE_INVALID = "Phone number must contain exactly 10 digits";

    public static final String CITY_TOO_LONG = "City must not exceed 100 characters";
    public static final String CITY_INVALID = "City must contain only English letters and spaces";

    public static final String RESET_TOKEN_REQUIRED = "Reset token is required";
    public static final String RESET_TOKEN_INVALID = "Invalid reset token format";
}
