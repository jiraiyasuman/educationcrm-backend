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
import com.educationcrm_global.cache.SalesCacheQueries;
import com.educationcrm_global.repository.*;
import com.educationcrm_global.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Example;
import org.springframework.security.access.AccessDeniedException;
import static com.educationcrm_global.enums.UserRole.*;
import static com.educationcrm_global.service.impl.ServiceChecks.*;

@Service
public class OrdersChartServiceImpl implements OrdersChartService {
    private final SalesCacheQueries cached;
    private final CrmAccess access;

    public OrdersChartServiceImpl(SalesCacheQueries cached, CrmAccess access) {
        this.cached = cached;
        this.access = access;
    }

    @Override
    public List<DailyRevenue> findCoursesAmountTotalSales() {
        access.current(ADMIN); return cached.dailyRevenue();
    }

    @Override
    public List<DailySales> findCoursesSoldPerDay() {
        access.current(ADMIN); return cached.dailySales();
    }

    @Override
    public List<CourseSales> findCoursesTotalSales() {
        access.current(ADMIN); return cached.courseSales();
    }
}
