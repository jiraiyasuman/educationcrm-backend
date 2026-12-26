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
import java.math.BigDecimal;

@RestController
@RequestMapping("/api/v1/admin/sales")
public class EmpSalesInfoController {
private final EmpSalesInfoService sales;
public EmpSalesInfoController(EmpSalesInfoService sales) { this.sales = sales; }

@GetMapping("/total")
@PreAuthorize("hasRole('ADMIN')")
public Map<String,BigDecimal> total() { return Map.of("totalSales", sales.findTotalSalesByAllEmployees()); }

@GetMapping("/by-employee")
@PreAuthorize("hasRole('ADMIN')")
public List<EmployeeSales> breakdown() { return sales.findTotalSalesByEachEmployee(); }
}
