package com.freelancer.ai_freelancing_detector.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.freelancer.ai_freelancing_detector.entity.Notification;
import com.freelancer.ai_freelancing_detector.entity.User;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Finds all unread notifications for the bell icon badge
    List<Notification> findByRecipientAndIsReadFalseOrderByCreatedAtDesc(User recipient);

    // Finds all notifications (history) for the dropdown list
    List<Notification> findByRecipientOrderByCreatedAtDesc(User recipient);

	long countByRecipientAndIsReadFalse(User user);
	
	@Modifying
	@Query("UPDATE Notification n SET n.isRead = true WHERE n.recipient = :user")
	void markAllAsRead(User user);
    
}