package com.educationcrm_global.entity;

import java.time.Instant;

import com.educationcrm_global.enums.UserRole;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Transient;

@MappedSuperclass
public abstract class Account extends UuidEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 254)
    private String email;

    @Column(nullable = false, length = 255)
    private String password;

    @Column(name = "phone_number", length = 10)
    private String phoneno;

    @Column(length = 100)
    private String city;

    @Column(nullable = false)
    private boolean banStatus = false;

    @Column(nullable = false)
    private long tokenVersion = 0L;

    @Column(unique = true, length = 64)
    private String resetTokenHash;

    @Column
    private Instant resetExpiresAt;

    public Account() {
    }

    @Transient
    public abstract UserRole getRole();

    // Name

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    // Email

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    // Password

    @JsonIgnore
    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    // Phone number

    public String getPhoneno() {
        return phoneno;
    }

    public void setPhoneno(String phoneno) {
        this.phoneno = phoneno;
    }

    // City

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    // Ban status

    public boolean isBanStatus() {
        return banStatus;
    }

    public void setBanStatus(boolean banStatus) {
        this.banStatus = banStatus;
    }

    // JWT token version

    @JsonIgnore
    public long getTokenVersion() {
        return tokenVersion;
    }

    // Invalidate previously generated JWTs

    public void invalidateAllTokens() {
        this.tokenVersion++;
    }

    // Password reset token

    @JsonIgnore
    public String getResetTokenHash() {
        return resetTokenHash;
    }

    @JsonIgnore
    public Instant getResetExpiresAt() {
        return resetExpiresAt;
    }

    // Store hashed password reset token

    public void setResetToken(
            String hash,
            Instant expiry) {

        this.resetTokenHash = hash;

        this.resetExpiresAt = expiry;
    }

    // Clear password reset token after successful reset

    public void clearResetToken() {

        this.resetTokenHash = null;

        this.resetExpiresAt = null;
    }
}