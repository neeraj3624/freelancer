package com.freelancer.ai_freelancing_detector.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin")
public class AdminController {
	
	// ---------------- DASHBOARD ----------------
	@GetMapping("/dashboard")
	public String clientDashboard() {
		return "admin/dashboard";
	}
}
