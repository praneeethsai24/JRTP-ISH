package com.nt.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "JR701_PLAN_MASTER")
@Data
public class PlanEntity {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer planId;
	private Integer caseNo;
	@Column(length = 50)
	private String planName;
	private LocalDate startDate;
	private LocalDate endDate;
	@Column(length = 40)
	private String descrpition;
	private String activeSw;
	@CreationTimestamp
	@Column(updatable = false)
	private LocalDateTime creationDate;
	@UpdateTimestamp
	@Column(insertable = false)
	private LocalDateTime updationDate;
	@Column(length = 30)
	private String createdBy;
	@Column(length = 30)
	private String updatedBy;
}
