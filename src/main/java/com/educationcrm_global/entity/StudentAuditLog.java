package com.educationcrm_global.entity;

import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name="student_audit_logs",
   indexes = {
		   @Index(name="idx_audit_student_user_created",columnList = "student_id,created_at")
   }
		)
public class StudentAuditLog extends BaseEntity{

	@ManyToOne(fetch = FetchType.LAZY,optional = true)
	@JoinColumn(name = "student_id",nullable = true,updatable = false)
	private Student student;
	@Column(name="action",nullable = false,length = 100,updatable = false)
	private String action;
	@Column(name = "entity_type",updatable = false,length = 50,nullable = false)
	private String entityType;
	@Column(name = "entity_id",updatable = false,nullable = false)
	private UUID entityId;
	
	public Student getStudent() {
		return student;
	}

	public void setStudent(Student student) {
		this.student = student;
	}

	public String getAction() {
		return action;
	}

	public void setAction(String action) {
		this.action = action;
	}

	public String getEntityType() {
		return entityType;
	}

	public void setEntityType(String entityType) {
		this.entityType = entityType;
	}

	public UUID getEntityId() {
		return entityId;
	}

	public void setEntityId(UUID entityId) {
		this.entityId = entityId;
	}

	public StudentAuditLog(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Student student,
			String action, String entityType, UUID entityId) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		this.student = student;
		this.action = action;
		this.entityType = entityType;
		this.entityId = entityId;
	}

	public StudentAuditLog() {
		super();
		// TODO Auto-generated constructor stub
	}

	public StudentAuditLog(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		// TODO Auto-generated constructor stub
	}
}
