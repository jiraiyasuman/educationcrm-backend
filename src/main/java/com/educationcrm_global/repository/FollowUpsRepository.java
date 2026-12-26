package com.educationcrm_global.repository;

import com.educationcrm_global.entity.FollowUps;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface FollowUpsRepository extends JpaRepository<FollowUps, UUID> {
    List<FollowUps> findByPhoneNumber(String phoneNumber);
    List<FollowUps> findByEmployeeEmailAndFollowUpDate(String employeeEmail, String followUpDate);
    List<FollowUps> findByEmployeeEmail(String employeeEmail);
}
