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
import com.educationcrm_global.cache.CacheAutoSync;
import com.educationcrm_global.cache.CacheRegion;
import com.educationcrm_global.repository.*;
import com.educationcrm_global.exception.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Example;
import org.springframework.security.access.AccessDeniedException;
import static com.educationcrm_global.enums.UserRole.*;
import static com.educationcrm_global.service.impl.ServiceChecks.*;

@Service
@Transactional(readOnly = true)
public class OrderServiceImpl implements OrderService {
    private final OrdersRepository orders;
    private final CourseRepository courses;
    private final StudentRepository students;
    private final EmployeeRepository employees;
    private final EmployeeOrdersRepository links;
    private final CrmAccess access;
    private final CacheAutoSync autoSync;

    public OrderServiceImpl(OrdersRepository orders, CourseRepository courses, StudentRepository students, EmployeeRepository employees, EmployeeOrdersRepository links, CrmAccess access, CacheAutoSync autoSync) {
        this.orders = orders;
        this.courses = courses;
        this.students = students;
        this.employees = employees;
        this.links = links;
        this.access = access;
        this.autoSync = autoSync;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Orders storeUserOrders(VerifiedOrder verified) {
        // Internal payment-adapter entry point ONLY. The adapter must verify the payment,
        // order identity, expected price, currency, and student/course before calling.
        required(verified, "verified order");
        String orderId = text(verified.orderId(), "order ID", 255);
        String paymentId = text(verified.paymentId(), "payment ID", 255);
        String studentEmail = email(verified.studentEmail());
        String courseName = text(verified.courseName(), "course name", 255);
        BigDecimal paid = money(verified.paidAmount());
        LocalDateTime purchased = required(verified.purchasedAt(), "purchase date");
        String employeeEmail = verified.employeeEmail() == null ? null : email(verified.employeeEmail());
        var existing = orders.findByOrderId(orderId);
        if (existing.isPresent()) {
            Orders o = existing.get();
            List<EmployeeOrders> assignments = links.findByOrderId(orderId);
            boolean sameEmployee = employeeEmail == null ? assignments.isEmpty()
                : assignments.size() == 1 && employeeEmail.equals(assignments.get(0).getEmployeeEmail());
            if (paymentId.equals(o.getPaymentId()) && studentEmail.equals(o.getUserEmail())
                    && courseName.equals(o.getCourseName()) && paid.compareTo(decimal(o.getCourseAmount())) == 0
                    && sameEmployee) return o;
            throw new ExistDataException("Order already exists with different details");
        }
        if (orders.existsByPaymentId(paymentId)) throw new ExistDataException("Payment already recorded");
        if (!students.existsByEmail(studentEmail)) throw new ResourceNotFoundException("Student not found");
        if (!courses.existsByName(courseName)) throw new ResourceNotFoundException("Course not found");
        if (employeeEmail != null && !employees.existsByEmail(employeeEmail))
            throw new ResourceNotFoundException("Employee not found");
        Orders o = new Orders();

        o.setCourseName(courseName);
        o.setCourseAmount(paid.toPlainString());
        o.setUserEmail(studentEmail);
        o.setDateOfPurchase(purchased);
        o.setPaymentId(paymentId);
        o.setOrderId(orderId);

        created(o, "verified-payment");
        Orders saved = orders.saveAndFlush(o);
        if (employeeEmail != null) {
            EmployeeOrders link = new EmployeeOrders(); link.setOrderId(orderId); link.setEmployeeEmail(employeeEmail);
            created(link, "verified-payment"); links.saveAndFlush(link);
        }
        autoSync.afterCommit(CacheRegion.SALES_REPORTS);
        return saved;
    }

    @Override
    public Page<Orders> getOrdersByEmail(String studentEmail, Pageable pageable) {
        return orders.findByUserEmail(access.studentScope(studentEmail), page(pageable));
    }

    @Override
    public List<PurchasedCourse> findPurchasedCoursesByEmail(String studentEmail) {
        return orders.findPurchasedCoursesByEmail(access.studentScope(studentEmail)).stream()
            .map(r -> new PurchasedCourse(string(r[0]), string(r[1]), string(r[2]), string(r[3]), string(r[4]))).toList();
    }

    @Override
    public List<CustomerCourse> findCustomerCoursesByEmail(String studentEmail) {
        return orders.findCustomerCoursesByEmail(access.studentScope(studentEmail)).stream()
            .map(r -> new CustomerCourse(string(r[0]), string(r[1]), decimal(r[2]), string(r[3]), string(r[4]), string(r[5]))).toList();
    }
}
