package com.freelancer.ai_freelancing_detector.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.enums.Role;
import com.freelancer.ai_freelancing_detector.service.UserService;

import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AuthController {

	private final UserService userService;

	@GetMapping("/register")
	public String showRegisterPage(Model model) {

	    User user = new User();
	    user.setRole(Role.CLIENT);

	    model.addAttribute("user", user); // MUST match name

	    model.addAttribute("roles", List.of(Role.CLIENT, Role.DEVELOPER));

	    return "register";
	}

	@PostMapping("/register")
	public String registerUser(@ModelAttribute("user") User user,
	                           RedirectAttributes redirectAttributes) {

	    if (user == null) {
	        System.out.println("USER IS NULL ❌");
	    } else {
	        System.out.println("USER: " + user);
	        System.out.println("ROLE: " + user.getRole());
	    }

	    try {
	        userService.register(user);
	        redirectAttributes.addFlashAttribute("success", "Your account is active!");
	        return "redirect:/login";

	    } catch (RuntimeException e) {
	        redirectAttributes.addFlashAttribute("regError", e.getMessage());
	        return "redirect:/register";
	    }
	}
	
	
	@GetMapping("/login")
	public String showLoginPage(Model model) {
		return "login"; 
	}
}
