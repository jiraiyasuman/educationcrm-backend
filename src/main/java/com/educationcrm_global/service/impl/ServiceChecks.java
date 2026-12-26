package com.educationcrm_global.service.impl;

import com.educationcrm_global.entity.*;
import com.educationcrm_global.dto.CrmDtos.AccountView;
import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.exception.ValidationException;
import com.educationcrm_global.util.CustomFormValidator;
import com.educationcrm_global.util.ValidationConstants;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Locale;
import org.springframework.data.domain.Pageable;

final class ServiceChecks {
    private ServiceChecks() {}
    static <T> T required(T value, String field) {
        if (value == null) throw new ValidationException(field + " is required");
        return value;
    }
    static String text(String value, String field, int max) {
        if (value == null || value.isBlank() || value.strip().length() > max)
            throw new ValidationException(field + " is required and must not exceed " + max + " characters");
        return value.strip();
    }
    static String email(String value) {
        if (!CustomFormValidator.isValidEmail(value))
            throw new ValidationException(ValidationConstants.EMAIL_INVALID);
        return value.toLowerCase(Locale.ROOT);
    }
    static String phone(String value) {
        if (value == null || !value.matches(ValidationConstants.PHONE_REGEX))
            throw new ValidationException(ValidationConstants.PHONE_INVALID);
        return value;
    }
    static String name(String value) {
        String n = text(value, "name", ValidationConstants.NAME_MAX_LENGTH);
        if (!n.matches(ValidationConstants.NAME_REGEX))
            throw new ValidationException(ValidationConstants.NAME_INVALID);
        return n;
    }
    static String city(String value) {
        if (value == null) return null;
        if (value.length() > ValidationConstants.CITY_MAX_LENGTH || !value.matches(ValidationConstants.CITY_REGEX))
            throw new ValidationException(ValidationConstants.CITY_INVALID);
        return value.strip();
    }
    static BigDecimal money(BigDecimal value) {
        try {
            BigDecimal n = required(value, "amount").setScale(2, RoundingMode.UNNECESSARY);
            if (n.signum() < 0 || n.precision() > 19) throw new ArithmeticException();
            return n;
        } catch (ArithmeticException ex) {
            throw new ValidationException("Amount must be non-negative with at most two decimal places and 17 integer digits");
        }
    }
    static BigDecimal decimal(Object value) { return new BigDecimal(String.valueOf(value)); }
    static String string(Object value) { return value == null ? null : value.toString(); }
    static Pageable page(Pageable p) {
        if (p == null || p.isUnpaged() || p.getPageSize() > 100)
            throw new ValidationException("Page size must be between 1 and 100");
        return p;
    }
    static AccountView view(Account a, UserRole role) {
        return new AccountView(a.getId(), a.getName(), a.getEmail(), a.getPhoneno(),
                a.getCity(), a.isBanStatus(), role);
    }
    static void created(BaseEntity e, String actor) {
        Instant now = Instant.now();
        e.setCreatedAt(now); e.setUpdatedAt(now);
        e.setCreatedBy(actor); e.setUpdatedBy(actor);
    }
    static void updated(BaseEntity e, String actor) {
        e.setUpdatedAt(Instant.now()); e.setUpdatedBy(actor);
    }
}
