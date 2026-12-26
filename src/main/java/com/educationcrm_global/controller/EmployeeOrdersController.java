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
public class EmployeeOrdersController {
private final EmployeeOrdersService orders;
private final CrmFormValidator validator;
public EmployeeOrdersController(EmployeeOrdersService orders, CrmFormValidator validator) {
    this.orders = orders; this.validator = validator;
}
@GetMapping("/api/v1/employee/orders")
@PreAuthorize("hasRole('EMPLOYEE')")
public List<EmployeeOrderView> mine() {
    return orders.getEmployeeOrders(null).stream().map(EmployeeOrderView::from).toList();
}
@GetMapping("/api/v1/admin/employee-orders")
@PreAuthorize("hasRole('ADMIN')")
public List<EmployeeOrderView> employee(@RequestParam("employeeEmail") String email) {
    validator.email(email);
    return orders.getEmployeeOrders(email).stream().map(EmployeeOrderView::from).toList();
}
@GetMapping("/api/v1/admin/employee-orders/assignments")
@PreAuthorize("hasRole('ADMIN')")
public List<EmployeeOrderView> assignments(@RequestParam("orderId") String id) {
    validator.text(id, "orderId");
    return orders.getOrderAssignments(id).stream().map(EmployeeOrderView::from).toList();
}
}
