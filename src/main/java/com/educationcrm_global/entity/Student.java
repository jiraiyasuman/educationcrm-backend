package com.educationcrm_global.entity;

import com.educationcrm_global.enums.UserRole;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "student")
public class Student extends Account {
    public Student() {}
    @Override public UserRole getRole() { return UserRole.STUDENT; }
    public String getPhoneNumber() { return getPhoneno(); }
    public void setPhoneNumber(String phoneNumber) { setPhoneno(phoneNumber); }
}
