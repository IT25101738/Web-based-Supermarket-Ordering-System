package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.Customer;
import com.supermarket.supermarket_ordering_system.model.Notification;
import com.supermarket.supermarket_ordering_system.model.Order;
import com.supermarket.supermarket_ordering_system.model.OrderItem;
import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import com.supermarket.supermarket_ordering_system.repository.CustomerRepository;
import com.supermarket.supermarket_ordering_system.repository.NotificationRepository;
import com.supermarket.supermarket_ordering_system.repository.OrderRepository;
import com.supermarket.supermarket_ordering_system.repository.ProductInventoryRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * OrderController handles order tracking, status updates, and staff order management.
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation, Constructor Injection (Aggregation).
 * - Procedural Basics: if/else, standard for loops, enhanced for loops.
 * - Basic Algorithms: Procedural bubble sort for descending date ordering.
 * - Collections: ArrayList and String arrays.
 */
// @RestController: Identifies this class as a Spring REST Controller that returns JSON responses
@RestController
// @RequestMapping: Base route for all order-related web requests
@RequestMapping("/api/orders")
// @CrossOrigin: Enables cross-origin requests from frontend HTML clients
@CrossOrigin("*")
public class OrderController {

    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final NotificationRepository notificationRepository;
    private final ProductInventoryRepository productInventoryRepository;

    /**
     * Parameterized Constructor.
     * Demonstrates Constructor Injection without using field injection (@Autowired).
     */
    public OrderController(OrderRepository orderRepository,
                           CustomerRepository customerRepository,
                           NotificationRepository notificationRepository,
                           ProductInventoryRepository productInventoryRepository) {
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.notificationRepository = notificationRepository;
        this.productInventoryRepository = productInventoryRepository;
    }

    /**
     * Helper Method: Sorts a list of orders by orderDate descending (newest first)
     * using standard procedural bubble sort without complex lambdas or comparators.
     */
    private void sortOrdersByDateDescending(List<Order> orders) {
        for (int i = 0; i < orders.size() - 1; i++) {
            for (int j = 0; j < orders.size() - i - 1; j++) {
                Order orderA = orders.get(j);
                Order orderB = orders.get(j + 1);
                if (orderA.getOrderDate() != null && orderB.getOrderDate() != null) {
                    if (orderA.getOrderDate().isBefore(orderB.getOrderDate())) {
                        orders.set(j, orderB);
                        orders.set(j + 1, orderA);
                    }
                }
            }
        }
    }

    /**
     * Helper Method: Validates if a status string is within the allowed list.
     * Uses standard array and loop.
     */
    private boolean isValidStatus(String status) {
        String[] allowedStatuses = new String[] { "Pending", "Packed", "Dispatched", "Delivered", "Cancelled" };
        for (String allowed : allowedStatuses) {
            if (allowed.equals(status)) {
                return true;
            }
        }
        return false;
    }

    /**
     * [READ OPERATION]
     * GET /api/orders/all
     * Returns all customer orders for staff view, sorted newest first.
     */
    @GetMapping("/all")
    public ResponseEntity<List<Order>> getAllOrders() {
        List<Order> orders = orderRepository.findAll();
        sortOrdersByDateDescending(orders);
        return ResponseEntity.ok(orders);
    }

    /**
     * [READ OPERATION]
     * GET /api/orders/customer/{email}
     * Returns all orders placed by a specific customer, sorted newest first.
     */
    @GetMapping("/customer/{email}")
    public ResponseEntity<List<Order>> getOrdersByCustomer(@PathVariable String email) {
        Customer customer = customerRepository.findByEmail(email);
        if (customer == null) {
            return ResponseEntity.notFound().build();
        }
        List<Order> orders = orderRepository.findByCustomer(customer);
        sortOrdersByDateDescending(orders);
        return ResponseEntity.ok(orders);
    }

