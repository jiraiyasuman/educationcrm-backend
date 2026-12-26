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
public class EmpSalesInfoServiceImpl implements EmpSalesInfoService {
    private final EmpSalesInfoRepository sales;
    private final CrmAccess access;
    private final SalesCacheQueries cached;

    public EmpSalesInfoServiceImpl(EmpSalesInfoRepository sales, CrmAccess access, SalesCacheQueries cached) {
        this.sales = sales;
        this.access = access;
        this.cached = cached;
    }

    @Override
    public BigDecimal findTotalSalesByAllEmployees() {
        access.current(ADMIN); return cached.employeeTotal();
    }

    @Override
    public List<EmployeeSales> findTotalSalesByEachEmployee() {
        access.current(ADMIN);
        return sales.findTotalSalesByEachEmployee().stream()
            .map(r -> new EmployeeSales(string(r[0]), string(r[1]), string(r[2]), decimal(r[3]))).toList();
    }
}
