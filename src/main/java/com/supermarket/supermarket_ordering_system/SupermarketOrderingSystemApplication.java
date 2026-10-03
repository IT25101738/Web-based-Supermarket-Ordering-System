package com.supermarket.supermarket_ordering_system;

import com.supermarket.supermarket_ordering_system.model.Order;
import com.supermarket.supermarket_ordering_system.model.OrderItem;
import com.supermarket.supermarket_ordering_system.repository.OrderRepository;
import com.supermarket.supermarket_ordering_system.repository.OrderItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

/**
 * SupermarketOrderingSystemApplication is the main entry point for the SmartMart application.
 * Concepts Demonstrated:
 * - Static Members: The static main method serves as the standard execution starting point.
 * - Framework Initialization: SpringApplication.run boots up the embedded web server (Tomcat).
 */
// @SpringBootApplication: Convenience annotation enabling auto-configuration, component scanning, and property support
@SpringBootApplication
public class SupermarketOrderingSystemApplication {

    /**
     * Standard Main Method.
     * Starts the Spring Boot backend server.
     */
    public static void main(String[] args) {
        SpringApplication.run(SupermarketOrderingSystemApplication.class, args);
    }

    @Bean
    public CommandLineRunner initOrderItemsBackfill(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        return args -> {
            try {
                List<Order> orders = orderRepository.findAll();
                for (Order o : orders) {
                    boolean changed = false;
                    if (o.getCustomerPhone() == null && o.getCustomer() != null) {
                        o.setCustomerPhone(o.getCustomer().getContactNumber());
                        changed = true;
                    }
                    if (o.getAddress() == null && o.getCustomer() != null) {
                        o.setAddress(o.getCustomer().getAddress());
                        changed = true;
                    }
                    List<OrderItem> items = orderItemRepository.findByOrder(o);
                    if (items.isEmpty()) {
                        if (o.getId() != null && o.getId() == 3) {
                            OrderItem item1 = new OrderItem(o, 6L, "Fresh Farm Eggs (Pack of 10)", "Dairy", 1, 552.50, 552.50, "https://images.unsplash.com/photo-1582722872445-44dc5f7e3c8f?w=400");
                            OrderItem item2 = new OrderItem(o, 1L, "Fresh Red Apples", "Fruits", 1, 140.00, 140.00, "https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=400");
                            o.getOrderItems().add(item1);
                            o.getOrderItems().add(item2);
                            o.setItemsSummary("Fresh Farm Eggs (Pack of 10) (x1), Fresh Red Apples (x1)");
                            changed = true;
                        } else if (o.getId() != null && o.getId() == 4) {
                            OrderItem item1 = new OrderItem(o, 6L, "Fresh Farm Eggs (Pack of 10)", "Dairy", 1, 560.00, 560.00, "https://images.unsplash.com/photo-1582722872445-44dc5f7e3c8f?w=400");
                            o.getOrderItems().add(item1);
                            o.setItemsSummary("Fresh Farm Eggs (Pack of 10) (x1)");
                            changed = true;
                        }
                    }
                    if (changed) {
                        orderRepository.save(o);
                    }
                }
            } catch (Exception e) {
                System.out.println("[SupermarketOrderingSystemApplication] Order items check notice: " + e.getMessage());
            }
        };
    }
}
