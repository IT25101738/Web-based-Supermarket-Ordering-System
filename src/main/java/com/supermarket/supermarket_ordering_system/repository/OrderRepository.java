package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.Customer;
import com.supermarket.supermarket_ordering_system.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for Order Entity.
 * Function 4: Order Management (IT25100675 - Gajasingha P.B)
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT o FROM Order o WHERE o.customer.id = :userId ORDER BY o.orderDate DESC")
    List<Order> findByUserId(@Param("userId") Long userId);

    List<Order> findByCustomer(Customer customer);

    List<Order> findByCustomerOrderByOrderDateDesc(Customer customer);

    List<Order> findByStatusIgnoreCaseOrderByOrderDateDesc(String status);

    List<Order> findAllByOrderByOrderDateDesc();

    long countByStatusIgnoreCase(String status);
}
