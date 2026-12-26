package com.educationcrm_global.util;

import com.educationcrm_global.dto.CrmDtos.*;
import com.educationcrm_global.dto.ControllerDtos.*;
import com.educationcrm_global.exception.FormValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.*;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;
import static com.educationcrm_global.util.ValidationConstants.*;
import static com.educationcrm_global.util.CrmValidationConstants.*;

@Component
public class CrmFormValidator {

    public void course(CourseInput input, MultipartFile image, boolean imageRequired) {
        require(input);
        Map<String,String> e = new LinkedHashMap<>();
        text(input.name(), "name", e);
        text(input.description(), "description", e);
        money(input.originalPrice(), "originalPrice", e);
        money(input.discountedPrice(), "discountedPrice", e);
        if (!e.containsKey("originalPrice") && !e.containsKey("discountedPrice")
                && input.discountedPrice().compareTo(input.originalPrice()) > 0)
            e.put("discountedPrice", "Discounted price cannot exceed original price");
        if (image == null || image.isEmpty()) {
            if (imageRequired) e.put("image", "Course image is required");
        } else if (image.getSize() > IMAGE_MAX_BYTES) {
            e.put("image", "Image must not exceed 5 MB");
        } else if (!"image/jpeg".equalsIgnoreCase(image.getContentType())
                && !"image/png".equalsIgnoreCase(image.getContentType())) {
            e.put("image", "Only JPEG and PNG images are supported");
        }
        reject(e);
    }
    public void profile(ProfileUpdate input) {
        require(input);
        Map<String,String> e = new LinkedHashMap<>();
        name(input.name(), e); phone(input.phoneno(), "phoneno", e);
        if (input.city() != null && (input.city().length() > CITY_MAX_LENGTH || !input.city().matches(CITY_REGEX)))
            e.put("city", CITY_INVALID);
        reject(e);
    }
    public void feedback(FeedbackInput input) {
        require(input); Map<String,String> e = new LinkedHashMap<>();
        text(input.feedback(), "feedback", e); reject(e);
    }
    public void followUp(FollowUpInput input) {
        require(input); Map<String,String> e = new LinkedHashMap<>();
        phone(input.phoneNumber(), "phoneNumber", e);
        if (input.followUpDate() == null) e.put("followUpDate", "Follow-up date is required");
        else if (input.followUpDate().isBefore(LocalDate.now(ZoneOffset.UTC)))
            e.put("followUpDate", "Follow-up date cannot be in the past");
        reject(e);
    }
    public void inquiry(InquiryInput input) {
        require(input); Map<String,String> e = new LinkedHashMap<>();
        phone(input.phoneNumber(), "phoneNumber", e); name(input.name(), e);
        text(input.interestedCourse(), "interestedCourse", e);
        text(input.discussion(), "discussion", e);
        required(input.inquiryType(), "inquiryType", e);
        required(input.callType(), "callType", e);
        required(input.inquiryStatus(), "inquiryStatus", e);
        reject(e);
    }
    public void ban(BanRequest input) { require(input); value(input.banned(), "banned"); }
    public void feedbackStatus(FeedbackStatusRequest input) { require(input); value(input.status(), "status"); }
    public void inquiryStatus(InquiryStatusRequest input) { require(input); value(input.status(), "status"); }
    public void email(String email) {
        if (!CustomFormValidator.isValidEmail(email)) throw new FormValidationException(Map.of("email", EMAIL_INVALID));
    }
    public void phone(String phone) {
        Map<String,String> e = new LinkedHashMap<>(); phone(phone, "phoneNumber", e); reject(e);
    }
    public void text(String input, String field) {
        Map<String,String> e = new LinkedHashMap<>(); text(input, field, e); reject(e);
    }
    public void value(Object value, String field) {
        if (value == null) throw new FormValidationException(Map.of(field, "Field is required"));
    }

    public Pageable page(int page, int size, String sort, String direction, Set<String> allowedSorts) {
        Map<String,String> e = new LinkedHashMap<>();
        if (page < 0 || page > PAGE_MAX) e.put("page", "Page must be between 0 and " + PAGE_MAX);
        if (size < 1 || size > PAGE_SIZE_MAX) e.put("size", "Size must be between 1 and " + PAGE_SIZE_MAX);
        if (sort == null || !allowedSorts.contains(sort)) e.put("sort", "Unsupported sort field");
        Sort.Direction dir = null;
        try { dir = Sort.Direction.fromString(direction); }
        catch (IllegalArgumentException ex) { e.put("direction", "Direction must be ASC or DESC"); }
        reject(e);
        return PageRequest.of(page, size, Sort.by(dir, sort));
    }
    private static void require(Object input) {
        if (input == null) throw new FormValidationException(Map.of("request", REQUEST_REQUIRED));
    }
    private static void required(Object input, String field, Map<String,String> e) {
        if (input == null) e.put(field, "Field is required");
    }
    private static void text(String input, String field, Map<String,String> e) {
        if (input == null || input.isBlank()) e.put(field, "Field is required");
        else if (input.strip().length() > TEXT_MAX) e.put(field, "Must not exceed " + TEXT_MAX + " characters");
    }
    private static void name(String input, Map<String,String> e) {
        if (input == null || input.isBlank()) e.put("name", NAME_REQUIRED);
        else if (input.strip().length() > NAME_MAX_LENGTH) e.put("name", NAME_TOO_LONG);
        else if (!input.strip().matches(NAME_REGEX)) e.put("name", NAME_INVALID);
    }
    private static void phone(String input, String field, Map<String,String> e) {
        if (input == null || !input.matches(PHONE_REGEX)) e.put(field, PHONE_INVALID);
    }
    private static void money(BigDecimal amount, String field, Map<String,String> e) {
        if (amount == null) { e.put(field, "Price is required"); return; }
        if (amount.signum() < 0 || amount.scale() > MONEY_SCALE ||
                (long) amount.precision() - amount.scale() > MONEY_PRECISION - MONEY_SCALE ||
                amount.scale() < -MONEY_PRECISION) {
            e.put(field, "Use a non-negative amount with at most 17 integer digits and 2 decimal places");
        }
    }
    private static void reject(Map<String,String> e) {
        if (!e.isEmpty()) throw new FormValidationException(e);
    }
}
