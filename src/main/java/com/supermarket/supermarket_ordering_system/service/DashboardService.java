package com.supermarket.supermarket_ordering_system.service;

import com.supermarket.supermarket_ordering_system.repository.CustomerFeedbackRepository;
import com.supermarket.supermarket_ordering_system.repository.OrderItemRepository;
import com.supermarket.supermarket_ordering_system.repository.OrderRepository;
import com.supermarket.supermarket_ordering_system.repository.ProductInventoryRepository;
import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private CustomerFeedbackRepository feedbackRepository;

    @Autowired
    private ProductInventoryRepository inventoryRepository;

    public Map<String, Object> getDashboardMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        long pendingOrders = orderRepository.countByStatus("PENDING");
        long completedOrders = orderRepository.countByStatus("COMPLETED");
        long cancelledOrders = orderRepository.countByStatus("CANCELLED");

        LocalDateTime now = LocalDateTime.now();
        
        Double dailyRevenue = orderRepository.sumTotalAmountBetweenDates(now.minusDays(1), now);
        Double weeklyRevenue = orderRepository.sumTotalAmountBetweenDates(now.minusWeeks(1), now);
        Double monthlyRevenue = orderRepository.sumTotalAmountBetweenDates(now.minusMonths(1), now);

        if (dailyRevenue == null) {
            dailyRevenue = 0.0;
        }
        if (weeklyRevenue == null) {
            weeklyRevenue = 0.0;
        }
        if (monthlyRevenue == null) {
            monthlyRevenue = 0.0;
        }

        Double avgRating = feedbackRepository.getAverageRating();
        if (avgRating == null) {
            avgRating = 0.0;
        }

        List<Object[]> topSelling = orderItemRepository.findTopSellingProducts();
        
        List<ProductInventory> allProducts = inventoryRepository.findAll();
        double totalStockValue = 0.0;
        int lowStockCount = 0;

        for (ProductInventory product : allProducts) {
            totalStockValue += (product.getPrice() * product.getStockQty());
            if (product.getStockQty() <= product.getReorderLevel()) {
                lowStockCount++;
            }
        }

        metrics.put("pendingOrders", pendingOrders);
        metrics.put("completedOrders", completedOrders);
        metrics.put("cancelledOrders", cancelledOrders);
        metrics.put("dailyRevenue", dailyRevenue);
        metrics.put("weeklyRevenue", weeklyRevenue);
        metrics.put("monthlyRevenue", monthlyRevenue);
        metrics.put("averageRating", avgRating);
        metrics.put("topSellingProducts", topSelling);
        metrics.put("totalStockValue", totalStockValue);
        metrics.put("lowStockCount", lowStockCount);

        return metrics;
    }
}
