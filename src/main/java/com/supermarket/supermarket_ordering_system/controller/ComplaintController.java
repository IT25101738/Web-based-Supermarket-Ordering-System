package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.Complaint;
import com.supermarket.supermarket_ordering_system.model.Notification;
import com.supermarket.supermarket_ordering_system.repository.ComplaintRepository;
import com.supermarket.supermarket_ordering_system.repository.NotificationRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * ComplaintController handles customer complaint ticketing and support ticket updates (UC-01).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation, Constructor Injection, Object Instantiation.
 * - Procedural Basics: if/else checks, Optional handling.
 * - Collections: List<Complaint>, Map<String, String>.
 */
// @RestController: Spring REST controller that handles HTTP requests and produces JSON
@RestController
// @RequestMapping: Base route for complaints
@RequestMapping("/api/complaints")
// @CrossOrigin: Enables web browser client interaction across domains
@CrossOrigin("*")
public class ComplaintController {

    private final ComplaintRepository complaintRepository;
    private final NotificationRepository notificationRepository;

    /**
     * Parameterized Constructor for dependency injection.
     */
    public ComplaintController(
            ComplaintRepository complaintRepository,
            NotificationRepository notificationRepository) {
        this.complaintRepository = complaintRepository;
        this.notificationRepository = notificationRepository;
    }

    /**
     * [CREATE OPERATION]
     * POST /api/complaints
     * Customer submits a new complaint ticket.
     */
    @PostMapping
    public ResponseEntity<Complaint> submitComplaint(@RequestBody Map<String, String> body) {
        Complaint complaint = new Complaint();
        complaint.setCustomerEmail(body.get("customerEmail"));
        complaint.setSubject(body.get("subject"));
        complaint.setMessage(body.get("message"));
        // status defaults to "OPEN", submittedAt defaults to LocalDateTime.now() in model

        Complaint saved = complaintRepository.save(complaint);

        // [CREATE] Automatically create in-app confirmation notification for customer
        if (saved.getCustomerEmail() != null) {
            String title = "Support Ticket #" + saved.getId() + " Created";
            String msg = "Your support ticket '" + saved.getSubject() + "' has been submitted. Our team will look into it shortly.";
            Notification notification = new Notification(saved.getCustomerEmail(), title, msg);
            notificationRepository.save(notification);
        }

        return ResponseEntity.ok(saved);
    }

    /**
     * [READ OPERATION]
     * GET /api/complaints/customer/{email}
     * Fetches all complaints submitted by a specific customer.
     */
    @GetMapping("/customer/{email}")
    public ResponseEntity<List<Complaint>> getComplaintsByCustomer(@PathVariable String email) {
        List<Complaint> complaints = complaintRepository.findByCustomerEmailOrderBySubmittedAtDesc(email);
        return ResponseEntity.ok(complaints);
    }

    /**
     * [READ OPERATION]
     * GET /api/complaints
     * Fetches all support tickets for staff management view.
     */
    @GetMapping
    public ResponseEntity<List<Complaint>> getAllComplaints() {
        List<Complaint> complaints = complaintRepository.findAllByOrderBySubmittedAtDesc();
        return ResponseEntity.ok(complaints);
    }

    /**
     * [UPDATE OPERATION]
     * PUT /api/complaints/{id}/status
     * Staff updates the status (OPEN, IN_PROGRESS, RESOLVED, CLOSED) and notes of a ticket.
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<Complaint> updateComplaintStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        Optional<Complaint> optional = complaintRepository.findById(id);
        if (!optional.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Complaint complaint = optional.get();
        complaint.setStatus(body.get("status"));
        complaint.setStaffNotes(body.get("staffNotes"));
        complaint.setUpdatedAt(LocalDateTime.now());

        Complaint saved = complaintRepository.save(complaint);

        // [CREATE] Send notification to customer informing them of the ticket update
        if (saved.getCustomerEmail() != null) {
            String title = "Support Ticket #" + saved.getId() + " - " + saved.getStatus();
            String notePart = "";
            if (saved.getStaffNotes() != null && !saved.getStaffNotes().trim().isEmpty()) {
                notePart = " Staff notes: " + saved.getStaffNotes().trim();
            }
            String msg = "Your ticket '" + saved.getSubject() + "' status has been updated to: " + saved.getStatus() + "." + notePart;
            Notification notification = new Notification(saved.getCustomerEmail(), title, msg);
            notificationRepository.save(notification);
        }

        return ResponseEntity.ok(saved);
    }

    /**
     * [DELETE OPERATION]
     * DELETE /api/complaints/{id}
     * Deletes a complaint ticket by ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteComplaint(@PathVariable Long id) {
        if (!complaintRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        complaintRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}