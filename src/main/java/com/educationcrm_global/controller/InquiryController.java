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
@RequestMapping("/api/v1/inquiries")
public class InquiryController {
private final InquiryService inquiries;
private final CrmFormValidator validator;
public InquiryController(InquiryService inquiries, CrmFormValidator validator) {
    this.inquiries = inquiries; this.validator = validator;
}
@PostMapping
@PreAuthorize("hasRole('EMPLOYEE')")
public ResponseEntity<InquiryView> create(@RequestBody InquiryInput input) {
    validator.inquiry(input);
    return ResponseEntity.status(HttpStatus.CREATED).body(InquiryView.from(inquiries.addNewInquiry(input)));
}
@GetMapping("/search")
@PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
public List<InquiryView> search(@RequestParam("phoneNumber") String phone) {
    validator.phone(phone);
    return inquiries.findInquiriesUsingPhno(phone).stream().map(InquiryView::from).toList();
}
@GetMapping
@PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
public PageResponse<InquiryView> list(@RequestParam("status") InquiryStatus status,
        @RequestParam(name="page", defaultValue="0") int page,
        @RequestParam(name="size", defaultValue="20") int size,
        @RequestParam(name="sort", defaultValue="dateOfInquiry") String sort,
        @RequestParam(name="direction", defaultValue="DESC") String direction) {
    validator.value(status,"status");
    return PageResponse.from(inquiries.getInquiriesByStatus(status,
            validator.page(page,size,sort,direction,Set.of("dateOfInquiry","name","id","inquiryStatus")))
            .map(InquiryView::from));
}
@PatchMapping("/{id}/status")
@PreAuthorize("hasAnyRole('ADMIN','EMPLOYEE')")
public InquiryView update(@PathVariable("id") UUID id, @RequestBody InquiryStatusRequest input) {
    validator.inquiryStatus(input);
    return InquiryView.from(inquiries.updateInquiryStatus(id,input.status()));
}
}
