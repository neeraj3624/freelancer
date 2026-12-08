package com.freelancer.ai_freelancing_detector.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString
public class InterviewResponse {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne
	private JobApplication application;

	private Integer questionNumber;
	@Column(columnDefinition = "TEXT")
	private String questionText;

	@Column(columnDefinition = "TEXT")
	private String transcribedAnswer; // What the user spoke

	private Double score; // ⭐ NEW

	@Column(columnDefinition = "TEXT")
	private String feedback;
	
	private Boolean flagged;
	
	private String violationReason;
	
}