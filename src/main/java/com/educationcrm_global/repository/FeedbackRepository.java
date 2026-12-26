package com.educationcrm_global.repository;

import com.educationcrm_global.entity.Feedback;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.educationcrm_global.enums.FeedbackReadStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
@Repository
public interface FeedbackRepository extends JpaRepository<Feedback, UUID> {
    Page<Feedback> findByUserEmail(String userEmail, Pageable pageable);
    Page<Feedback> findByReadStatus(FeedbackReadStatus readStatus, Pageable pageable);
    long countByReadStatus(FeedbackReadStatus readStatus);
}
