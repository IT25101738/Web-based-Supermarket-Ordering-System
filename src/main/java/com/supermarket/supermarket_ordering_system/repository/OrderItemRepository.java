package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.Order;
import com.supermarket.supermarket_ordering_system.model.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrder(Order order);
    List<OrderItem> findByOrderId(Long orderId);
}
