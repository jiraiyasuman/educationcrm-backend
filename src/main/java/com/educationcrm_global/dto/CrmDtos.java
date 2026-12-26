package com.educationcrm_global.dto;

import com.educationcrm_global.enums.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.UUID;

public final class CrmDtos {
    private CrmDtos() {}
    public record AccountView(UUID id, String name, String email, String phoneno,
                              String city, boolean banned, UserRole role) {}
    public record ProfileUpdate(String name, String phoneno, String city) {}
    public record CourseInput(String name, String description,
                              BigDecimal originalPrice, BigDecimal discountedPrice) {}
    public record FeedbackInput(String feedback) {}
    public record FollowUpInput(String phoneNumber, LocalDate followUpDate) {}
    public record InquiryInput(String phoneNumber, String name, String interestedCourse,
                               String discussion, InquiryType inquiryType, CallType callType,
                               InquiryStatus inquiryStatus) {}
    // Trusted, server-side payment data; never bind this directly to a public request.
    public record VerifiedOrder(String orderId, String paymentId, String studentEmail,
                                String courseName, BigDecimal paidAmount,
                                LocalDateTime purchasedAt, String employeeEmail) {}
    public record PurchasedCourse(String purchasedAt, String description, String imageUrl,
                                  String courseName, String updatedOn) {}
    public record CustomerCourse(String imageUrl, String courseName, BigDecimal courseAmount,
                                 String purchasedAt, String orderId, String paymentId) {}
    public record EmployeeSales(String name, String email, String phoneNumber, BigDecimal sales) {}
    public record DailyRevenue(String date, BigDecimal revenue) {}
    public record CourseSales(String courseName, long count) {}
    public record DailySales(String date, long count) {}
}
