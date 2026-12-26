package com.educationcrm_global.entity;

import java.time.Instant;
import java.time.LocalDateTime;

import com.educationcrm_global.enums.FeedbackReadStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
@Entity
@Table(name = "feedback")
public class Feedback extends BaseEntity{

	@Column(name="username",nullable = false,updatable = false)
	private String username;
	@Column(name = "user_email",nullable = false,updatable = false)
	private String userEmail;
	@Column(name = "user_feedback",nullable = false,updatable = false)
	private String userFeedback;
	@Column(name = "date_of_time",nullable = false,updatable = false)
	private LocalDateTime dateOfTime;
	@jakarta.persistence.Convert(converter = com.educationcrm_global.converter.FeedbackReadStatusConverter.class)
	@Column(name = "read_status",nullable = false)
	private FeedbackReadStatus readStatus;

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getUserEmail() {
		return userEmail;
	}

	public void setUserEmail(String userEmail) {
		this.userEmail = userEmail;
	}

	public String getUserFeedback() {
		return userFeedback;
	}

	public void setUserFeedback(String userFeedback) {
		this.userFeedback = userFeedback;
	}

	public LocalDateTime getDateOfTime() {
		return dateOfTime;
	}

	public void setDateOfTime(LocalDateTime dateOfTime) {
		this.dateOfTime = dateOfTime;
	}

	public FeedbackReadStatus getReadStatus() {
		return readStatus;
	}

	public void setReadStatus(FeedbackReadStatus readStatus) {
		this.readStatus = readStatus;
	}

	public Feedback() {
		super();
		// TODO Auto-generated constructor stub
	}

	public Feedback(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		// TODO Auto-generated constructor stub
	}

	public Feedback(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, String username,
			String userEmail, String userFeedback, LocalDateTime dateOfTime, FeedbackReadStatus readStatus) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		this.username = username;
		this.userEmail = userEmail;
		this.userFeedback = userFeedback;
		this.dateOfTime = dateOfTime;
		this.readStatus = readStatus;
	}
	@Override
	public String toString() {
		return "Feedback [username=" + username + ", userEmail=" + userEmail + ", userFeedback=" + userFeedback
				+ ", dateOfTime=" + dateOfTime + ", readStatus=" + readStatus + "]";
	}
}
