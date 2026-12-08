package com.freelancer.ai_freelancing_detector.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.freelancer.ai_freelancing_detector.entity.Project;
import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.enums.ProjectStatus;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {

	List<Project> findByOwnerId(Long id);

	List<Project> findByStatus(ProjectStatus open);

	List<Project> findByAssignedToAndStatus(User developer, ProjectStatus completed);
	
	List<Project> findByAssignedTo(User user);

	List<Project> findByOwner(User currentUser);
}