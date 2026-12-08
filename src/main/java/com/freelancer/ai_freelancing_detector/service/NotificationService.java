package com.freelancer.ai_freelancing_detector.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.freelancer.ai_freelancing_detector.entity.JobApplication;
import com.freelancer.ai_freelancing_detector.entity.Notification;
import com.freelancer.ai_freelancing_detector.entity.User;
import com.freelancer.ai_freelancing_detector.enums.ApplicationStatus;
import com.freelancer.ai_freelancing_detector.repository.NotificationRepository;

import jakarta.transaction.Transactional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    public Notification saveNotification(JobApplication app, String message, String link) {
        Notification notification = Notification.builder()
                .recipient(app.getFreelancer())
                .message(message)
                .link(link)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .jobApplication(app) 
                .statusSnapshot(ApplicationStatus.INTERVIEW_PENDING)
                .build();
        return notificationRepository.save(notification);
    }
    
    public Notification sendNotification(JobApplication app, String message, String link , String status) {
        Notification notification = Notification.builder()
                .recipient(app.getFreelancer())
                .message(message)
                .link(link)
                .isRead(false)
                .createdAt(LocalDateTime.now())
                .jobApplication(app) 
                .build();
        
        if ("ACCEPTED".equals(status)) {
        	notification.setStatusSnapshot(ApplicationStatus.ACCEPTED);
	    } else if ("REJECTED".equals(status)) {
	    	notification.setStatusSnapshot(ApplicationStatus.REJECTED);
	    }else {
	    	notification.setStatusSnapshot(ApplicationStatus.INTERVIEW_PENDING);
	    }
        return notificationRepository.save(notification);
    }
    
 
    public List<Notification> getUnreadByRecipient(User recipient) {
        return notificationRepository.findByRecipientAndIsReadFalseOrderByCreatedAtDesc(recipient);
    }

    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }

    public void deleteNotification(Long id) {
        notificationRepository.deleteById(id);
    }


	public List<Notification> getNotificationsByUser(User currentUser) {
		return notificationRepository.findByRecipientOrderByCreatedAtDesc(currentUser);
	}
	
	public long getUnreadCount(User user) {
	    return notificationRepository.countByRecipientAndIsReadFalse(user);
	}
	
	@Transactional
	public void markAllAsRead(User user) {
	     notificationRepository.markAllAsRead(user);
	}
	
	

	public Object app() {
		// TODO Auto-generated method stub
		return null;
	}
}