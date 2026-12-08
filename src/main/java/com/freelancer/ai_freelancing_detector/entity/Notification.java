package com.freelancer.ai_freelancing_detector.entity;

import java.time.LocalDateTime;

import com.freelancer.ai_freelancing_detector.enums.ApplicationStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String message; 
    private String link; 
    
    @Builder.Default
    private boolean isRead = false;
    
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToOne
    private User recipient; 

    // ADD THIS: Link to the specific application
    @ManyToOne
    private JobApplication jobApplication; 
    
    @Enumerated(EnumType.STRING)
    private ApplicationStatus statusSnapshot; // The status at the time of notifying
    
}
