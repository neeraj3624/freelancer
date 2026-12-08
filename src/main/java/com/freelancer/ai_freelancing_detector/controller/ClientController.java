package com.freelancer.ai_freelancing_detector.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.freelancer.ai_freelancing_detector.entity.JobApplication;
import com.freelancer.ai_freelancing_detector.entity.Project;
import com.freelancer.ai_freelancing_detector.entity.Skill;
import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.enums.ApplicationStatus;
import com.freelancer.ai_freelancing_detector.enums.ProjectStatus;
import com.freelancer.ai_freelancing_detector.enums.ProjectStatus;
import com.freelancer.ai_freelancing_detector.security.SecurityUtil;
import com.freelancer.ai_freelancing_detector.service.JobApplicationService;
import com.freelancer.ai_freelancing_detector.service.NotificationService;
import com.freelancer.ai_freelancing_detector.service.ProjectService;
import com.freelancer.ai_freelancing_detector.service.SkillService;
import com.freelancer.ai_freelancing_detector.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/client")
public class ClientController {

	private final UserService userService;
	private final SkillService skillService;
	private final ProjectService projectService;
	private final SecurityUtil securityUtil;
	private final JobApplicationService applicationService;
	private final NotificationService notificationService;

	// ---------------- DASHBOARD ----------------
	
	@GetMapping("/dashboard")
	public String showDashboard(Model model) {
		
		User currentUser = securityUtil.getCurrentUserFromDb();
		
	    List<Project> clientProjects = projectService.findByOwner(currentUser);
	    
	    // Calculate Budget
	    double totalBudget = clientProjects.stream()
	            .mapToDouble(Project::getBudget)
	            .sum();

	    // Get Applications for these projects
	    List<JobApplication> recentApps = applicationService.findTop5ByProjectOwnerOrderByAppliedAtDesc(currentUser);

	    model.addAttribute("projects", clientProjects);
	    model.addAttribute("recentProjects", clientProjects.stream().limit(3).toList());
	    model.addAttribute("totalBudget", totalBudget);
	    model.addAttribute("totalApplicants", recentApps.size());
	    model.addAttribute("recentApplications", recentApps);
	    model.addAttribute("activeProjectCount", clientProjects.stream()
	    	    .filter(p -> p.getStatus() == ProjectStatus.IN_PROGRESS)
	    	    .count());	    
	    return "client/dashboard";
	}
	

	// ---------------- PROFILE ----------------
	@GetMapping("/profile")
	public String viewProfile(Model model) {

		// ✅ ALWAYS fetch fresh from DB
		User user = securityUtil.getCurrentUserFromDb();
		List<Long> ids = user.getSkills().stream().map(Skill::getId).toList();
		user.setSkillIds(ids);

		model.addAttribute("currentUser", user);
		model.addAttribute("skills1", skillService.getAllApprovedSkills());

		return "client/profile";
	}

	@PostMapping("/profile/update")
	public String updateProfile(@ModelAttribute("currentUser") User updatedUser,
			RedirectAttributes redirectAttributes) {
		// 1. Get the existing user from DB to keep the password and email safe
		User existingUser = userService.getById(updatedUser.getId());

		if (existingUser != null) {

			userService.save(existingUser, updatedUser);
			redirectAttributes.addFlashAttribute("success", "Profile successfully updated");
		}

		return "redirect:/client/profile";
	}

	// ---------------- PROJECT CREATE ----------------
	@GetMapping("/project/create")
	public String createProjectPage(Model model) {
		model.addAttribute("project", new Project()); // replace with Project DTO/Entity
		model.addAttribute("allSkills", skillService.getAllApprovedSkills()); // replace with Project DTO/Entity
		return "client/create-project";
	}

	@PostMapping("/project/create")
	public String saveProject(@ModelAttribute Project project, RedirectAttributes attributes) {
		projectService.initializeProject(project);
		attributes.addFlashAttribute("success", "Project created successfully");
		return "redirect:/client/projects";
	}

