package com.educationcrm_global.entity;

import com.educationcrm_global.enums.UserRole;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "employee")
public class Employee extends Account {
    public Employee() {}
    @Override public UserRole getRole() { return UserRole.EMPLOYEE; }
    public String getPhoneNumber() { return getPhoneno(); }
    public void setPhoneNumber(String phoneNumber) { setPhoneno(phoneNumber); }
}
