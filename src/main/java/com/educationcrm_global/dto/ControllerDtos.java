package com.educationcrm_global.dto;

import com.educationcrm_global.entity.*;
import com.educationcrm_global.enums.*;
import org.springframework.data.domain.Page;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class ControllerDtos {
    private ControllerDtos() {}
    public record BanRequest(Boolean banned) {}
    public record FeedbackStatusRequest(FeedbackReadStatus status) {}
    public record InquiryStatusRequest(InquiryStatus status) {}
    public record ErrorResponse(int status, String message, Map<String,String> errors) {}
    public record PageResponse<T>(List<T> content, int page, int size, long totalElements, int totalPages) {
        public static <T> PageResponse<T> from(Page<T> page) {
            return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                    page.getTotalElements(), page.getTotalPages());
        }
    }

    // No persistence entities or audit metadata are exposed directly.
    public record CourseView(UUID id, String name, String description, String originalPrice,
                             String discountedPrice, String updatedOn, String imageUrl) {
        public static CourseView from(Course c) {
            return new CourseView(c.getId(), c.getName(), c.getDescription(), c.getOriginalPrice(),
                    c.getDiscountedPrice(), c.getUpdatedOn(), c.getImageUrl());
        }
    }
    public record FeedbackView(UUID id, String username, String userEmail, String feedback,
                               LocalDateTime submittedAt, FeedbackReadStatus status) {
        public static FeedbackView from(Feedback f) {
            return new FeedbackView(f.getId(), f.getUsername(), f.getUserEmail(),
                    f.getUserFeedback(), f.getDateOfTime(), f.getReadStatus());
        }
    }
    public record FollowUpView(UUID id, String phoneNumber, String followUpDate, String employeeEmail) {
        public static FollowUpView from(FollowUps f) {
            return new FollowUpView(f.getId(), f.getPhoneNumber(), f.getFollowUpDate(), f.getEmployeeEmail());
        }
    }
    public record InquiryView(UUID id, String phoneNumber, String name, String interestedCourse,
                              String discussion, InquiryType inquiryType, CallType callType,
                              InquiryStatus inquiryStatus, String employeeEmail, LocalDateTime dateOfInquiry) {
        public static InquiryView from(Inquiry i) {
            return new InquiryView(i.getId(), i.getPhoneNumber(), i.getName(), i.getInterestedCourse(),
                    i.getDiscussion(), i.getInquiryType(), i.getCallType(), i.getInquiryStatus(),
                    i.getEmployeeEmail(), i.getDateOfInquiry());
        }
    }
    public record OrderView(UUID id, String courseName, String amount, String userEmail,
                            LocalDateTime purchasedAt, String orderId) {
        public static OrderView from(Orders o) {
            return new OrderView(o.getId(), o.getCourseName(), o.getCourseAmount(),
                    o.getUserEmail(), o.getDateOfPurchase(), o.getOrderId());
        }
    }
    public record EmployeeOrderView(String orderId, String employeeEmail) {
        public static EmployeeOrderView from(EmployeeOrders o) {
            return new EmployeeOrderView(o.getOrderId(), o.getEmployeeEmail());
        }
    }
}