    /**
     * [READ OPERATION]
     * GET /api/orders/{id}
     * Returns full details and line items for a specific order.
     */
    @GetMapping("/{id}")
    public ResponseEntity<Order> getOrderById(@PathVariable Long id) {
        Optional<Order> orderOpt = orderRepository.findById(id);
        return orderOpt.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    /**
     * [UPDATE OPERATION]
     * PUT /api/orders/{id}/status
     * Updates the status of an existing order (e.g. Pending -> Packed -> Dispatched).
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateOrderStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {

        // Optional handles potential absence of record in database
        Optional<Order> optionalOrder = orderRepository.findById(id);
        if (!optionalOrder.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        Order order = optionalOrder.get();

        // 1. Once an order is Delivered, it is finalized and cannot be changed back
        if ("Delivered".equalsIgnoreCase(order.getStatus())) {
            return ResponseEntity.badRequest().body("Delivered orders are final and cannot be modified.");
        }

        // 2. Once an order is Cancelled, items have been returned and it cannot be modified
        if ("Cancelled".equalsIgnoreCase(order.getStatus())) {
            return ResponseEntity.badRequest().body("Cancelled orders cannot be modified.");
        }

        String newStatus = body.get("status");
        if (newStatus == null || !isValidStatus(newStatus)) {
            return ResponseEntity.badRequest().body("Invalid order status: " + newStatus);
        }

        // 3. When an order is Cancelled, return the ordered items back to product inventory
        if ("Cancelled".equalsIgnoreCase(newStatus)) {
            if (order.getOrderItems() != null && !order.getOrderItems().isEmpty()) {
                for (OrderItem item : order.getOrderItems()) {
                    if (item.getProductId() != null) {
                        Optional<ProductInventory> optionalProduct = productInventoryRepository.findById(item.getProductId());
                        if (optionalProduct.isPresent()) {
                            ProductInventory product = optionalProduct.get();
                            product.setStockQty(product.getStockQty() + item.getQuantity());
                            productInventoryRepository.save(product);
                        }
                    }
                }
            } else if (order.getItemsSummary() != null && !order.getItemsSummary().trim().isEmpty()) {
                // Fallback for older orders without OrderItem rows: e.g. "Product (x2)"
                String[] items = order.getItemsSummary().split(",\\s*");
                for (String itemStr : items) {
                    int lastParen = itemStr.lastIndexOf("(x");
                    if (lastParen != -1 && itemStr.endsWith(")")) {
                        String name = itemStr.substring(0, lastParen).trim();
                        try {
                            int qty = Integer.parseInt(itemStr.substring(lastParen + 2, itemStr.length() - 1).trim());
                            List<ProductInventory> allInv = productInventoryRepository.findAll();
                            for (ProductInventory pi : allInv) {
                                if (pi.getName() != null && pi.getName().equalsIgnoreCase(name)) {
                                    pi.setStockQty(pi.getStockQty() + qty);
                                    productInventoryRepository.save(pi);
                                    break;
                                }
                            }
                        } catch (Exception ignored) {}
                    }
                }
            }
        }

        order.setStatus(newStatus);
        Order savedOrder = orderRepository.save(order);

        // [CREATE] Automatically create in-app notification for the customer when order status updates
        Customer customer = order.getCustomer();
        if (customer != null && customer.getEmail() != null) {
            String title = "Order #" + order.getId() + " - " + newStatus;
            String message = "Your order #" + order.getId() + " status has been updated to: " + newStatus + ".";
            if ("Delivered".equalsIgnoreCase(newStatus)) {
                message = "Great news! Your order #" + order.getId() + " has been successfully delivered. Thank you for shopping with SmartMart!";
            } else if ("Cancelled".equalsIgnoreCase(newStatus)) {
                message = "Notice: Your order #" + order.getId() + " has been cancelled. The ordered items have been returned to store stock.";
            } else if ("Dispatched".equalsIgnoreCase(newStatus)) {
                message = "Your order #" + order.getId() + " has been dispatched and is on its way to you.";
            } else if ("Packed".equalsIgnoreCase(newStatus)) {
                message = "Your order #" + order.getId() + " has been carefully packed and is prepared for delivery/pickup.";
            }
            Notification notification = new Notification(customer.getEmail(), title, message);
            notificationRepository.save(notification);
        }

        return ResponseEntity.ok(savedOrder);
    }

    /**
     * [DELETE OPERATION]
     * DELETE /api/orders/{id}
     * Deletes an order from the database by ID (Staff administrative action).
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        if (!orderRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        orderRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * [READ OPERATION]
     * GET /api/orders/receipt/{fileName}
     * Directly streams and displays the customer's uploaded bank transfer receipt slip.
     */
    @GetMapping("/receipt/{fileName:.+}")
    public ResponseEntity<org.springframework.core.io.Resource> getReceiptFile(@PathVariable String fileName) {
        try {
            java.nio.file.Path filePath = java.nio.file.Paths.get("uploads/receipts").resolve(fileName).normalize().toAbsolutePath();
            org.springframework.core.io.Resource resource = new org.springframework.core.io.UrlResource(filePath.toUri());
            if (resource.exists() && resource.isReadable()) {
                String contentType = java.nio.file.Files.probeContentType(filePath);
                if (contentType == null) contentType = "image/jpeg";
                return ResponseEntity.ok()
                        .contentType(org.springframework.http.MediaType.parseMediaType(contentType))
                        .header(org.springframework.http.HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + resource.getFilename() + "\"")
                        .body(resource);
            }
        } catch (Exception ignored) {}
        return ResponseEntity.notFound().build();
    }
}
