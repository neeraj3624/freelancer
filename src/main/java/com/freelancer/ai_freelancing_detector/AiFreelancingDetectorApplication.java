package com.freelancer.ai_freelancing_detector;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;

@SpringBootApplication
@EnableWebSecurity
public class AiFreelancingDetectorApplication {

	public static void main(String[] args) {
		SpringApplication.run(AiFreelancingDetectorApplication.class, args);
	}
}
