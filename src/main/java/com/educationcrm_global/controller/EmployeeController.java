package com.educationcrm_global.controller;

import com.educationcrm_global.dto.CrmDtos.*;
import com.educationcrm_global.dto.ControllerDtos.*;
import com.educationcrm_global.dto.AuthDtos;
import com.educationcrm_global.enums.*;
import com.educationcrm_global.service.*;
import com.educationcrm_global.util.CrmFormValidator;
import com.educationcrm_global.util.CustomFormValidator;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import com.educationcrm_global.service.impl.CrmAccess;

@RestController
public class EmployeeController {
private final EmployeeService employees;
private final CrmFormValidator validator;
private final CrmAccess access;
public EmployeeController(EmployeeService employees, CrmFormValidator validator, CrmAccess access) {
    this.employees = employees; this.validator = validator; this.access = access;
}
@GetMapping("/api/v1/admin/employees")
@PreAuthorize("hasRole('ADMIN')")
public PageResponse<AccountView> list(@RequestParam(name="page", defaultValue="0") int page,
        @RequestParam(name="size", defaultValue="20") int size,
        @RequestParam(name="sort", defaultValue="name") String sort,
        @RequestParam(name="direction", defaultValue="ASC") String direction) {
    return PageResponse.from(employees.getAllEmployeeDetailsByPagination(
            validator.page(page,size,sort,direction,Set.of("name","email","id"))));
}
@GetMapping("/api/v1/admin/employees/detail")
@PreAuthorize("hasRole('ADMIN')")
public AccountView detail(@RequestParam("email") String email) {
    validator.email(email); return employees.getEmployeeDetails(email);
}
@PutMapping("/api/v1/admin/employees")
@PreAuthorize("hasRole('ADMIN')")
public AccountView update(@RequestParam("email") String email, @RequestBody ProfileUpdate input) {
    validator.email(email); validator.profile(input);
    return employees.updateEmployeeDetails(email,input);
}
@PatchMapping("/api/v1/admin/employees/ban-status")
@PreAuthorize("hasRole('ADMIN')")
public AccountView ban(@RequestParam("email") String email, @RequestBody BanRequest input) {
    validator.email(email); validator.ban(input);
    return employees.updateEmployeeBanStatus(email,input.banned());
}
@DeleteMapping("/api/v1/admin/employees")
@PreAuthorize("hasRole('ADMIN')")
public ResponseEntity<Void> deactivate(@RequestParam("email") String email) {
    validator.email(email); employees.deleteEmployeeDetails(email);
    return ResponseEntity.noContent().build();
}
@GetMapping("/api/v1/employee/profile")
@PreAuthorize("hasRole('EMPLOYEE')")
public AccountView profile() { return employees.getEmployeeDetails(access.actor(UserRole.EMPLOYEE)); }
}
