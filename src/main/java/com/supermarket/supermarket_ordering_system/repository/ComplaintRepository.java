package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.Complaint;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

    // Fetch all complaints for a specific customer, newest first
    List<Complaint> findByCustomerEmailOrderBySubmittedAtDesc(String email);

    // Fetch all complaints across all customers, newest first (for staff)
    List<Complaint> findAllByOrderBySubmittedAtDesc();
}