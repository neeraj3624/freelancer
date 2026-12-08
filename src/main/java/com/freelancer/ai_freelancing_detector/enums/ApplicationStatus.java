package com.freelancer.ai_freelancing_detector.enums;

public enum ApplicationStatus {
    PENDING,             // Initial state when freelancer applies
    INTERVIEW_PENDING,   // Client requested interview, waiting for freelancer to take it
    INTERVIEW_COMPLETED, // Freelancer finished the AI interview
    ACCEPTED,            // Client hired the freelancer
    REJECTED             // Client declined the application
}