package com.educationcrm_global.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.educationcrm_global.entity.EmployeeOrders;

@Repository
public interface EmpSalesInfoRepository
        extends JpaRepository<EmployeeOrders, UUID> {

    @Query(value = """
        SELECT CONCAT(
            '',
            COALESCE(
                SUM(CAST(o.course_amount AS DECIMAL(19, 2))),
                0
            )
        )
        FROM orders o
        WHERE EXISTS (
            SELECT 1
            FROM employee_orders eo
            JOIN employee e
                ON e.email = eo.employee_email
            WHERE eo.order_id = o.order_id
        )
        """, nativeQuery = true)
    String findTotalSalesByAllEmployees();


    @Query(value = """
        SELECT
            e.name AS employee_name,
            e.email AS employee_email,
            e.phone_number AS employee_phoneno,
            SUM(
                CAST(o.course_amount AS DECIMAL(19, 2))
            ) AS total_sale
        FROM employee e
        JOIN (
            SELECT DISTINCT employee_email, order_id
            FROM employee_orders
        ) eo
            ON e.email = eo.employee_email
        JOIN orders o
            ON eo.order_id = o.order_id
        GROUP BY
            e.name,
            e.email,
            e.phone_number
        ORDER BY total_sale DESC, e.email
        """, nativeQuery = true)
    List<Object[]> findTotalSalesByEachEmployee();
}