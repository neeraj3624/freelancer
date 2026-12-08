package com.freelancer.ai_freelancing_detector.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.freelancer.ai_freelancing_detector.entity.JobApplication;
import com.freelancer.ai_freelancing_detector.entity.Project;
import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.enums.ApplicationStatus;
import com.freelancer.ai_freelancing_detector.repository.ApplicationRepository;

import jakarta.transaction.Transactional;

@Service
public class JobApplicationService {

	@Autowired
	private ApplicationRepository applicationRepository;
	@Autowired
	private NotificationService notificationService;

	public void save(JobApplication application) {
		applicationRepository.save(application);
	}

	public boolean existsByProjectAndFreelancer(Project project, User freelancer) {
		return applicationRepository.existsByProjectIdAndFreelancerId(project.getId(), freelancer.getId());
	}

	public List<JobApplication> findByFreelancer(User freelancer) {
		return applicationRepository.findByFreelancerId(freelancer.getId());
	}

	public JobApplication findByProjectAndFreelancer(Project project, User currentUser) {
		return applicationRepository.findByProjectIdAndFreelancerId(project.getId(), currentUser.getId());
	}
	
	@Transactional
	public void requestAiInterview(JobApplication app) {
	    
	    // 1. Update State
	    app.setStatus(ApplicationStatus.INTERVIEW_PENDING); 
	    applicationRepository.save(app);

	    // 2. Prepare Notification Data
	    String message = "Interview requested for: " + app.getProject().getTitle();
	    String link = "/freelancer/pre-interview/" + app.getId();
	    
	    // Pass the 'app' object itself to the service
	    notificationService.sendNotification(app, message, link, ApplicationStatus.INTERVIEW_PENDING.name());
	}

	public JobApplication findbyId(Long id) {
		return applicationRepository.findById(id)
		        .orElseThrow(() -> new RuntimeException("Application not found"));
	}
	
	public JobApplication findByIdWithFreelancer(Long id) {
	    // Use the custom query to ensure freelancer is loaded!
	    return applicationRepository.findByIdWithFreelancer(id)
	        .orElseThrow(() -> new RuntimeException("Application not found"));
	}

	public void updateStatus(JobApplication app) {
		app.setStatus(ApplicationStatus.INTERVIEW_COMPLETED);
		applicationRepository.save(app);

	}

	public List<JobApplication> findTop5ByProjectOwnerOrderByAppliedAtDesc(User currentUser) {
		return applicationRepository.findTop5ByProjectOwnerOrderByAppliedAtDesc(currentUser);

	}
	
}
