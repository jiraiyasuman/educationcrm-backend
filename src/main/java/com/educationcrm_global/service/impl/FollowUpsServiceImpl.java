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
public class FollowUpsServiceImpl implements FollowUpsService {
    private final FollowUpsRepository followUps;
    private final CrmAccess access;

    public FollowUpsServiceImpl(FollowUpsRepository followUps, CrmAccess access) {
        this.followUps = followUps;
        this.access = access;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FollowUps addFollowUps(FollowUpInput input) {
        String employee = access.actor(EMPLOYEE);
        required(input, "follow-up");
        String number = phone(input.phoneNumber());
        LocalDate date = required(input.followUpDate(), "follow-up date");
        if (date.isBefore(LocalDate.now(ZoneOffset.UTC))) throw new ValidationException("Follow-up date cannot be in the past");
        List<FollowUps> matches = followUps.findByPhoneNumber(number).stream()
                .filter(f -> employee.equals(f.getEmployeeEmail())).toList();
        if (matches.size() > 1) throw new ExistDataException("Multiple follow-ups exist for this employee and phone");
        FollowUps f;
        if (matches.isEmpty()) {
            f = new FollowUps(); f.setPhoneNumber(number); f.setEmployeeEmail(employee); created(f, employee);
        } else {
            f = matches.get(0); updated(f, employee);
        }
        f.setFollowUpDate(date.toString());
        return followUps.save(f);
    }

    @Override
    public List<FollowUps> getMyFollowUps(LocalDate date) {
        return followUps.findByEmployeeEmailAndFollowUpDate(access.actor(EMPLOYEE), required(date, "date").toString());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteByPhoneNumber(String phoneNo) {
        String employee = access.actor(EMPLOYEE);
        List<FollowUps> rows = followUps.findByPhoneNumber(phone(phoneNo)).stream()
                .filter(f -> employee.equals(f.getEmployeeEmail())).toList();
        if (rows.isEmpty()) throw new ResourceNotFoundException("Follow-up not found");
        followUps.deleteAll(rows);
    }

    @Override
    public List<FollowUps> getEmployeeFollowUps(String employeeEmail) {
        access.current(ADMIN); return followUps.findByEmployeeEmail(email(employeeEmail));
    }
}
