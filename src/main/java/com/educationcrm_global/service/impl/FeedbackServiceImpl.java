package com.educationcrm_global.service.impl;

import com.educationcrm_global.dto.CrmDtos.*;
import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.entity.*;
import com.educationcrm_global.enums.*;
import java.util.*;
import java.time.*;
import java.math.BigDecimal;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;

import com.educationcrm_global.service.*;
import com.educationcrm_global.repository.*;
import com.educationcrm_global.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Example;
import org.springframework.security.access.AccessDeniedException;
import static com.educationcrm_global.enums.UserRole.*;
import static com.educationcrm_global.service.impl.ServiceChecks.*;

@Service
@Transactional(readOnly = true)
public class FeedbackServiceImpl implements FeedbackService {
    private final FeedbackRepository feedbacks;
    private final CrmAccess access;

    public FeedbackServiceImpl(FeedbackRepository feedbacks, CrmAccess access) {
        this.feedbacks = feedbacks;
        this.access = access;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Feedback sendFeedback(FeedbackInput input) {
        Account student = access.current(STUDENT);
        required(input, "feedback");
        Feedback feedback = new Feedback();
        feedback.setUsername(student.getName()); feedback.setUserEmail(student.getEmail());
        feedback.setUserFeedback(text(input.feedback(), "feedback", 255));
        feedback.setReadStatus(FeedbackReadStatus.UNREAD);
        feedback.setDateOfTime(LocalDateTime.now(ZoneOffset.UTC));
        created(feedback, student.getEmail());
        return feedbacks.save(feedback);
    }

    @Override
    public Page<Feedback> getAllFeedbacksByPagination(Pageable pageable) {
        access.current(ADMIN); return feedbacks.findAll(page(pageable));
    }

    @Override
    public Page<Feedback> getFeedbacksByStatus(FeedbackReadStatus status, Pageable pageable) {
        access.current(ADMIN); return feedbacks.findByReadStatus(required(status, "status"), page(pageable));
    }

    @Override
    public long countUnreadFeedback() {
        access.current(ADMIN); return feedbacks.countByReadStatus(FeedbackReadStatus.UNREAD);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateFeedbackStatus(UUID id, FeedbackReadStatus status) {
        String actor = access.actor(ADMIN);
        Feedback feedback = feedbacks.findById(required(id, "id")).orElseThrow(() -> new ResourceNotFoundException("Feedback not found"));
        feedback.setReadStatus(required(status, "status")); updated(feedback, actor);
        return true;
    }
}
