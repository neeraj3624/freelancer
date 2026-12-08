package com.freelancer.ai_freelancing_detector.service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.freelancer.ai_freelancing_detector.entity.InterviewResponse;
import com.freelancer.ai_freelancing_detector.entity.JobApplication;
import com.freelancer.ai_freelancing_detector.entity.Skill;
import com.freelancer.ai_freelancing_detector.repository.InterviewResponseRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class InterviewService {

	private final InterviewResponseRepository interviewResponseRepository;
	private final JobApplicationService applicationService;
//	private final GeminiService geminiService;
	private final AiService aiService;

	public String evaluateAnswer(String question, String answer) {

	    String prompt = """
	        You are a strict technical interviewer.

	        Question:
	        %s

	        Candidate Answer:
	        %s

	        IMPORTANT:
	        - Return ONLY valid JSON
	        - Do NOT include markdown (no ```json)
	        - Do NOT include explanation outside JSON

	        Format:
	        {
	          "score": number between 0 and 10,
	          "feedback": "short clear feedback"
	        }
	        """.formatted(question, answer);

	    return generateText(prompt);
	}

	public void calculateFinalScore(JobApplication app) {

		List<InterviewResponse> responses = interviewResponseRepository.findByApplication(app);

		double avg = responses.stream().mapToDouble(r -> r.getScore() != null ? r.getScore() : 0).average().orElse(0.0);

		app.setInterviewScore(avg);
		applicationService.save(app);
	}

	public List<String> generateQuestionsPerSkill(List<Skill> skills) {

		String skillList = skills.stream().map(Skill::getName).collect(Collectors.joining(", "));

		String prompt = """
				    Generate technical interview questions.

				    Skills: %s

				    Rules:
				    - 2 questions per skill
				    - Mention skill name in each question
				    - No numbering
				    - Return only questions line by line
				""".formatted(skillList);

		String aiResponse = generateText(prompt);

		return Arrays.stream(aiResponse.split("\n"))
		        .map(String::trim)
		        .map(q -> q.replaceAll("^[\\-\\*\\d\\.]+", "").trim()) // better cleaning
		        .filter(q -> !q.isEmpty())
		        .limit(skills.size() * 2)
		        .toList();
	}
	

	public String generateText(String string) {
		return aiService.generateWithGroq(string);
	}

}
