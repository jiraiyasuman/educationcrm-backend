package com.educationcrm_global.cache;

import com.educationcrm_global.dto.CrmDtos.CourseSales;
import com.educationcrm_global.dto.CrmDtos.DailyRevenue;
import com.educationcrm_global.dto.CrmDtos.DailySales;
import com.educationcrm_global.repository.EmpSalesInfoRepository;
import com.educationcrm_global.repository.OrdersChartRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;
import java.util.List;

/** Internal, read-only loaders. Authorization is enforced in the public service methods. */
@Component
public class SalesCacheQueries {
    private final OrdersChartRepository charts;
    private final EmpSalesInfoRepository employeeSales;
    private final RedisSWRCache cache;
    public SalesCacheQueries(OrdersChartRepository charts, EmpSalesInfoRepository employeeSales,
                             RedisSWRCache cache) {
        this.charts = charts;
        this.employeeSales = employeeSales;
        this.cache = cache;
    }

    public BigDecimal employeeTotal() {
        return cache.get(CacheRegion.SALES_REPORTS, "employee-total",
                new TypeReference<BigDecimal>() {},
                () -> new BigDecimal(employeeSales.findTotalSalesByAllEmployees()));
    }
    public List<DailyRevenue> dailyRevenue() {
        return cache.get(CacheRegion.SALES_REPORTS, "daily-revenue",
                new TypeReference<List<DailyRevenue>>() {},
                () -> charts.findCoursesAmountTotalSales().stream()
                    .map(r -> new DailyRevenue(String.valueOf(r[0]), new BigDecimal(String.valueOf(r[1]))))
                    .toList());
    }
    public List<DailySales> dailySales() {
        return cache.get(CacheRegion.SALES_REPORTS, "daily-sales",
                new TypeReference<List<DailySales>>() {},
                () -> charts.findCoursesSoldPerDay().stream()
                    .map(r -> new DailySales(String.valueOf(r[0]), ((Number) r[1]).longValue()))
                    .toList());
    }
    public List<CourseSales> courseSales() {
        return cache.get(CacheRegion.SALES_REPORTS, "course-sales",
                new TypeReference<List<CourseSales>>() {},
                () -> charts.findCoursesTotalSales().stream()
                    .map(r -> new CourseSales(String.valueOf(r[0]), ((Number) r[1]).longValue()))
                    .toList());
    }
    public void warmDefaults() {
        employeeTotal();
        dailyRevenue();
        dailySales();
        courseSales();
    }
}
