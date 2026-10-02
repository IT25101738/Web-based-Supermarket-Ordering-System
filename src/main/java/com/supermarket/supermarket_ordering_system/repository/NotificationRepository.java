package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    // Fetch all notifications for a customer, newest first
    List<Notification> findByCustomerEmailOrderByCreatedAtDesc(String email);

    // Fetch only unread notifications for a customer
    List<Notification> findByCustomerEmailAndIsReadFalse(String customerEmail);
}