package com.freelancer.ai_freelancing_detector.entity;

import java.time.LocalDateTime;

import com.freelancer.ai_freelancing_detector.enums.ApplicationStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobApplication {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	@JoinColumn(name = "project_id")
	private Project project;

	
	@ManyToOne
	@JoinColumn(name = "freelancer_id")
	private User freelancer;

	@Column(columnDefinition = "TEXT")
	private String proposal; // The "Cover Letter"

	private Double bidAmount;

	private LocalDateTime appliedAt;

	@Enumerated(EnumType.STRING)
	private ApplicationStatus status; // PENDING, ACCEPTED, REJECTED

	private Integer estimatedDays;

	@Column(columnDefinition = "TEXT")
	private String technicalApproach; // How they plan to build it

	@Column(columnDefinition = "TEXT")
	private String milestones; // Phase 1, Phase 2, etc.

	private String portfolioLink; // Specific link for this project proof
	
	private Double interviewScore;   // ⭐ FINAL SCORE
	
	@Column(length = 1000)
	private String feedback;
	

}