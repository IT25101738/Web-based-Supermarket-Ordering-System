package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.Order;
import com.supermarket.supermarket_ordering_system.repository.DiscountedProductRepository;
import com.supermarket.supermarket_ordering_system.repository.OrderRepository;
import com.supermarket.supermarket_ordering_system.repository.ProductInventoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * SalesReportController handles management analytics and summary statistics.
 * Concepts Demonstrated:
 * - Basic OOP: Class structure, Encapsulation, Aggregation (passing repositories into constructor).
 * - Procedural Basics: Enhanced for-loops, standard for-loops, if-else statements.
 * - Collections: ArrayList and HashMap.
 */
// @RestController: Spring framework annotation that marks this class as a REST web controller returning JSON data
@RestController
// @RequestMapping: Defines the base URL path for all endpoints in this controller
@RequestMapping("/api/reports")
// @CrossOrigin: Allows web browser requests from different origins/ports during development
@CrossOrigin("*")
public class SalesReportController {

    // Repositories used via Constructor Injection (Aggregation in OOP)
    private final OrderRepository orderRepository;
    private final ProductInventoryRepository productInventoryRepository;
    private final DiscountedProductRepository discountedProductRepository;

    /**
     * Parameterized Constructor for dependency injection.
     * Demonstrates Constructor Injection and Aggregation.
     */
    public SalesReportController(OrderRepository orderRepository,
                                 ProductInventoryRepository productInventoryRepository,
                                 DiscountedProductRepository discountedProductRepository) {
        this.orderRepository = orderRepository;
        this.productInventoryRepository = productInventoryRepository;
        this.discountedProductRepository = discountedProductRepository;
    }

    /**
     * [READ OPERATION]
     * GET /api/reports/summary
     * Computes high-level business analytics (revenue, order counts, active items, and recent orders)
     * using standard procedural loops instead of complex streams.
     */
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        List<Order> allOrders = orderRepository.findAll();

        double totalRevenue = 0.0;
        long pendingOrders = 0;
        long deliveredOrders = 0;
        long cancelledOrders = 0;

        // Procedural loop: Iterate through all orders to accumulate counts and revenue
        for (Order order : allOrders) {
            String status = order.getStatus();
            if ("Delivered".equals(status)) {
                totalRevenue = totalRevenue + order.getTotalAmount();
                deliveredOrders++;
            } else if ("Pending".equals(status)) {
                pendingOrders++;
            } else if ("Cancelled".equals(status)) {
                cancelledOrders++;
            }
        }

        long totalProducts = productInventoryRepository.findByStatus("ACTIVE").size();
        long activeDiscounts = discountedProductRepository.findCurrentlyActive(LocalDate.now()).size();

        // Calculate Average Order Value (from delivered orders only)
        double averageOrderValue = 0.0;
        if (deliveredOrders > 0) {
            averageOrderValue = totalRevenue / deliveredOrders;
        }

        // Sort orders by orderDate descending using standard bubble sort
        List<Order> sortedOrders = new ArrayList<>(allOrders);
        for (int i = 0; i < sortedOrders.size() - 1; i++) {
            for (int j = 0; j < sortedOrders.size() - i - 1; j++) {
                Order orderA = sortedOrders.get(j);
                Order orderB = sortedOrders.get(j + 1);
                if (orderA.getOrderDate() != null && orderB.getOrderDate() != null) {
                    if (orderA.getOrderDate().isBefore(orderB.getOrderDate())) {
                        // Swap elements to place newer orders first
                        sortedOrders.set(j, orderB);
                        sortedOrders.set(j + 1, orderA);
                    }
                }
            }
        }

        // Procedural collection: extract up to the first 10 recent orders
        List<Order> recentOrders = new ArrayList<>();
        int limit = 10;
        if (sortedOrders.size() < limit) {
            limit = sortedOrders.size();
        }
        for (int i = 0; i < limit; i++) {
            recentOrders.add(sortedOrders.get(i));
        }

        // Build the response map using standard HashMap
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalRevenue", Math.round(totalRevenue * 100.0) / 100.0);
        summary.put("totalOrders", allOrders.size());
        summary.put("pendingOrders", pendingOrders);
        summary.put("deliveredOrders", deliveredOrders);
        summary.put("cancelledOrders", cancelledOrders);
        summary.put("totalProducts", totalProducts);
        summary.put("activeDiscounts", activeDiscounts);
        summary.put("averageOrderValue", Math.round(averageOrderValue * 100.0) / 100.0);
        summary.put("recentOrders", recentOrders);

        return ResponseEntity.ok(summary);
    }
}
