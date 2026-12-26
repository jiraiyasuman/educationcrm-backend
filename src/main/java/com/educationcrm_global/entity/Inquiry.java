package com.educationcrm_global.entity;

import java.time.Instant;
import java.time.LocalDateTime;

import com.educationcrm_global.converter.CallTypeConverter;
import com.educationcrm_global.converter.InquiryStatusConverter;
import com.educationcrm_global.converter.InquiryTypeConverter;
import com.educationcrm_global.enums.CallType;
import com.educationcrm_global.enums.InquiryStatus;
import com.educationcrm_global.enums.InquiryType;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "inquiry")
public class Inquiry extends BaseEntity{

	@Column(name = "phone_number",nullable = false,updatable = false)
	private String phoneNumber;
	@Column(name = "name",updatable = false,nullable = false)
	private String name;
	@Column(name = "interested_course",nullable = false,updatable = false)
	private String interestedCourse;
	@Column(name = "discussion",nullable = false,updatable = false)
	private String discussion;
	@Column(name = "inquiry_type",nullable = false,updatable = false)
	
	@Convert(converter = InquiryTypeConverter.class)
	private InquiryType inquiryType;
	
	@Convert(converter = CallTypeConverter.class)
	@Column(name = "call_type",nullable = false,updatable = false)
	private CallType callType;
	
	@Convert(converter = InquiryStatusConverter.class)
	@Column(name = "inquiry_status",nullable = false)
	private InquiryStatus inquiryStatus;
	@Column(name="employee_email",updatable = false,nullable = false)
	private String employeeEmail;
	
	private LocalDateTime dateOfInquiry;

	public String getPhoneNumber() {
		return phoneNumber;
	}

	public void setPhoneNumber(String phoneNumber) {
		this.phoneNumber = phoneNumber;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getInterestedCourse() {
		return interestedCourse;
	}

	public void setInterestedCourse(String interestedCourse) {
		this.interestedCourse = interestedCourse;
	}

	public String getDiscussion() {
		return discussion;
	}

	public void setDiscussion(String discussion) {
		this.discussion = discussion;
	}

	public InquiryType getInquiryType() {
		return inquiryType;
	}

	public void setInquiryType(InquiryType inquiryType) {
		this.inquiryType = inquiryType;
	}

	public CallType getCallType() {
		return callType;
	}

	public void setCallType(CallType callType) {
		this.callType = callType;
	}

	public InquiryStatus getInquiryStatus() {
		return inquiryStatus;
	}

	public void setInquiryStatus(InquiryStatus inquiryStatus) {
		this.inquiryStatus = inquiryStatus;
	}

	public String getEmployeeEmail() {
		return employeeEmail;
	}

	public void setEmployeeEmail(String employeeEmail) {
		this.employeeEmail = employeeEmail;
	}

	public LocalDateTime getDateOfInquiry() {
		return dateOfInquiry;
	}

	public void setDateOfInquiry(LocalDateTime dateOfInquiry) {
		this.dateOfInquiry = dateOfInquiry;
	}

	@Override
	public String toString() {
		return "Inquiry [phoneNumber=" + phoneNumber + ", name=" + name + ", interestedCourse=" + interestedCourse
				+ ", discussion=" + discussion + ", inquiryType=" + inquiryType + ", callType=" + callType
				+ ", inquiryStatus=" + inquiryStatus + ", employeeEmail=" + employeeEmail + ", dateOfInquiry="
				+ dateOfInquiry + "]";
	}

	public Inquiry(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, String phoneNumber,
			String name, String interestedCourse, String discussion, InquiryType inquiryType, CallType callType,
			InquiryStatus inquiryStatus, String employeeEmail, LocalDateTime dateOfInquiry) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		this.phoneNumber = phoneNumber;
		this.name = name;
		this.interestedCourse = interestedCourse;
		this.discussion = discussion;
		this.inquiryType = inquiryType;
		this.callType = callType;
		this.inquiryStatus = inquiryStatus;
		this.employeeEmail = employeeEmail;
		this.dateOfInquiry = dateOfInquiry;
	}

	public Inquiry() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Inquiry(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		// TODO Auto-generated constructor stub
	}
	
	
}
