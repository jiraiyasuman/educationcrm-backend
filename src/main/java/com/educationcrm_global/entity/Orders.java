package com.educationcrm_global.entity;

import java.time.Instant;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "orders")
public class Orders extends BaseEntity{
	
	@Column(name = "course_name",updatable = false,nullable = false)
	private String courseName;
	@Column(name = "course_amount",updatable = false,nullable = false)
	private String courseAmount;
	@Column(name = "user_email",nullable = false,updatable = false)
	private String userEmail;
	@Column(name = "date_of_purchase")
	private LocalDateTime dateOfPurchase;
	@Column(name = "payment_id",nullable = false,updatable = false)
	private String paymentId;
	@Column(name = "order_id",nullable = false,updatable = false)
	private String orderId;
	public String getCourseName() {
		return courseName;
	}

	public void setCourseName(String courseName) {
		this.courseName = courseName;
	}

	public String getCourseAmount() {
		return courseAmount;
	}

	public void setCourseAmount(String courseAmount) {
		this.courseAmount = courseAmount;
	}

	public String getUserEmail() {
		return userEmail;
	}

	public void setUserEmail(String userEmail) {
		this.userEmail = userEmail;
	}

	public LocalDateTime getDateOfPurchase() {
		return dateOfPurchase;
	}

	public void setDateOfPurchase(LocalDateTime dateOfPurchase) {
		this.dateOfPurchase = dateOfPurchase;
	}

	public String getPaymentId() {
		return paymentId;
	}

	public void setPaymentId(String paymentId) {
		this.paymentId = paymentId;
	}

	public String getOrderId() {
		return orderId;
	}

	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}

	@Override
	public String toString() {
		return "Orders [courseName=" + courseName + ", courseAmount=" + courseAmount + ", userEmail=" + userEmail
				+ ", dateOfPurchase=" + dateOfPurchase + ", paymentId=" + paymentId + ", orderId=" + orderId + "]";
	}

	public Orders(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, String courseName,
			String courseAmount, String userEmail, LocalDateTime dateOfPurchase, String paymentId, String orderId) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		this.courseName = courseName;
		this.courseAmount = courseAmount;
		this.userEmail = userEmail;
		this.dateOfPurchase = dateOfPurchase;
		this.paymentId = paymentId;
		this.orderId = orderId;
	}

	public Orders() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Orders(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		// TODO Auto-generated constructor stub
	}

	
}
