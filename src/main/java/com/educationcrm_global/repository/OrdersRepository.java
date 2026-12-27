package com.educationcrm_global.repository;

import com.educationcrm_global.entity.Orders;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
@Repository
public interface OrdersRepository extends JpaRepository<Orders, UUID> {
    Page<Orders> findByUserEmail(String userEmail, Pageable pageable);
    Optional<Orders> findByOrderId(String orderId);
    boolean existsByPaymentId(String paymentId);
    boolean existsByUserEmailAndCourseName(String userEmail, String courseName);

    @Query(value = """
        SELECT o.date_of_purchase, c.description, c.image_url, c.name, c.updated_on
        FROM orders o
        JOIN course c ON o.course_name = c.name
        WHERE o.user_email = :email
        ORDER BY o.date_of_purchase DESC
        """, nativeQuery = true)
    List<Object[]> findPurchasedCoursesByEmail(@Param("email") String email);

    @Query(value = """
        SELECT c.image_url, o.course_name, o.course_amount, o.date_of_purchase,
               o.order_id, o.payment_id
        FROM orders o
        JOIN course c ON o.course_name = c.name
        WHERE o.user_email = :email
        ORDER BY o.date_of_purchase DESC
        """, nativeQuery = true)
    List<Object[]> findCustomerCoursesByEmail(@Param("email") String email);
}
