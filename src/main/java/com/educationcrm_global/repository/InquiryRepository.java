package com.educationcrm_global.repository;

import com.educationcrm_global.entity.Inquiry;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import com.educationcrm_global.enums.InquiryStatus;
import com.educationcrm_global.enums.InquiryType;
import com.educationcrm_global.enums.CallType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
@Repository
public interface InquiryRepository extends JpaRepository<Inquiry, UUID> {
    List<Inquiry> findByPhoneNumber(String phoneNumber);
    Page<Inquiry> findByEmployeeEmail(String employeeEmail, Pageable pageable);
    Page<Inquiry> findByInquiryStatus(InquiryStatus inquiryStatus, Pageable pageable);
    Page<Inquiry> findByInquiryType(InquiryType inquiryType, Pageable pageable);
    Page<Inquiry> findByCallType(CallType callType, Pageable pageable);
    Page<Inquiry> findByEmployeeEmailAndInquiryStatus(
            String employeeEmail, InquiryStatus inquiryStatus, Pageable pageable);
}
