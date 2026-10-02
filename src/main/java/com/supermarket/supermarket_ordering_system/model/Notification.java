package com.supermarket.supermarket_ordering_system.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Notification represents an in-app message or system alert sent to a customer (UC-01).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation (private fields, getters/setters).
 * - Constructors: Default and parameterized constructors.
 * - Framework Mapping: @Entity, @Table, @Column(columnDefinition = "TEXT").
 */
@Entity
@Table(name = "notifications")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerEmail;
    private String title;

    @Column(columnDefinition = "TEXT")
    private String message;

    private boolean isRead = false;
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * Default No-Arg Constructor (required by JPA).
     */
    public Notification() {
        super();
    }

    /**
     * Parameterized Constructor.
     */
    public Notification(String customerEmail, String title, String message) {
        super();
        this.customerEmail = customerEmail;
        this.title = title;
        this.message = message;
        this.isRead = false;
        this.createdAt = LocalDateTime.now();
    }

    // --- Encapsulation: Standard Public Getters and Setters ---

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerEmail() {
        return this.customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isRead() {
        return this.isRead;
    }

    public void setRead(boolean read) {
        this.isRead = read;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}