package com.freelancer.ai_freelancing_detector.controller;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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
import com.freelancer.ai_freelancing_detector.entity.Notification;
import com.freelancer.ai_freelancing_detector.entity.Project;
import com.freelancer.ai_freelancing_detector.entity.Skill;
import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.enums.ApplicationStatus;
import com.freelancer.ai_freelancing_detector.enums.ProjectStatus;
import com.freelancer.ai_freelancing_detector.security.SecurityUtil;
import com.freelancer.ai_freelancing_detector.service.JobApplicationService;
import com.freelancer.ai_freelancing_detector.service.NotificationService;
import com.freelancer.ai_freelancing_detector.service.ProjectService;
import com.freelancer.ai_freelancing_detector.service.SkillService;
import com.freelancer.ai_freelancing_detector.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/freelancer")
@RequiredArgsConstructor
public class DeveloperController {

	private final UserService userService;
	private final SkillService skillService;
	private final ProjectService projectService;
	private final SecurityUtil securityUtil;
	private final JobApplicationService applicationService;
	private final NotificationService notificationService;

	// ---------------- DASHBOARD ----------------
	@GetMapping("/dashboard")
    public String developerDashboard(Model model) {
		 
		User currentUser = securityUtil.getCurrentUserFromDb();
        
        // 2. Fetch Projects assigned to this developer
        List<Project> activeProjects = projectService.findByAssignedTo(currentUser);
     
        
        // 3. Fetch Job Applications to calculate stats
        List<JobApplication> myApplications = applicationService.findByFreelancer(currentUser);
        
        // --- CALCULATE STATS ---
        
        // Count applications with status PENDING
        long pendingAppsCount = myApplications.stream()
                .filter(app -> app.getStatus() == ApplicationStatus.PENDING)
                .count();

        // Calculate Average Interview Score
        double avgScore = myApplications.stream()
                .filter(app -> app.getInterviewScore() != null)
                .mapToDouble(JobApplication::getInterviewScore)
                .average()
                .orElse(0.0);

        // Calculate Total Earnings (Sum of budget for all projects assigned to user)
        double totalEarnings = activeProjects.stream()
                .filter(p -> p.getBudget() != null)
                .mapToDouble(Project::getBudget)
                .sum();

        // 4. Fetch Notifications for the feed
        List<Notification> notifications = notificationService.getNotificationsByUser(currentUser);

        // --- ADD TO MODEL ---
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("activeProjects", activeProjects);
        model.addAttribute("activeProjectsCount", activeProjects.size());
        model.addAttribute("pendingAppsCount", pendingAppsCount);
        model.addAttribute("avgScore", avgScore);
        model.addAttribute("totalEarnings", totalEarnings);
        model.addAttribute("notifications", notifications);

        long unreadCount = notificationService.getUnreadCount(currentUser);
        model.addAttribute("notiCount", unreadCount);
        
        return "freelancer/developer-dashboard"; 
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

		return "freelancer/freelancer-profile";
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

		return "redirect:/freelancer/profile";
	}

	// ---------------- PROJECT LIST ----------------

	@GetMapping("/projects")
	public String showAllProjects(Model model) {

	    List<Project> allProjects = projectService.findByStatus(ProjectStatus.OPEN);
	    User freelancer = securityUtil.getCurrentUserFromDb();

	    Map<Long, Boolean> appliedMap = new HashMap<>();

	    for (Project project : allProjects) {
	    	
	        boolean alreadyApplied = applicationService.existsByProjectAndFreelancer(project, freelancer);
	        appliedMap.put(project.getId(), alreadyApplied);
	    }
	    
	    model.addAttribute("projects", allProjects);
	    model.addAttribute("appliedMap", appliedMap);

	    return "freelancer/show-all-projects";
	}
	
