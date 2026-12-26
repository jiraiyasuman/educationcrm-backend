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
public class InquiryServiceImpl implements InquiryService {
    private final InquiryRepository inquiries;
    private final CourseRepository courses;
    private final CrmAccess access;

    public InquiryServiceImpl(InquiryRepository inquiries, CourseRepository courses, CrmAccess access) {
        this.inquiries = inquiries;
        this.courses = courses;
        this.access = access;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Inquiry addNewInquiry(InquiryInput input) {
        String employee = access.actor(EMPLOYEE); required(input, "inquiry");
        String course = text(input.interestedCourse(), "course name", 255);
        if (!courses.existsByName(course)) throw new ResourceNotFoundException("Course not found");
        Inquiry i = new Inquiry();
        i.setPhoneNumber(phone(input.phoneNumber())); i.setName(name(input.name()));
        i.setInterestedCourse(course); i.setDiscussion(text(input.discussion(), "discussion", 255));
        i.setInquiryType(required(input.inquiryType(), "inquiry type"));
        i.setCallType(required(input.callType(), "call type"));
        i.setInquiryStatus(required(input.inquiryStatus(), "inquiry status"));
        i.setEmployeeEmail(employee); i.setDateOfInquiry(LocalDateTime.now(ZoneOffset.UTC)); created(i, employee);
        return inquiries.save(i);
    }

    @Override
    public List<Inquiry> findInquiriesUsingPhno(String phoneno) {
        var p = access.require(ADMIN, EMPLOYEE);
        String actor = access.actor(p.role());
        return inquiries.findByPhoneNumber(phone(phoneno)).stream()
            .filter(i -> p.role() == ADMIN || actor.equals(i.getEmployeeEmail())).toList();
    }

    @Override
    public Page<Inquiry> getInquiriesByStatus(InquiryStatus status, Pageable pageable) {
        var p = access.require(ADMIN, EMPLOYEE); String actor = access.actor(p.role());
        required(status, "status"); page(pageable);
        return p.role() == ADMIN ? inquiries.findByInquiryStatus(status, pageable)
            : inquiries.findByEmployeeEmailAndInquiryStatus(actor, status, pageable);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Inquiry updateInquiryStatus(UUID id, InquiryStatus status) {
        var p = access.require(ADMIN, EMPLOYEE); String actor = access.actor(p.role());
        Inquiry i = inquiries.findById(required(id, "id")).orElseThrow(() -> new ResourceNotFoundException("Inquiry not found"));
        if (p.role() == EMPLOYEE && !actor.equals(i.getEmployeeEmail())) throw new AccessDeniedException("Access denied");
        i.setInquiryStatus(required(status, "status")); updated(i, actor); return i;
    }
}
