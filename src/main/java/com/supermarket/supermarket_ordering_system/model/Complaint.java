package com.supermarket.supermarket_ordering_system.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Complaint represents a customer support ticket or inquiry (UC-01).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation (private fields, public getters and setters).
 * - Constructors: Default and parameterized constructors.
 * - Framework Mapping: @Entity, @Table, and @Column(columnDefinition = "TEXT") for large string storage.
 */
@Entity
@Table(name = "complaints")
public class Complaint {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerEmail;
    private String subject;

    @Column(columnDefinition = "TEXT")
    private String message;

    private String status = "OPEN"; // "OPEN", "IN_PROGRESS", "RESOLVED", "CLOSED"

    @Column(columnDefinition = "TEXT")
    private String staffNotes;

    private LocalDateTime submittedAt = LocalDateTime.now();
    private LocalDateTime updatedAt;

    /**
     * Default No-Arg Constructor (required by JPA).
     */
    public Complaint() {
        super();
    }

    /**
     * Parameterized Constructor.
     */
    public Complaint(String customerEmail, String subject, String message) {
        super();
        this.customerEmail = customerEmail;
        this.subject = subject;
        this.message = message;
        this.status = "OPEN";
        this.submittedAt = LocalDateTime.now();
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

    public String getSubject() {
        return this.subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public String getMessage() {
        return this.message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getStaffNotes() {
        return this.staffNotes;
    }

    public void setStaffNotes(String staffNotes) {
        this.staffNotes = staffNotes;
    }

    public LocalDateTime getSubmittedAt() {
        return this.submittedAt;
    }

    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }

    public LocalDateTime getUpdatedAt() {
        return this.updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}