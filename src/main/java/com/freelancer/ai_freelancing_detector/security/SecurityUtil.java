package com.freelancer.ai_freelancing_detector.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.repository.UserRepository;



@Component
public class SecurityUtil {

    public SecurityUtil(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    private final UserRepository userRepository;

    // ✅ Get ID from session
    public Long getCurrentUserId() {
        Object principal = SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();

        if (principal instanceof CustomUserDetails userDetails) {
            return userDetails.getUser().getId();
        }

        return null;
    }

    // ✅ Get fresh user from DB
    public User getCurrentUserFromDb() {
        Long userId = getCurrentUserId();

        if (userId == null) {
            return null;
        }

        return userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}