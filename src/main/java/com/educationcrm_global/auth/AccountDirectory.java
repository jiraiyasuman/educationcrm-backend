package com.educationcrm_global.auth;

import org.springframework.stereotype.Component;

import com.educationcrm_global.entity.Account;
import com.educationcrm_global.entity.Admin;
import com.educationcrm_global.entity.Employee;
import com.educationcrm_global.entity.Student;
import com.educationcrm_global.enums.UserRole;
import com.educationcrm_global.repository.AccountRepository;
import com.educationcrm_global.repository.AdminRepository;
import com.educationcrm_global.repository.EmployeeRepository;
import com.educationcrm_global.repository.StudentRepository;

import java.util.Optional;
import java.util.UUID;

@Component
public class AccountDirectory {
    private final AdminRepository admins;
    private final EmployeeRepository employees;
    private final StudentRepository students;

    public AccountDirectory(AdminRepository admins, EmployeeRepository employees, StudentRepository students) {
        this.admins = admins; this.employees = employees; this.students = students;
    }

    public AccountRepository<? extends Account> repository(UserRole role) {
        return switch (role) {
            case ADMIN -> admins;
            case EMPLOYEE -> employees;
            case STUDENT -> students;
        };
    }

    public Account create(UserRole role) {
        return switch (role) {
            case ADMIN -> new Admin();
            case EMPLOYEE -> new Employee();
            case STUDENT -> new Student();
        };
    }

    public Account save(Account account) {
        return switch (account.getRole()) {
            case ADMIN -> admins.save((Admin) account);
            case EMPLOYEE -> employees.save((Employee) account);
            case STUDENT -> students.save((Student) account);
        };
    }

    public Optional<? extends Account> find(UserRole role, UUID id) {
        return repository(role).findById(id);
    }
}
