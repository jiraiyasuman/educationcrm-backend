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
public class EmployeeServiceImpl implements EmployeeService {
    private final EmployeeRepository employees;
    private final AuthService auth;
    private final CrmAccess access;

    public EmployeeServiceImpl(EmployeeRepository employees, AuthService auth, CrmAccess access) {
        this.employees = employees;
        this.auth = auth;
        this.access = access;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AuthDtos.AccountResponse addEmployee(AuthDtos.RegisterRequest input) {
        access.current(ADMIN); return auth.register(EMPLOYEE, input);
    }

    @Override
    public AccountView getEmployeeDetails(String employeeEmail) {
        var principal = access.require(ADMIN, EMPLOYEE);
        String target = email(employeeEmail);
        String own = access.actor(principal.role());
        if (principal.role() == EMPLOYEE && !own.equals(target)) throw new AccessDeniedException("Access denied");
        return view(employees.findByEmail(target).orElseThrow(() -> new ResourceNotFoundException("Employee not found")), EMPLOYEE);
    }

    @Override
    public Page<AccountView> getAllEmployeeDetailsByPagination(Pageable pageable) {
        access.current(ADMIN); return employees.findAll(page(pageable)).map(a -> view(a, EMPLOYEE));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AccountView updateEmployeeDetails(String employeeEmail, ProfileUpdate input) {
        access.current(ADMIN);
        Employee employee = locked(employeeEmail);
        required(input, "profile");
        employee.setName(name(input.name())); employee.setPhoneno(phone(input.phoneno())); employee.setCity(city(input.city()));
        return view(employee, EMPLOYEE);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteEmployeeDetails(String employeeEmail) {
        access.current(ADMIN);
        // Soft-disable so historical order attribution remains intact.
        setBanned(locked(employeeEmail), true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AccountView updateEmployeeBanStatus(String employeeEmail, boolean banned) {
        access.current(ADMIN);
        Employee employee = locked(employeeEmail);
        setBanned(employee, banned);
        return view(employee, EMPLOYEE);
    }

    private Employee locked(String email) {
        return employees.lockByEmail(ServiceChecks.email(email))
            .orElseThrow(() -> new ResourceNotFoundException("Employee not found"));
    }
    private void setBanned(Employee e, boolean banned) {
        if (e.isBanStatus() != banned) {
            e.setBanStatus(banned); e.invalidateAllTokens(); e.clearResetToken();
        }
    }
}
