package com.educationcrm_global.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "banned_users")
public class BannedUsers extends BaseEntity{

	@Column(name = "name",nullable = false,updatable = false)
	private String name;
	@Column(name = "email",nullable = false,updatable = false)
	private String email;
	@Column(name = "password",nullable = false,updatable = false)
	private String password;
	@Column(name = "city",nullable = false,updatable = false)
	private String city;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	@com.fasterxml.jackson.annotation.JsonIgnore
	public String getPassword() {
		return password;
	}
	public void setPassword(String password) {
		this.password = password;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public BannedUsers(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, String name,
			String email, String password, String city) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		this.name = name;
		this.email = email;
		this.password = password;
		this.city = city;
	}
	public BannedUsers() {
		super();
		// TODO Auto-generated constructor stub
	}
	public BannedUsers(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		// TODO Auto-generated constructor stub
	}
	@Override
	public String toString() {
		return "BannedUsers [name=" + name + ", email=" + email + ", city=" + city + "]";
	}
	
}
