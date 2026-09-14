package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.Staff;
import com.supermarket.supermarket_ordering_system.repository.StaffRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@RestController
@RequestMapping("/api/staff")
@CrossOrigin("*") // Allows your frontend to connect during testing
public class StaffController {

    private final StaffRepository staffRepository;

    public StaffController(StaffRepository staffRepository) {
        this.staffRepository = staffRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginStaff(@RequestBody Staff loginDetails) {
        // 1. Search the database for the username
        Optional<Staff> staffOpt = staffRepository.findByUsername(loginDetails.getUsername());

        // 2. If the user exists, check if the password matches
        if (staffOpt.isPresent()) {
            Staff existingStaff = staffOpt.get();

            if (existingStaff.getPassword().equals(loginDetails.getPassword())) {
                // Success! Send the staff details back to the frontend
                return ResponseEntity.ok(existingStaff);
            }
        }

        // 3. If it fails, send an unauthorized error
        return ResponseEntity.status(401).body("Invalid username or password");
    }
}