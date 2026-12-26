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
public class OrderController {
private final OrderService orders;
private final CrmFormValidator validator;
public OrderController(OrderService orders, CrmFormValidator validator) {
    this.orders = orders; this.validator = validator;
}
// No POST /orders endpoint: a trusted payment adapter must verify payment first.
@GetMapping("/api/v1/student/orders")
@PreAuthorize("hasRole('STUDENT')")
public PageResponse<OrderView> mine(@RequestParam(name="page", defaultValue="0") int page,
        @RequestParam(name="size", defaultValue="20") int size) {
    return list(null,page,size);
}
@GetMapping("/api/v1/admin/orders")
@PreAuthorize("hasRole('ADMIN')")
public PageResponse<OrderView> forStudent(@RequestParam("email") String email,
        @RequestParam(name="page", defaultValue="0") int page,
        @RequestParam(name="size", defaultValue="20") int size) {
    validator.email(email); return list(email,page,size);
}
@GetMapping("/api/v1/student/purchased-courses")
@PreAuthorize("hasRole('STUDENT')")
public List<PurchasedCourse> purchased() { return orders.findPurchasedCoursesByEmail(null); }

@GetMapping("/api/v1/admin/purchased-courses")
@PreAuthorize("hasRole('ADMIN')")
public List<PurchasedCourse> purchasedForStudent(@RequestParam("email") String email) {
    validator.email(email); return orders.findPurchasedCoursesByEmail(email);
}
private PageResponse<OrderView> list(String email,int page,int size) {
    return PageResponse.from(orders.getOrdersByEmail(email,
            validator.page(page,size,"dateOfPurchase","DESC",Set.of("dateOfPurchase")))
            .map(OrderView::from));
}
}
