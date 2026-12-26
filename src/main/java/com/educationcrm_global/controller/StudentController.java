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

@RestController
public class StudentController {
private final StudentService students;
private final CrmFormValidator validator;
public StudentController(StudentService students, CrmFormValidator validator) {
    this.students = students; this.validator = validator;
}
@GetMapping("/api/v1/admin/students")
@PreAuthorize("hasRole('ADMIN')")
public PageResponse<AccountView> list(@RequestParam(name="page", defaultValue="0") int page,
        @RequestParam(name="size", defaultValue="20") int size,
        @RequestParam(name="sort", defaultValue="name") String sort,
        @RequestParam(name="direction", defaultValue="ASC") String direction) {
    return PageResponse.from(students.getAllUserDetailsByPagination(
            validator.page(page,size,sort,direction,Set.of("name","email","id"))));
}
@GetMapping("/api/v1/admin/students/detail")
@PreAuthorize("hasRole('ADMIN')")
public AccountView detail(@RequestParam("email") String email) {
    validator.email(email); return students.getCustomerDetails(email);
}
@PatchMapping("/api/v1/admin/students/ban-status")
@PreAuthorize("hasRole('ADMIN')")
public AccountView ban(@RequestParam("email") String email, @RequestBody BanRequest input) {
    validator.email(email); validator.ban(input);
    return students.updateUserBanStatus(email, input.banned());
}
@GetMapping("/api/v1/student/profile")
@PreAuthorize("hasRole('STUDENT')")
public AccountView profile() { return students.getCustomerDetails(null); }

@PutMapping("/api/v1/student/profile")
@PreAuthorize("hasRole('STUDENT')")
public AccountView profileUpdate(@RequestBody ProfileUpdate input) {
    validator.profile(input); return students.updateProfile(input);
}
}
