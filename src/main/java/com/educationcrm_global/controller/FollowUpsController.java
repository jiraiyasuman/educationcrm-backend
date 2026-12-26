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
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;

@RestController
public class FollowUpsController {
private final FollowUpsService followUps;
private final CrmFormValidator validator;
public FollowUpsController(FollowUpsService followUps, CrmFormValidator validator) {
    this.followUps = followUps; this.validator = validator;
}
// Upsert: the service keeps one follow-up per employee/phone pair.
@PutMapping("/api/v1/employee/follow-ups")
@PreAuthorize("hasRole('EMPLOYEE')")
public FollowUpView upsert(@RequestBody FollowUpInput input) {
    validator.followUp(input); return FollowUpView.from(followUps.addFollowUps(input));
}
@GetMapping("/api/v1/employee/follow-ups")
@PreAuthorize("hasRole('EMPLOYEE')")
public List<FollowUpView> list(@RequestParam("date") @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date) {
    validator.value(date, "date");
    return followUps.getMyFollowUps(date).stream().map(FollowUpView::from).toList();
}
@DeleteMapping("/api/v1/employee/follow-ups")
@PreAuthorize("hasRole('EMPLOYEE')")
public ResponseEntity<Void> delete(@RequestParam("phoneNumber") String phone) {
    validator.phone(phone); followUps.deleteByPhoneNumber(phone);
    return ResponseEntity.noContent().build();
}
@GetMapping("/api/v1/admin/follow-ups")
@PreAuthorize("hasRole('ADMIN')")
public List<FollowUpView> employeeList(@RequestParam("employeeEmail") String email) {
    validator.email(email); return followUps.getEmployeeFollowUps(email).stream().map(FollowUpView::from).toList();
}
}
