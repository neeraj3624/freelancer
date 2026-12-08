package com.freelancer.ai_freelancing_detector.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.freelancer.ai_freelancing_detector.entity.InterviewResponse;
import com.freelancer.ai_freelancing_detector.entity.JobApplication;
import com.freelancer.ai_freelancing_detector.entity.Project;
import com.freelancer.ai_freelancing_detector.entity.Skill;
import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.enums.ApplicationStatus;
import com.freelancer.ai_freelancing_detector.repository.InterviewResponseRepository;
import com.freelancer.ai_freelancing_detector.service.InterviewService;
import com.freelancer.ai_freelancing_detector.service.JobApplicationService;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/freelancer")
@RequiredArgsConstructor
public class InterviewController {

	private final JobApplicationService applicationService;
	private final InterviewResponseRepository interviewResponseRepository;
	private final InterviewService interviewService;
	
	
	private List<Skill> getMatchedSkills(User user, Project project) {

	    List<Skill> userSkills = user.getSkills();
	    List<Skill> projectSkills = project.getSkills();

	    return userSkills.stream()
	            .filter(projectSkills::contains)
	            .toList();
	}
	
	@GetMapping("/test-ai")
	@ResponseBody
	public String testAI() {
	    return interviewService.generateText("Say hello");
	}
	

	// ---------------- OPEN INTERVIEW ----------------
	@GetMapping("/interview/{appId}")
	public String openInterviewLab(@PathVariable Long appId, RedirectAttributes attributes, Model model) {

	    JobApplication application = applicationService.findbyId(appId);
	    
	    if (application.getStatus() == ApplicationStatus.INTERVIEW_COMPLETED){
	    	attributes.addFlashAttribute("danger", "Your interview has already been completed. You cannot attempt it again.");
			return "redirect:/freelancer/notifications";
		}

	    User user = application.getFreelancer();
	    Project project = application.getProject();

	    // ✅ Step 1: Match skills
	    List<Skill> matchedSkills = getMatchedSkills(user, project);

	    if (matchedSkills.isEmpty()) {
	    	attributes.addFlashAttribute("danger", "Your profile does not match project requirements.");
	        return "freelancer/not-eligible"; // create simple page
	    }

	    // ✅ Step 2: Generate questions per skill
	    List<String> questions = interviewService.generateQuestionsPerSkill(matchedSkills);

	    model.addAttribute("jobApp", application);
	    model.addAttribute("project", project);
	    model.addAttribute("questions", questions);

	    return "freelancer/interview-lab";
	}

	// ---------------- SAVE ANSWER + AI SCORE ----------------
	@PostMapping("/interview/save")
	@ResponseBody
	public ResponseEntity<?> saveResponse(@RequestBody InterviewResponse interviewResponse) {
		
		System.out.println("interviewResponse : "+interviewResponse);

	    JobApplication app = applicationService.findbyId(interviewResponse.getApplication().getId());
	    InterviewResponse.InterviewResponseBuilder builder = InterviewResponse.builder()
	            .application(app)
	            .questionText(interviewResponse.getQuestionText())
	            .transcribedAnswer(interviewResponse.getTranscribedAnswer())
	            .questionNumber(interviewResponse.getQuestionNumber());

	    // =========================
	    // 🚨 FLAGGED CASE
	    // =========================
	    if (Boolean.TRUE.equals(interviewResponse.getFlagged())) {

	        InterviewResponse response = builder
	                .score(0.0)
	                .feedback("Flagged for cheating: " + interviewResponse.getViolationReason())
	                .flagged(true)
	                .violationReason(interviewResponse.getViolationReason())
	                .build();

	        interviewResponseRepository.save(response);
	        interviewService.calculateFinalScore(app);

	        return ResponseEntity.ok("Saved as flagged");
	    }

	    // =========================
	    // 🤖 NORMAL AI FLOW
	    // =========================
	    String aiResult = interviewService.evaluateAnswer(
	            interviewResponse.getQuestionText(),
	            interviewResponse.getTranscribedAnswer()
	    );

	    Double score = extractScore(aiResult);
	    String feedback = extractFeedback(aiResult);

	    InterviewResponse response = builder
	            .score(score)
	            .feedback(feedback)
	            .flagged(false)
	            .build();

	    interviewResponseRepository.save(response);
	    interviewService.calculateFinalScore(app);
	    applicationService.updateStatus(app);

	    return ResponseEntity.ok("Saved with AI score");
	}

	// ---------------- JSON PARSER ----------------

	private String extractFeedback(String json) {
	    try {
	        ObjectMapper mapper = new ObjectMapper();

	        json = json.replaceAll("```json|```", "").trim();

	        JsonNode root = mapper.readTree(json);

	        return root.path("feedback").asText("No feedback");

	    } catch (Exception e) {
	        return "No feedback";
	    }
	}
	
	
	private Double extractScore(String json) {
	    try {
	        ObjectMapper mapper = new ObjectMapper();

	        // remove ```json ``` if present
	        json = json.replaceAll("```json|```", "").trim();

	        JsonNode root = mapper.readTree(json);

	        return root.path("score").asDouble(0.0);

	    } catch (Exception e) {
	        return 0.0;
	    }
	}
}