	// ---------------- PROJECT LIST ----------------
	@GetMapping("/projects")
	public String viewProjects(Model model) {
		model.addAttribute("projects", userService.getClientProjects());
		return "client/projects";
	}

	@GetMapping("/project/edit/{id}")
	public String editProject(@PathVariable Long id, Model model) {

		Project project2 = projectService.getById(id);
		Project project = projectService.getAllSkills(project2);
		model.addAttribute("project", project);
		model.addAttribute("allSkills", skillService.getAllApprovedSkills());

		return "client/create-project"; // reuse same form
	}

	@GetMapping("/project/delete/{id}")
	public String deleteProject(@PathVariable Long id, RedirectAttributes redirectAttributes) {

		projectService.deleteById(id);
		redirectAttributes.addFlashAttribute("success", "Project deleted successfully");
		return "redirect:/client/projects";
	}

	// ---------------- VIEW APPLICANTS ----------------

	@GetMapping("/project/applicants")
	public String viewApplicants(Model model) {
		model.addAttribute("projects", userService.getClientProjects());
		return "client/applicants";
	}
	
	@GetMapping("/project/applicants/{id}")
	public String viewSpecificApplicants(@PathVariable Long id, Model model) {
		Project project = projectService.getById(id);

		List<JobApplication> applications = projectService.getApplicationsForProject(id);
		model.addAttribute("project", project);
		model.addAttribute("applications", applications);

		return "client/project-applicants-list";
	}
	
	@GetMapping("/application/action/{id}")
	public String showActionPage(@PathVariable Long id, Model model) {

	    JobApplication app = applicationService.findbyId(id);

	    model.addAttribute("app", app);

	    return "client/application-action"; // new HTML
	}
	
	@PostMapping("/application/action/{id}")
	public String takeAction(
	        @PathVariable Long id,
	        @RequestParam("status") String status,
	        @RequestParam("feedback") String feedback,
	        RedirectAttributes redirectAttributes) {

	    JobApplication app = applicationService.findbyId(id);

	    if ("ACCEPTED".equals(status)) {
	        app.setStatus(ApplicationStatus.ACCEPTED);
	    } else if ("REJECTED".equals(status)) {
	        app.setStatus(ApplicationStatus.REJECTED);
	    }

	    app.setFeedback(feedback); // make sure field exists
	    applicationService.save(app);
	    
	    notificationService.sendNotification(app, feedback, null ,status);

	    redirectAttributes.addFlashAttribute("success", "Action submitted successfully");

	    return "redirect:/client/project/applicants/" + app.getProject().getId();
	}
	
	@GetMapping("/projects/{id}")
	public String getProjectDetails(@PathVariable Long id, Model model) {
	    // Fetch project data
	    Project project = projectService.getById(id);
	    
	    model.addAttribute("project", project);
	    model.addAttribute("applicants", project.getApplicants()); 
	    return "client/project-details"; 
	}
	
	
	

	@PostMapping("/project/applicants/request-interview/{id}")
	public String requestInterview(@PathVariable Long id , RedirectAttributes attributes) {
	    JobApplication app = applicationService.findbyId(id);
	    applicationService.requestAiInterview(app);
	    attributes.addFlashAttribute("success" , "Interview successfully scheduled...");
	    return "redirect:/client/project/applicants/" + app.getProject().getId();
	}

	@GetMapping("/freelancer-profile/{id}")
	public String viewDeveloperProfile(@PathVariable Long id, Model model) {
		User developer = userService.getById(id);
		List<Project> completedProjects = projectService.findCompletedProjectsByDeveloper(developer);

		model.addAttribute("developer", developer);
		model.addAttribute("projects", completedProjects); // developer.skills is already inside 'developer'

		return "client/developer-profile";
	}

	// ---------------- DELETE PROJECT ---------------
}