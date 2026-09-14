package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.CustomerFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface CustomerFeedbackRepository extends JpaRepository<CustomerFeedback, Long> {
    
    @Query("SELECT AVG(f.rating) FROM CustomerFeedback f")
    Double getAverageRating();
    
    @Query("SELECT COUNT(f) FROM CustomerFeedback f")
    long countTotalFeedbacks();
}
