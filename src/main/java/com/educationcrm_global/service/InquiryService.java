package com.educationcrm_global.service;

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

public interface InquiryService {
    Inquiry addNewInquiry(InquiryInput input);
    List<Inquiry> findInquiriesUsingPhno(String phoneno);
    Page<Inquiry> getInquiriesByStatus(InquiryStatus status, Pageable pageable);
    Inquiry updateInquiryStatus(UUID id, InquiryStatus status);
}
