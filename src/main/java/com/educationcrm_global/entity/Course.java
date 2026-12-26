package com.educationcrm_global.entity;

import java.time.Instant;



import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "course")
public class Course extends BaseEntity{

	@Column(name = "name",nullable = false,updatable = false)
	private String name;
	@Column(name="description",nullable = false)
	private String description;
	@Column(name = "original_price",nullable = false)
	private String originalPrice;
	@Column(name = "discounted_price",nullable = false)
	private String discountedPrice;
	@Column(name = "updated_on",nullable = false)
	private String updatedOn;
	@Column(name="image_url",nullable = false)
	private String imageUrl;
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getOriginalPrice() {
		return originalPrice;
	}
	public void setOriginalPrice(String originalPrice) {
		this.originalPrice = originalPrice;
	}
	public String getDiscountedPrice() {
		return discountedPrice;
	}
	public void setDiscountedPrice(String discountedPrice) {
		this.discountedPrice = discountedPrice;
	}
	public String getUpdatedOn() {
		return updatedOn;
	}
	public void setUpdatedOn(String updatedOn) {
		this.updatedOn = updatedOn;
	}
	public String getImageUrl() {
		return imageUrl;
	}
	public void setImageUrl(String imageUrl) {
		this.imageUrl = imageUrl;
	}
	
	public Course() {
		super();
		// TODO Auto-generated constructor stub
	}
	public Course(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		// TODO Auto-generated constructor stub
	}
	public Course(Instant createdAt, Instant updatedAt, String createdBy, String updatedBy, String name,
			String description, String originalPrice, String discountedPrice, String updatedOn, String imageUrl) {
		super(createdAt, updatedAt, createdBy, updatedBy);
		this.name = name;
		this.description = description;
		this.originalPrice = originalPrice;
		this.discountedPrice = discountedPrice;
		this.updatedOn = updatedOn;
		this.imageUrl = imageUrl;
	}
	@Override
	public String toString() {
		return "Course [name=" + name + ", description=" + description + ", originalPrice=" + originalPrice
				+ ", discountedPrice=" + discountedPrice + ", updatedOn=" + updatedOn + ", imageUrl=" + imageUrl + "]";
	}
	
}
