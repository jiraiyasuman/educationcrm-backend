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
@Table(name="admin_audit_logs",
indexes = {
		   @Index(name="idx_audit_admin_user_created",columnList = "admin_id,created_at")
}
		)
public class AdminAuditLog extends BaseEntity{

	@ManyToOne(fetch = FetchType.LAZY,optional = true)
	@JoinColumn(name = "admin_id",nullable = true,updatable = false)
	private Admin admin;
	@Column(name="action",nullable = false,length = 100,updatable = false)
	private String action;
	@Column(name = "entity_type",updatable = false,length = 50,nullable = false)
	private String entityType;
	@Column(name = "entity_id",updatable = false,nullable = false)
	private UUID entityId;
	public Admin getAdmin() {
		return admin;
	}
	public void setAdmin(Admin admin) {
		this.admin = admin;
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
	public AdminAuditLog(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, Admin admin,
			String action, String entityType, UUID entityId) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		this.admin = admin;
		this.action = action;
		this.entityType = entityType;
		this.entityId = entityId;
	}
	public AdminAuditLog() {
		super();
		// TODO Auto-generated constructor stub
	}
	public AdminAuditLog(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		// TODO Auto-generated constructor stub
	}
	@Override
	public String toString() {
		return "AdminAuditLog [admin=" + admin + ", action=" + action + ", entityType=" + entityType + ", entityId="
				+ entityId + "]";
	}
	
}
