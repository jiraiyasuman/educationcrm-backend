package com.educationcrm_global.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.educationcrm_global.entity.Orders;

@Repository
public interface OrdersChartRepository
        extends JpaRepository<Orders, UUID> {

    // Total sales amount per day

    @Query(value = """
        SELECT
            CONCAT('', CAST(date_of_purchase AS DATE))
                AS purchased_date,
            SUM(
                CAST(course_amount AS DECIMAL(19, 2))
            ) AS total_sales_amount
        FROM orders
        WHERE date_of_purchase IS NOT NULL
        GROUP BY CAST(date_of_purchase AS DATE)
        ORDER BY CAST(date_of_purchase AS DATE)
        """, nativeQuery = true)
    List<Object[]> findCoursesAmountTotalSales();


    // Total number of sales for each course

    @Query(value = """
        SELECT
            course_name,
            COUNT(*) AS total_sold
        FROM orders
        GROUP BY course_name
        ORDER BY total_sold DESC, course_name
        """, nativeQuery = true)
    List<Object[]> findCoursesTotalSales();


    // Number of courses sold per day

    @Query(value = """
        SELECT
            CONCAT('', CAST(date_of_purchase AS DATE))
                AS purchased_date,
            COUNT(*) AS number_of_courses_sold
        FROM orders
        WHERE date_of_purchase IS NOT NULL
        GROUP BY CAST(date_of_purchase AS DATE)
        ORDER BY CAST(date_of_purchase AS DATE)
        """, nativeQuery = true)
    List<Object[]> findCoursesSoldPerDay();
}