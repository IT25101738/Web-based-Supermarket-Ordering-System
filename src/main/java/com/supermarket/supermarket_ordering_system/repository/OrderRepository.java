package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByStatus(String status);
    
    @Query("SELECT COUNT(o) FROM Order o WHERE o.status = ?1")
    long countByStatus(String status);

    List<Order> findByOrderDateBetween(LocalDateTime startDate, LocalDateTime endDate);
    
    @Query("SELECT SUM(o.totalAmount) FROM Order o WHERE o.orderDate BETWEEN ?1 AND ?2 AND o.status = 'COMPLETED'")
    Double sumTotalAmountBetweenDates(LocalDateTime startDate, LocalDateTime endDate);
}
