package com.freelancer.ai_freelancing_detector.advise;

import java.util.List;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import com.freelancer.ai_freelancing_detector.entity.Notification;
import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.security.SecurityUtil;
import com.freelancer.ai_freelancing_detector.service.NotificationService;

import jakarta.servlet.http.HttpServletRequest;


@ControllerAdvice
public class GlobalUserAdvice {

	public GlobalUserAdvice(SecurityUtil securityUtil, NotificationService notificationService) {
		this.securityUtil = securityUtil;
		this.notificationService = notificationService;
	}

	private final SecurityUtil securityUtil;
	private final NotificationService notificationService;

	@ModelAttribute("currentUser")
	public User getCurrentUser() {
		return securityUtil.getCurrentUserFromDb();
	}

	public Object abc() {
		return notificationService.app();
	}

	@ModelAttribute
	public void addAttributes(Model model) {
		User user = securityUtil.getCurrentUserFromDb();
		if (user != null) {
			List<Notification> allNoti = notificationService.getUnreadByRecipient(user);
			model.addAttribute("notifications", allNoti);
			model.addAttribute("unreadNotiCount", allNoti.size());
			model.addAttribute("currentUser", user);
		}
	}

	public String ebr() {
		return "hi";
	}
	
	

}