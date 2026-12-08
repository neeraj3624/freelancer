package com.freelancer.ai_freelancing_detector.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.freelancer.ai_freelancing_detector.entity.JobApplication;
import com.freelancer.ai_freelancing_detector.entity.User;

@Repository
public interface ApplicationRepository extends JpaRepository<JobApplication, Long> {
	// Find all applications for a specific project
	List<JobApplication> findByProjectId(Long projectId);

	boolean existsByProjectIdAndFreelancerId(Long id, Long id2);

	List<JobApplication> findByFreelancerId(Long id);

	JobApplication findByProjectIdAndFreelancerId(Long id, Long id2);

	@Query("SELECT a FROM JobApplication a JOIN FETCH a.freelancer WHERE a.id = :id")
	Optional<JobApplication> findByIdWithFreelancer(@Param("id") Long id);

	List<JobApplication> findByFreelancer(User user);

	List<JobApplication> findTop5ByProjectOwnerOrderByAppliedAtDesc(User currentUser);
}