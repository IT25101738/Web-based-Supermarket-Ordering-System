package com.supermarket.supermarket_ordering_system.repository;

import com.supermarket.supermarket_ordering_system.model.CartItem;
import com.supermarket.supermarket_ordering_system.model.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    List<CartItem> findByCustomer(Customer customer);
    CartItem findByCustomerAndProductId(Customer customer, Long productId);
    void deleteByCustomer(Customer customer);
}
