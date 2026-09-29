package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.Staff;
import com.supermarket.supermarket_ordering_system.repository.StaffRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

/**
 * StaffController manages staff authentication and RBAC routing verification.
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation, Constructor Injection, Object Comparison.
 * - Procedural Basics: Nested if statements, equals() string comparison.
 * - HTTP Semantics: 200 OK vs 401 Unauthorized status codes.
 */
// @RestController: Spring REST Controller that returns JSON responses
@RestController
// @RequestMapping: Base route for staff endpoints
@RequestMapping("/api/staff")
// @CrossOrigin: Allows frontend client to connect from local browser
@CrossOrigin("*")
public class StaffController {

    private final StaffRepository staffRepository;

    /**
     * Parameterized Constructor for dependency injection.
     */
    public StaffController(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    /**
     * [READ / AUTHENTICATION OPERATION]
     * POST /api/staff/login
     * Verifies username and password against the staff table.
     */
    @PostMapping("/login")
    public ResponseEntity<?> loginStaff(@RequestBody Staff loginDetails) {
        // 1. Search database for staff by username using standard Optional
        Optional<Staff> staffOpt = staffRepository.findByUsername(loginDetails.getUsername());

        // 2. If user exists, check whether passwords match exactly
        if (staffOpt.isPresent()) {
            Staff existingStaff = staffOpt.get();

            if (existingStaff.getPassword().equals(loginDetails.getPassword())) {
                // Success: Return staff object containing username and role
                return ResponseEntity.ok(existingStaff);
            }
        }

        // 3. If authentication fails, return HTTP 401 Unauthorized
        return ResponseEntity.status(401).body("Invalid username or password");
    }
}