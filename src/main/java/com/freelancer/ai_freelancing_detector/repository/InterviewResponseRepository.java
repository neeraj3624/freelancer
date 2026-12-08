package com.freelancer.ai_freelancing_detector.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.freelancer.ai_freelancing_detector.entity.InterviewResponse;
import com.freelancer.ai_freelancing_detector.entity.JobApplication;

@Repository
public interface InterviewResponseRepository extends JpaRepository<InterviewResponse, Long> {

	List<InterviewResponse> findByApplication(JobApplication app);

}
