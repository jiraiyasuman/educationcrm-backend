package com.educationcrm_global.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "employee_orders")
public class EmployeeOrders extends BaseEntity{

	@Column(name = "order_id",nullable = false,updatable = false)
	private String orderId;
	@Column(name = "employee_email",nullable = false,updatable = false)
	private String employeeEmail;
	public String getOrderId() {
		return orderId;
	}
	public void setOrderId(String orderId) {
		this.orderId = orderId;
	}
	public String getEmployeeEmail() {
		return employeeEmail;
	}
	public void setEmployeeEmail(String employeeEmail) {
		this.employeeEmail = employeeEmail;
	}
	public EmployeeOrders(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, String orderId,
			String employeeEmail) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		this.orderId = orderId;
		this.employeeEmail = employeeEmail;
	}
	public EmployeeOrders() {
		super();
		// TODO Auto-generated constructor stub
	}
	public EmployeeOrders(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		// TODO Auto-generated constructor stub
	}
	@Override
	public String toString() {
		return "EmployeeOrders [orderId=" + orderId + ", employeeEmail=" + employeeEmail + "]";
	}
	
	
}
