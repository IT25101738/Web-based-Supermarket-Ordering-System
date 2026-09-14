package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.Staff;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface StaffRepository extends JpaRepository<Staff, Long> {
    // Custom method to look up a staff member by their username
    Optional<Staff> findByUsername(String username);
}