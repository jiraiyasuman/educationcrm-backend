package com.educationcrm_global.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "follow_ups")
public class FollowUps extends BaseEntity{

	@Column(name = "phone_number",nullable = false,updatable = false)
	private String phoneNumber;
	@Column(name = "follow_up_date",nullable = false)
	private String followUpDate;
	@Column(name = "employee_email",nullable = false,updatable = false)
	private String employeeEmail;
	public String getPhoneNumber() {
		return phoneNumber;
	}
	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}
	public String getFollowUpDate() {
		return followUpDate;
	}
	public void setFollowUpDate(String followUpDate) {
		this.followUpDate = followUpDate;
	}
	public String getEmployeeEmail() {
		return employeeEmail;
	}
	public void setEmployeeEmail(String employeeEmail) {
		this.employeeEmail = employeeEmail;
	}
	public FollowUps(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, String phoneNumber,
			String followUpDate, String employeeEmail) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		this.phoneNumber = phoneNumber;
		this.followUpDate = followUpDate;
		this.employeeEmail = employeeEmail;
	}
	public FollowUps() {
		super();
		// TODO Auto-generated constructor stub
	}
	public FollowUps(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		// TODO Auto-generated constructor stub
	}
	@Override
	public String toString() {
		return "FollowUps [phoneNumber=" + phoneNumber + ", followUpDate=" + followUpDate + ", employeeEmail="
				+ employeeEmail + "]";
	}
}
