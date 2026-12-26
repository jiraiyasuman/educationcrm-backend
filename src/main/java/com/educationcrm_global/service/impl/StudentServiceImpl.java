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
public class StudentServiceImpl implements StudentService {
    private final StudentRepository students;
    private final CrmAccess access;

    public StudentServiceImpl(StudentRepository students, CrmAccess access) {
        this.students = students;
        this.access = access;
    }

    @Override
    public Page<AccountView> getAllUserDetailsByPagination(Pageable pageable) {
        access.current(ADMIN); return students.findAll(page(pageable)).map(a -> view(a, STUDENT));
    }

    @Override
    public AccountView getCustomerDetails(String userEmail) {
        return view(find(access.studentScope(userEmail)), STUDENT);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AccountView updateUserBanStatus(String userEmail, boolean banned) {
        access.current(ADMIN);
        Student student = students.lockByEmail(email(userEmail))
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (student.isBanStatus() != banned) {
            student.setBanStatus(banned);
            student.invalidateAllTokens();
            student.clearResetToken();
        }
        return view(student, STUDENT);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AccountView updateProfile(ProfileUpdate input) {
        String own = access.actor(STUDENT);
        Student student = students.lockByEmail(own).orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        required(input, "profile");
        student.setName(name(input.name())); student.setPhoneno(phone(input.phoneno())); student.setCity(city(input.city()));
        return view(student, STUDENT);
    }

    private Student find(String email) {
        return students.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Student not found"));
    }
}
