package com.educationcrm_global.entity;

import com.educationcrm_global.enums.UserRole;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "admin")
public class Admin extends Account {
    public Admin() {}
    @Override public UserRole getRole() { return UserRole.ADMIN; }
    public String getPhoneNumber() { return getPhoneno(); }
    public void setPhoneNumber(String phoneNumber) { setPhoneno(phoneNumber); }
}
