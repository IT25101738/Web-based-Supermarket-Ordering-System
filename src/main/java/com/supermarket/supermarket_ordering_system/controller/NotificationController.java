package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.Customer;
import com.supermarket.supermarket_ordering_system.model.Notification;
import com.supermarket.supermarket_ordering_system.model.Order;
import com.supermarket.supermarket_ordering_system.repository.CustomerRepository;
import com.supermarket.supermarket_ordering_system.repository.NotificationRepository;
import com.supermarket.supermarket_ordering_system.repository.OrderRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * NotificationController manages in-app notifications sent to customers (UC-01).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation, Constructor Injection.
 * - Procedural Basics: if/else conditions, count calculations, for-loops.
 * - Collections: List<Notification>, HashMap<String, Long>.
 */
// @RestController: Spring REST controller returning JSON
@RestController
// @RequestMapping: Base route for notifications
@RequestMapping("/api/notifications")
// @CrossOrigin: Enables cross-origin calls from browser frontend
@CrossOrigin("*")
public class NotificationController {

    private final NotificationRepository notificationRepository;
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;

    /**
     * Parameterized Constructor for dependency injection.
     */
    public NotificationController(
            NotificationRepository notificationRepository,
            OrderRepository orderRepository,
            CustomerRepository customerRepository) {
        this.notificationRepository = notificationRepository;
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
    }

    /**
     * Helper Method: Ensures orders placed by the customer have corresponding notification entries.
     * Backfills notifications for past orders (e.g. Delivered or Cancelled) that lacked records.
     */
    private void syncOrderNotifications(String email) {
        Customer customer = customerRepository.findByEmail(email);
        if (customer == null) {
            return;
        }

        List<Order> orders = orderRepository.findByCustomer(customer);
        List<Notification> existing = notificationRepository.findByCustomerEmailOrderByCreatedAtDesc(email);

        for (Order order : orders) {
            String orderPrefix = "Order #" + order.getId();
            boolean hasNotification = false;
            for (Notification notif : existing) {
                if (notif.getTitle() != null && notif.getTitle().contains(orderPrefix)) {
                    hasNotification = true;
                    break;
                }
            }

            if (!hasNotification) {
                String status = order.getStatus();
                String title = "Order #" + order.getId() + " - " + status;
                String message = "Your order #" + order.getId() + " status is: " + status + ".";
                if ("Delivered".equalsIgnoreCase(status)) {
                    message = "Great news! Your order #" + order.getId() + " has been successfully delivered. Thank you for shopping with SmartMart!";
                } else if ("Cancelled".equalsIgnoreCase(status)) {
                    message = "Notice: Your order #" + order.getId() + " has been cancelled. Please contact customer support if you need assistance.";
                } else if ("Dispatched".equalsIgnoreCase(status)) {
                    message = "Your order #" + order.getId() + " has been dispatched and is on its way to you.";
                } else if ("Packed".equalsIgnoreCase(status)) {
                    message = "Your order #" + order.getId() + " has been carefully packed and is prepared for delivery/pickup.";
                }
                Notification notification = new Notification(email, title, message);
                notificationRepository.save(notification);
            }
        }
    }

    /**
     * [READ OPERATION]
     * GET /api/notifications/{email}
     * Retrieves all notifications for a specific customer, newest first.
     */
    @GetMapping("/{email}")
    public ResponseEntity<List<Notification>> getNotifications(@PathVariable String email) {
        syncOrderNotifications(email);
        List<Notification> notifications = notificationRepository.findByCustomerEmailOrderByCreatedAtDesc(email);
        return ResponseEntity.ok(notifications);
    }

    /**
     * [READ OPERATION]
     * GET /api/notifications/{email}/unread-count
     * Returns the count of unread notifications for badge display.
     */
    @GetMapping("/{email}/unread-count")
    public ResponseEntity<Map<String, Long>> getUnreadCount(@PathVariable String email) {
        syncOrderNotifications(email);
        long count = notificationRepository.findByCustomerEmailAndIsReadFalse(email).size();
        Map<String, Long> result = new HashMap<>();
        result.put("count", count);
        return ResponseEntity.ok(result);
    }

    /**
     * [UPDATE OPERATION]
     * PUT /api/notifications/{id}/read
     * Marks a notification as read.
     */
    @PutMapping("/{id}/read")
    public ResponseEntity<Notification> markAsRead(@PathVariable Long id) {
        Optional<Notification> optional = notificationRepository.findById(id);
        if (!optional.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        Notification notification = optional.get();
        notification.setRead(true);
        Notification saved = notificationRepository.save(notification);
        return ResponseEntity.ok(saved);
    }

    /**
     * [UPDATE OPERATION]
     * PUT /api/notifications/{email}/read-all
     * Marks all unread notifications for a customer as read.
     */
    @PutMapping(value = { "/{email}/read-all", "/customer/{email}/read-all" })
    public ResponseEntity<Map<String, Object>> markAllAsRead(@PathVariable String email) {
        List<Notification> unread = notificationRepository.findByCustomerEmailAndIsReadFalse(email);
        for (Notification n : unread) {
            n.setRead(true);
        }
        notificationRepository.saveAll(unread);
        Map<String, Object> result = new HashMap<>();
        result.put("message", "All notifications marked as read");
        result.put("updatedCount", unread.size());
        return ResponseEntity.ok(result);
    }

    /**
     * [CREATE OPERATION]
     * POST /api/notifications
     * Staff or system creates and sends a notification to a customer.
     */
    @PostMapping
    public ResponseEntity<Notification> createNotification(@RequestBody Map<String, String> body) {
        Notification notification = new Notification();
        notification.setCustomerEmail(body.get("customerEmail"));
        notification.setTitle(body.get("title"));
        notification.setMessage(body.get("message"));

        Notification saved = notificationRepository.save(notification);
        return ResponseEntity.ok(saved);
    }

    /**
     * [DELETE OPERATION]
     * DELETE /api/notifications/{id}
     * Deletes a notification by ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNotification(@PathVariable Long id) {
        if (!notificationRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        notificationRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}