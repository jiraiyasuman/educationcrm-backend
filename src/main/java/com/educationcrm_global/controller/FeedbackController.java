package com.educationcrm_global.controller;

import com.educationcrm_global.dto.CrmDtos.*;
import com.educationcrm_global.dto.ControllerDtos.*;
import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.enums.*;
import com.educationcrm_global.service.*;
import com.educationcrm_global.util.CrmFormValidator;
import com.educationcrm_global.util.CustomFormValidator;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import com.educationcrm_global.exception.ResourceNotFoundException;

@RestController
public class FeedbackController {
private final FeedbackService feedback;
private final CrmFormValidator validator;
public FeedbackController(FeedbackService feedback, CrmFormValidator validator) {
    this.feedback = feedback; this.validator = validator;
}
@PostMapping("/api/v1/student/feedback")
@PreAuthorize("hasRole('STUDENT')")
public ResponseEntity<FeedbackView> send(@RequestBody FeedbackInput input) {
    validator.feedback(input);
    return ResponseEntity.status(HttpStatus.CREATED).body(FeedbackView.from(feedback.sendFeedback(input)));
}
@GetMapping("/api/v1/admin/feedback")
@PreAuthorize("hasRole('ADMIN')")
public PageResponse<FeedbackView> list(
        @RequestParam(name="status", required=false) FeedbackReadStatus status,
        @RequestParam(name="page", defaultValue="0") int page,
        @RequestParam(name="size", defaultValue="20") int size,
        @RequestParam(name="sort", defaultValue="dateOfTime") String sort,
        @RequestParam(name="direction", defaultValue="DESC") String direction) {
    var pageable = validator.page(page,size,sort,direction,Set.of("dateOfTime","username","id","readStatus"));
    var result = status == null ? feedback.getAllFeedbacksByPagination(pageable)
            : feedback.getFeedbacksByStatus(status,pageable);
    return PageResponse.from(result.map(FeedbackView::from));
}
@GetMapping("/api/v1/admin/feedback/unread-count")
@PreAuthorize("hasRole('ADMIN')")
public Map<String,Long> count() { return Map.of("count", feedback.countUnreadFeedback()); }

@PatchMapping("/api/v1/admin/feedback/{id}/status")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<Void> update(@PathVariable("id") UUID id, @RequestBody FeedbackStatusRequest input) {
    validator.feedbackStatus(input);
    if (!feedback.updateFeedbackStatus(id,input.status())) throw new ResourceNotFoundException("Feedback not found");
    return ResponseEntity.noContent().build();
}
}
