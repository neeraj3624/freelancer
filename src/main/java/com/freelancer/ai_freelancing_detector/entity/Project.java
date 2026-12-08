package com.freelancer.ai_freelancing_detector.entity;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;

import com.freelancer.ai_freelancing_detector.enums.ProjectStatus;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;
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
public class Project {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String title;

	@Column(columnDefinition = "TEXT")
	private String description;

	@Builder.Default
	@ManyToMany(fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST, CascadeType.MERGE })
	@JoinTable(name = "project_skills",
			joinColumns = @JoinColumn(name = "project_id"), inverseJoinColumns = @JoinColumn(name = "skill_id"))
	private List<Skill> skills = new ArrayList<>();

	private String githubRepo;
	private String liveUrl;

	@ManyToOne
	private User owner; // The user who created the project

	@Transient
	@Builder.Default
	private List<Long> skillIds = new ArrayList<>();

	@DateTimeFormat(pattern = "yyyy-MM-dd")
	private LocalDate deadline;

	@Enumerated(EnumType.STRING)
	private ProjectStatus status;

	@ManyToOne
	@JoinColumn(name = "assigned_to")
	private User assignedTo;
	
	private Double budget;
	
	// Add this to your Project.java
	@Builder.Default
	@ManyToMany
	@JoinTable(
	    name = "project_applications",
	    joinColumns = @JoinColumn(name = "project_id"),
	    inverseJoinColumns = @JoinColumn(name = "user_id")
	)
	private List<User> applicants = new ArrayList<>();
	
}