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

public interface EmployeeService {
    AuthDtos.AccountResponse addEmployee(AuthDtos.RegisterRequest input);
    AccountView getEmployeeDetails(String employeeEmail);
    Page<AccountView> getAllEmployeeDetailsByPagination(Pageable pageable);
    AccountView updateEmployeeDetails(String employeeEmail, ProfileUpdate input);
    void deleteEmployeeDetails(String employeeEmail);
    AccountView updateEmployeeBanStatus(String employeeEmail, boolean banned);
}
