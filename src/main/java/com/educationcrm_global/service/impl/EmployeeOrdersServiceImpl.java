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
public class EmployeeOrdersServiceImpl implements EmployeeOrdersService {
    private final EmployeeOrdersRepository links;
    private final CrmAccess access;

    public EmployeeOrdersServiceImpl(EmployeeOrdersRepository links, CrmAccess access) {
        this.links = links;
        this.access = access;
    }

    @Override
    public List<EmployeeOrders> getEmployeeOrders(String employeeEmail) {
        var p = access.require(ADMIN, EMPLOYEE);
        String actor = access.actor(p.role());
        String target = employeeEmail == null && p.role() == EMPLOYEE ? actor : email(employeeEmail);
        if (p.role() == EMPLOYEE && !actor.equals(target)) throw new AccessDeniedException("Access denied");
        return links.findByEmployeeEmail(target);
    }

    @Override
    public List<EmployeeOrders> getOrderAssignments(String orderId) {
        access.current(ADMIN); return links.findByOrderId(text(orderId, "order ID", 255));
    }
}
