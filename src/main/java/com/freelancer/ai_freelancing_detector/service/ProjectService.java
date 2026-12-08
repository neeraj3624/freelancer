package com.freelancer.ai_freelancing_detector.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.freelancer.ai_freelancing_detector.entity.JobApplication;
import com.freelancer.ai_freelancing_detector.entity.Project;
import com.freelancer.ai_freelancing_detector.entity.Skill;
import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.enums.ProjectStatus;
import com.freelancer.ai_freelancing_detector.repository.ApplicationRepository;
import com.freelancer.ai_freelancing_detector.repository.ProjectRepository;
import com.freelancer.ai_freelancing_detector.repository.SkillRepository;
import com.freelancer.ai_freelancing_detector.security.SecurityUtil;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProjectService {

	private final ProjectRepository projectRepository;
	private final SkillRepository skillRepository;
    private final SecurityUtil securityUtil;
    private final ApplicationRepository applicationRepository;
    


	public Project getAllSkills(Project project) {

	    if (project.getSkills() != null) {
	        List<Long> ids = project.getSkills()
	                                .stream()
	                                .map(Skill::getId)
	                                .toList();

	        project.setSkillIds(ids); // 🔥 THIS LINE FIXES YOUR ISSUE
	    }

	    return project;
	}

	@Transactional
	public Project initializeProject(Project project) {

		if (project.getSkillIds() != null && !project.getSkillIds().isEmpty()) {
			List<Skill> selectedSkills = skillRepository.findAllById(project.getSkillIds());
			project.setSkills(selectedSkills);
		}
		project.setOwner(securityUtil.getCurrentUserFromDb());
		project.setStatus(ProjectStatus.OPEN);
		return projectRepository.save(project);
	}

	public Project getById(Long id) {
		return projectRepository.findById(id).orElse(null);
	}

	public void deleteById(Long id) {
		projectRepository.deleteById(id);
	}

	public List<Project> findByStatus(ProjectStatus open) {
		return projectRepository.findByStatus(open);
	}
	
	public List<JobApplication> getApplicationsForProject(Long projectId) {
        return applicationRepository.findByProjectId(projectId);
    }

	public List<Project> findCompletedProjectsByDeveloper(User developer) {
        return projectRepository.findByAssignedToAndStatus(developer, ProjectStatus.COMPLETED);
    }

	public List<Project> findByAssignedTo(User currentUser) {
		return projectRepository.findByAssignedTo(currentUser);
	}

	public List<Project> findByOwner(User currentUser) {
		return projectRepository.findByOwner(currentUser);
	}
}