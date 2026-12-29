package com.educationcrm_global.util;

import com.educationcrm_global.dto.AuthDtos;

import com.educationcrm_global.exception.FormValidationException;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Pattern;
import static com.educationcrm_global.util.ValidationConstants.*;

@Component
public class CustomFormValidator {

    private static final Pattern NAME = Pattern.compile(NAME_REGEX);
    private static final Pattern EMAIL = Pattern.compile(EMAIL_REGEX);
    private static final Pattern PHONE = Pattern.compile(PHONE_REGEX);
    private static final Pattern CITY = Pattern.compile(CITY_REGEX);
    private static final Pattern RESET_TOKEN = Pattern.compile(RESET_TOKEN_REGEX);

    public void validateRegistration(AuthDtos.RegisterRequest request) {
        requireRequest(request);
        Map<String, String> errors = new LinkedHashMap<>();
        validateName(request.name(), errors);
        validateEmail(request.email(), errors);
        validatePassword(request.password(), true, errors);
        validatePhone(request.phoneno(), errors);
        validateCity(request.city(), errors);
        rejectIfInvalid(errors);
    }

    public void validateProvisionMember(AuthDtos.ProvisionMemberRequest request) {
        requireRequest(request);
        Map<String, String> errors = new LinkedHashMap<>();
        validateName(request.name(), errors);
        validateEmail(request.email(), errors);
        validatePhone(request.phoneno(), errors);
        validateCity(request.city(), errors);
        rejectIfInvalid(errors);
    }

    public void validateLogin(AuthDtos.LoginRequest request) {
        requireRequest(request);
        Map<String, String> errors = new LinkedHashMap<>();
        validateEmail(request.email(), errors);
        // Login accepts existing passwords that predate the new-password minimum.
        validatePassword(request.password(), false, errors);
        rejectIfInvalid(errors);
    }

    public void validateForgotPassword(AuthDtos.ForgotPasswordRequest request) {
        requireRequest(request);
        Map<String, String> errors = new LinkedHashMap<>();
        validateEmail(request.email(), errors);
        rejectIfInvalid(errors);
    }

    public void validateResetPassword(AuthDtos.ResetPasswordRequest request) {
        requireRequest(request);
        Map<String, String> errors = new LinkedHashMap<>();
        validateResetToken(request.token(), errors);
        validatePassword(request.password(), true, errors);
        rejectIfInvalid(errors);
    }

    private static void validateName(String name, Map<String, String> errors) {
        if (isBlank(name)) {
            errors.put("name", NAME_REQUIRED);
        } else if (name.length() > NAME_MAX_LENGTH) {
            errors.put("name", NAME_TOO_LONG);
        } else if (!NAME.matcher(name).matches()) {
            errors.put("name", NAME_INVALID);
        } else if (name.trim().length() < NAME_MIN_LENGTH) {
            errors.put("name", NAME_TOO_SHORT);
        }
    }

    private static void validateEmail(String email, Map<String, String> errors) {
        if (isBlank(email)) {
            errors.put("email", EMAIL_REQUIRED);
        } else if (email.length() > EMAIL_MAX_LENGTH) {
            errors.put("email", EMAIL_TOO_LONG);
        } else if (!isValidEmail(email)) {
            errors.put("email", EMAIL_INVALID);
        }
    }
    public static boolean isValidEmail(String email) {
        if (email == null || email.length() > EMAIL_MAX_LENGTH
                || !EMAIL.matcher(email).matches()) {
            return false;
        }
        int at = email.indexOf('@');
        String local = email.substring(0, at);
        return local.length() <= EMAIL_LOCAL_MAX_LENGTH
            && !local.startsWith(".")
            && !local.endsWith(".")
            && !local.contains("..");
    }

    private static void validatePassword(
            String password, boolean newPassword, Map<String, String> errors) {
        if (isBlank(password)) {
            errors.put("password", PASSWORD_REQUIRED);
        } else if (newPassword && (password.length() < PASSWORD_MIN_LENGTH
                || password.length() > PASSWORD_MAX_LENGTH)) {
            errors.put("password", PASSWORD_LENGTH_INVALID);
        } else if (password.length() > PASSWORD_MAX_LENGTH) {
            errors.put("password", PASSWORD_TOO_LONG);
        } else if (password.getBytes(StandardCharsets.UTF_8).length > PASSWORD_MAX_UTF8_BYTES) {
            errors.put("password", PASSWORD_BYTES_INVALID);
        }
    }

    public static boolean isValidNewPassword(String password) {
        Map<String, String> errors = new LinkedHashMap<>();
        validatePassword(password, true, errors);
        return errors.isEmpty();
    }

    private static void validatePhone(String phone, Map<String, String> errors) {
        if (isBlank(phone)) {
            errors.put("phoneno", PHONE_REQUIRED);
        } else if (phone.length() != PHONE_LENGTH || !PHONE.matcher(phone).matches()) {
            errors.put("phoneno", PHONE_INVALID);
        }
    }
    private static void validateCity(String city, Map<String, String> errors) {
        if (city == null) {
            return; // Optional field.
        }
        if (city.length() > CITY_MAX_LENGTH) {
            errors.put("city", CITY_TOO_LONG);
        } else if (!CITY.matcher(city).matches()) {
            errors.put("city", CITY_INVALID);
        }
    }
    private static void validateResetToken(String token, Map<String, String> errors) {
        if (isBlank(token)) {
            errors.put("token", RESET_TOKEN_REQUIRED);
        } else if (token.length() != RESET_TOKEN_LENGTH || !RESET_TOKEN.matcher(token).matches()) {
            errors.put("token", RESET_TOKEN_INVALID);
        }
    }
    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
    private static void requireRequest(Object request) {
        if (request == null) {
            throw new FormValidationException(Map.of("request", REQUEST_REQUIRED));
        }
    }
    private static void rejectIfInvalid(Map<String, String> errors) {
        if (!errors.isEmpty()) {
            throw new FormValidationException(errors);
        }
    }
}