	@GetMapping("/apply/{id}")
	public String apply(@PathVariable Long id, Model model) {
		Project project = projectService.getById(id);
		model.addAttribute("project", project);
		// Bind an empty application object for the form
		model.addAttribute("jobApplication", new JobApplication());
		return "freelancer/show-specific-project-detail";
	}

	@PostMapping("/apply/submit")
	public String submitApplication(@ModelAttribute JobApplication jobApplication,
	                               @RequestParam Long projectId,
	                               RedirectAttributes redirectAttributes) {

	    Project project = projectService.getById(projectId);
	    User freelancer = securityUtil.getCurrentUserFromDb();

	    if (freelancer == null)
	        return "redirect:/login";

	    boolean alreadyApplied = applicationService.existsByProjectAndFreelancer(project, freelancer);

	    if (alreadyApplied) {
	        redirectAttributes.addFlashAttribute("danger", "You already applied!");
	        return "redirect:/freelancer/projects";
	    }

	    jobApplication.setProject(project);
	    jobApplication.setFreelancer(freelancer);
	    jobApplication.setAppliedAt(LocalDateTime.now());
	    jobApplication.setStatus(ApplicationStatus.PENDING);

	    applicationService.save(jobApplication);

	    redirectAttributes.addFlashAttribute("success", "Application Initiated Successfully.");
	    return "redirect:/freelancer/projects";
	}
	
	
	@GetMapping("/applications")
	public String myApplications(Model model) {

	    User freelancer = securityUtil.getCurrentUserFromDb();

	    List<JobApplication> applications = applicationService.findByFreelancer(freelancer);

	    model.addAttribute("applications", applications);

	    return "freelancer/my-applications";
	}
	
	@GetMapping("/projects/{id}")
    public String viewProjectDetails(@PathVariable Long id, Model model) {
        // 1. Get the current user
        User currentUser = securityUtil.getCurrentUserFromDb();

        // 2. Find the project by ID
        Project project = projectService.getById(id);
        
        if (project == null) {
            return "redirect:/freelancer/applications?error=ProjectNotFound";
        }

        // 3. Check if this specific freelancer has an application for this project
        // This is used to show the "Your Status" card on the details page
        JobApplication userApp = applicationService.findByProjectAndFreelancer(project, currentUser);

        model.addAttribute("project", project);
        model.addAttribute("userApplication", userApp);

        return "freelancer/view-project-details";
    }
	
	
	
	@GetMapping("/notifications")
	public String showNotifications(Model model) {
	    
		User currentUser = securityUtil.getCurrentUserFromDb();
		
		 // mark all as read
	    notificationService.markAllAsRead(currentUser);
	    
	    
	    // 2. Fetch notifications for this specific freelancer
	    List<Notification> notifications = notificationService.getNotificationsByUser(currentUser);
	    
	    // 3. Get the count of unread notifications for the header badge
	    long unreadCount = notifications.stream()
	            .filter(n -> !n.isRead()) // Assuming you have an 'isRead' boolean
	            .count();

	    // 4. Add data to the model
	    model.addAttribute("notifications", notifications);
	    model.addAttribute("unreadNotiCount", unreadCount);
	    model.addAttribute("currentUser", currentUser);
	    
	    return "freelancer/notifications"; // This matches the path to your HTML file
	}
	
	
	@GetMapping("/pre-interview/{applicationId}")
    public String showInstructions(@PathVariable Long applicationId,RedirectAttributes attributes ,Model model) {
        // Fetch application details to show project name on instruction page
        JobApplication application = applicationService.findbyId(applicationId);
        if (application.getStatus() == ApplicationStatus.INTERVIEW_COMPLETED){
	    	attributes.addFlashAttribute("success", "Your interview has already been completed. You cannot attempt it again.");
			return "redirect:/freelancer/notifications";
		}
        model.addAttribute("jobApp", application);
        return "freelancer/pre-interview"; 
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
		model.addAttribute("applications", userService.getApplicants());
		return "client/applicants";
	}
	
	
	

}
