package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.Customer;
import com.supermarket.supermarket_ordering_system.model.Order;
import com.supermarket.supermarket_ordering_system.model.OrderItem;
import com.supermarket.supermarket_ordering_system.model.ProductInventory;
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
     * Computes high-level business analytics (revenue, order counts, customer behavior, and product purchase stats)
     * using standard procedural loops instead of complex streams.
     */
    @GetMapping("/summary")
    public ResponseEntity<Map<String, Object>> getSummary() {
        List<Order> allOrders = orderRepository.findAll();

        double totalRevenue = 0.0;
        long pendingOrders = 0;
        long deliveredOrders = 0;
        long cancelledOrders = 0;

        // Customer spending calculation
        Map<String, Map<String, Object>> customerSpendingMap = new HashMap<>();
        // Product units sold calculation
        Map<Long, Integer> productUnitsSoldMap = new HashMap<>();
        Map<Long, Double> productRevenueMap = new HashMap<>();
        Map<Long, String> productNamesMap = new HashMap<>();
        Map<Long, String> productCategoryMap = new HashMap<>();
        Map<Long, String> productImgMap = new HashMap<>();

        // Procedural loop: Iterate through all orders to accumulate counts, revenue, and behavior
        for (Order order : allOrders) {
            String status = order.getStatus();
            if ("Delivered".equalsIgnoreCase(status)) {
                totalRevenue = totalRevenue + order.getTotalAmount();
                deliveredOrders++;
            } else if ("Pending".equalsIgnoreCase(status)) {
                pendingOrders++;
            } else if ("Cancelled".equalsIgnoreCase(status)) {
                cancelledOrders++;
            }

            // High Spending Customer tracking (non-cancelled orders)
            if (!"Cancelled".equalsIgnoreCase(status)) {
                Customer c = order.getCustomer();
                if (c != null && c.getEmail() != null) {
                    String email = c.getEmail();
                    Map<String, Object> cData = customerSpendingMap.getOrDefault(email, new HashMap<>());
                    cData.put("name", c.getName() != null && !c.getName().trim().isEmpty() ? c.getName() : email.split("@")[0]);
                    cData.put("email", email);
                    cData.put("phone", c.getContactNumber() != null ? c.getContactNumber() : (order.getCustomerPhone() != null ? order.getCustomerPhone() : "N/A"));

                    double currentSpent = (double) cData.getOrDefault("totalSpent", 0.0);
                    cData.put("totalSpent", Math.round((currentSpent + order.getTotalAmount()) * 100.0) / 100.0);

                    int currentOrders = (int) cData.getOrDefault("orderCount", 0);
                    cData.put("orderCount", currentOrders + 1);

                    customerSpendingMap.put(email, cData);
                }

                // Item purchase aggregation
                if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                    for (OrderItem oi : order.getOrderItems()) {
                        if (oi.getProductId() != null) {
                            Long pid = oi.getProductId();
                            productUnitsSoldMap.put(pid, productUnitsSoldMap.getOrDefault(pid, 0) + oi.getQuantity());
                            productRevenueMap.put(pid, productRevenueMap.getOrDefault(pid, 0.0) + oi.getTotalPrice());
                            if (oi.getProductName() != null) productNamesMap.put(pid, oi.getProductName());
                            if (oi.getProductCategory() != null) productCategoryMap.put(pid, oi.getProductCategory());
                            if (oi.getImageUrl() != null) productImgMap.put(pid, oi.getImageUrl());
                        }
                    }
                }
            }
        }

        // Include all active products so products with 0 sales are properly registered
        List<ProductInventory> activeInventory = productInventoryRepository.findByStatus("ACTIVE");
        for (ProductInventory pi : activeInventory) {
            productNamesMap.putIfAbsent(pi.getId(), pi.getName());
            productCategoryMap.putIfAbsent(pi.getId(), pi.getCategory());
            productImgMap.putIfAbsent(pi.getId(), pi.getImageUrl());
            productUnitsSoldMap.putIfAbsent(pi.getId(), 0);
            productRevenueMap.putIfAbsent(pi.getId(), 0.0);
        }

        // Determine Most Purchased and Lowest Purchased items
        Map<String, Object> mostPurchasedItem = null;
        Map<String, Object> lowestPurchasedItem = null;

        Long maxPid = null;
        int maxQty = -1;

        Long minPid = null;
        int minQty = Integer.MAX_VALUE;

        for (Map.Entry<Long, Integer> entry : productUnitsSoldMap.entrySet()) {
            Long pid = entry.getKey();
            int qty = entry.getValue();

            if (qty > maxQty) {
                maxQty = qty;
                maxPid = pid;
            }
            if (qty < minQty) {
                minQty = qty;
                minPid = pid;
            }
        }

        if (maxPid != null && maxQty > 0) {
            mostPurchasedItem = new HashMap<>();
            mostPurchasedItem.put("productId", maxPid);
            mostPurchasedItem.put("name", productNamesMap.get(maxPid));
            mostPurchasedItem.put("category", productCategoryMap.get(maxPid));
            mostPurchasedItem.put("imageUrl", productImgMap.get(maxPid));
            mostPurchasedItem.put("unitsSold", maxQty);
            mostPurchasedItem.put("revenue", Math.round(productRevenueMap.getOrDefault(maxPid, 0.0) * 100.0) / 100.0);
        }

        if (minPid != null) {
            lowestPurchasedItem = new HashMap<>();
            lowestPurchasedItem.put("productId", minPid);
            lowestPurchasedItem.put("name", productNamesMap.get(minPid));
            lowestPurchasedItem.put("category", productCategoryMap.get(minPid));
            lowestPurchasedItem.put("imageUrl", productImgMap.get(minPid));
            lowestPurchasedItem.put("unitsSold", minQty == Integer.MAX_VALUE ? 0 : minQty);
            lowestPurchasedItem.put("revenue", Math.round(productRevenueMap.getOrDefault(minPid, 0.0) * 100.0) / 100.0);
        }

        // Sort customer spenders descending
        List<Map<String, Object>> topCustomers = new ArrayList<>(customerSpendingMap.values());
        for (int i = 0; i < topCustomers.size() - 1; i++) {
            for (int j = 0; j < topCustomers.size() - i - 1; j++) {
                double spentA = (double) topCustomers.get(j).get("totalSpent");
                double spentB = (double) topCustomers.get(j + 1).get("totalSpent");
                if (spentA < spentB) {
                    Map<String, Object> temp = topCustomers.get(j);
                    topCustomers.set(j, topCustomers.get(j + 1));
                    topCustomers.set(j + 1, temp);
                }
            }
        }

        Map<String, Object> topCustomer = topCustomers.isEmpty() ? null : topCustomers.get(0);

        long totalProducts = activeInventory.size();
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
        summary.put("topCustomer", topCustomer);
        summary.put("topCustomers", topCustomers);
        summary.put("mostPurchasedItem", mostPurchasedItem);
        summary.put("lowestPurchasedItem", lowestPurchasedItem);

        return ResponseEntity.ok(summary);
    }
}
