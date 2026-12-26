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
@RequestMapping("/api/v1/admin/charts")
public class OrdersChartController {
private final OrdersChartService charts;
public OrdersChartController(OrdersChartService charts) { this.charts = charts; }
@GetMapping("/daily-revenue")
@PreAuthorize("hasRole('ADMIN')")
public List<DailyRevenue> revenue() { return charts.findCoursesAmountTotalSales(); }
@GetMapping("/daily-sales")
@PreAuthorize("hasRole('ADMIN')")
public List<DailySales> dailySales() { return charts.findCoursesSoldPerDay(); }
@GetMapping("/course-sales")
@PreAuthorize("hasRole('ADMIN')")
public List<CourseSales> courseSales() { return charts.findCoursesTotalSales(); }
}
