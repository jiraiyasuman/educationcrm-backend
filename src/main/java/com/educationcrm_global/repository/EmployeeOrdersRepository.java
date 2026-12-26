package com.educationcrm_global.repository;

import com.educationcrm_global.entity.EmployeeOrders;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface EmployeeOrdersRepository extends JpaRepository<EmployeeOrders, UUID> {
    List<EmployeeOrders> findByEmployeeEmail(String employeeEmail);
    List<EmployeeOrders> findByOrderId(String orderId);
    boolean existsByEmployeeEmailAndOrderId(String employeeEmail, String orderId);
}
