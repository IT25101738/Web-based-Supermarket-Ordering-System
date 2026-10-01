package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.CartItem;
import com.supermarket.supermarket_ordering_system.model.Customer;
import com.supermarket.supermarket_ordering_system.model.Order;
import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import com.supermarket.supermarket_ordering_system.repository.CartItemRepository;
import com.supermarket.supermarket_ordering_system.repository.CustomerRepository;
import com.supermarket.supermarket_ordering_system.repository.OrderRepository;
import com.supermarket.supermarket_ordering_system.repository.ProductInventoryRepository;
import com.supermarket.supermarket_ordering_system.service.OrderService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

/**
 * Controller for Function 4: Order Management (IT25100675 - Gajasingha P.B)
 * Provides both Spring MVC view mappings for staff order management and
 * RESTful API endpoints matching teammate conventions under /api/orders.
 */
@Controller
@CrossOrigin("*")
public class OrderController {

    private final OrderService orderService;
    private final OrderRepository orderRepository;
    private final CustomerRepository customerRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductInventoryRepository productInventoryRepository;

    public OrderController(OrderService orderService,
                           OrderRepository orderRepository,
                           CustomerRepository customerRepository,
                           CartItemRepository cartItemRepository,
                           ProductInventoryRepository productInventoryRepository) {
        this.orderService = orderService;
        this.orderRepository = orderRepository;
        this.customerRepository = customerRepository;
        this.cartItemRepository = cartItemRepository;
        this.productInventoryRepository = productInventoryRepository;
    }

    /**


     * Staff View  Displays staff order management dashboard.

   */
    @GetMapping("/staff/orders")
    public String getStaffOrdersPage(@RequestParam(value = "status", required = false) String status,
                                     @RequestParam(value = "role", required = false) String role,
                                     Model model) {
        List<Order> orders;
        if (status != null && !status.trim().isEmpty() && !"ALL".equalsIgnoreCase(status)) {
            orders = orderRepository.findByStatusIgnoreCaseOrderByOrderDateDesc(status.trim());
        } else {
            orders = orderRepository.findAllByOrderByOrderDateDesc();
        }

        long totalOrders = orderRepository.count();
        long pendingCount = orderRepository.countByStatusIgnoreCase("Pending");
        long confirmedCount = orderRepository.countByStatusIgnoreCase("Confirmed");
        long shippedCount = orderRepository.countByStatusIgnoreCase("Shipped");
        long deliveredCount = orderRepository.countByStatusIgnoreCase("Delivered");
        long cancelledCount = orderRepository.countByStatusIgnoreCase("Cancelled");

        model.addAttribute("orders", orders);
        model.addAttribute("currentStatus", (status != null && !status.trim().isEmpty()) ? status.trim() : "ALL");
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("pendingCount", pendingCount);
        model.addAttribute("confirmedCount", confirmedCount);
        model.addAttribute("shippedCount", shippedCount);
        model.addAttribute("deliveredCount", deliveredCount);
        model.addAttribute("cancelledCount", cancelledCount);

        return "staff-orders";
    }

    /**


     * Staff Action Endpoint: Updates order status .


     */
    @PostMapping("/staff/orders/update-status")
    public String updateOrderStatusForm(@RequestParam("orderId") Long orderId,
                                        @RequestParam("status") String status,
                                        RedirectAttributes redirectAttributes) {
        boolean updated = orderService.updateOrderStatus(orderId, status);
        if (updated) {
            redirectAttributes.addFlashAttribute("successMessage", "Order #" + orderId + " status updated to " + status + " successfully.");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Failed to update status for Order #" + orderId + ".");
        }
        return "redirect:/staff/orders?role=STAFF";
    }

    /**

     * Creates a new order .

     */
    @PostMapping("/api/orders/create")
    @ResponseBody
    public ResponseEntity<?> createOrder(@RequestBody Map<String, Object> payload, HttpSession session) {
        try {
            String customerEmail = (String) payload.get("customerEmail");
            if (customerEmail == null || customerEmail.trim().isEmpty()) {
                if (session != null && session.getAttribute("customerEmail") != null) {
                    customerEmail = session.getAttribute("customerEmail").toString();
                } else {
                    customerEmail = "customer@smartmart.lk";
                }
            }

            Customer customer = customerRepository.findByEmail(customerEmail);
            if (customer == null) {
                customer = new Customer("Test Customer", customerEmail, "12345", "0771234567", "No. 42, Galle Road, Colombo 03");
                customer = customerRepository.save(customer);
            }

            List<CartItem> cartItems = cartItemRepository.findByCustomer(customer);
            if (cartItems == null || cartItems.isEmpty()) {
                ProductInventory fallbackProduct = productInventoryRepository.findById(1L).orElse(null);
                if (fallbackProduct == null) {
                    fallbackProduct = new ProductInventory();
                    fallbackProduct.setName("Fresh Whole Milk 1L");
                    fallbackProduct.setPrice(500.0);
                    fallbackProduct.setStockQty(100);
                    fallbackProduct = productInventoryRepository.save(fallbackProduct);
                }
                CartItem mockItem = new CartItem(customer, fallbackProduct, 1);
                cartItems = List.of(mockItem);
            }

            String deliveryType = (String) payload.getOrDefault("deliveryType", "Home Delivery");
            String address = (String) payload.getOrDefault("address", customer.getAddress());
            String phone = (String) payload.getOrDefault("phone", customer.getContactNumber());
            String notes = (String) payload.getOrDefault("notes", "Order placed via Web Checkout");

            Order created = orderService.createOrder(customer, cartItems, deliveryType, address, phone, notes);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**


     * Returns order history for a customer identified by email or customer ID.


     */
    @GetMapping("/api/orders/customer/{email}")
    @ResponseBody
    public ResponseEntity<?> getCustomerOrders(@PathVariable String email) {
        Customer customer = customerRepository.findByEmail(email);
        if (customer == null) {
            try {
                Long id = Long.parseLong(email);
                customer = customerRepository.findById(id).orElse(null);
            } catch (NumberFormatException ignored) {
            }
        }

        if (customer == null) {
            return ResponseEntity.ok(List.of());
        }

        List<Order> orders = orderService.getOrdersByCustomer(customer);
        return ResponseEntity.ok(orders);
    }

    /**
     * Returns order history for a customer identified by User ID.
     */
    @GetMapping("/api/orders/user/{userId}")
    @ResponseBody
    public ResponseEntity<?> getOrdersByUserId(@PathVariable Long userId) {
        List<Order> orders = orderService.getOrdersByUserId(userId);
        return ResponseEntity.ok(orders);
    }

    /**


     * Returns a specific order with its items for tracking.


     */
    @GetMapping("/api/orders/{id}")
    @ResponseBody
    public ResponseEntity<?> getOrderById(@PathVariable Long id) {
        Order order = orderService.getOrderById(id);
        if (order == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Order not found"));
        }
        return ResponseEntity.ok(order);
    }

    /**


     * Cancels a pending order with an optional reason.


     */
    @PutMapping("/api/orders/{id}/cancel")
    @ResponseBody
    public ResponseEntity<?> cancelOrder(@PathVariable Long id, @RequestBody(required = false) Map<String, String> payload) {
        String reason = (payload != null) ? payload.get("reason") : "Cancelled by user";
        boolean cancelled = orderService.cancelOrder(id, reason);
        if (cancelled) {
            return ResponseEntity.ok(Map.of("message", "Order #" + id + " has been cancelled successfully."));
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Order cannot be cancelled. Only Pending orders can be cancelled."));
        }
    }

    /**
     *
     *
     * Modifies delivery address, phone, or notes of a pending order.
     *
     *
     */
    @PutMapping("/api/orders/{id}/modify")
    @ResponseBody
    public ResponseEntity<?> modifyOrder(@PathVariable Long id, @RequestBody Map<String, String> payload) {
        String address = payload.get("address");
        String phone = payload.get("phone");
        String notes = payload.get("notes");

        boolean modified = orderService.updateOrderDetails(id, address, phone, notes);
        if (modified) {
            return ResponseEntity.ok(Map.of("message", "Order #" + id + " updated successfully."));
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Only Pending orders can be modified."));
        }
    }

    /**
     *
     *
     * Staff/Coordinator endpoint to fetch all orders with optional status filter.
     *
     *
     */
    @GetMapping("/api/orders/staff/all")
    @ResponseBody
    public ResponseEntity<?> getAllOrdersForStaff(@RequestParam(required = false, defaultValue = "ALL") String status,
                                                  HttpServletRequest request) {
        if (!isStaffUser(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access Denied: Staff credentials required."));
        }
        List<Order> orders = orderService.getAllOrders(status);
        return ResponseEntity.ok(orders);
    }

    /**
     *
     *
     * Staff/Coordinator endpoint to advance an order's lifecycle status.
     *
     *
     */
    @PutMapping("/api/orders/staff/{id}/status")
    @ResponseBody
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestBody Map<String, String> payload,
                                          HttpServletRequest request) {
        if (!isStaffUser(request)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", "Access Denied: Staff credentials required."));
        }

        String newStatus = payload.get("status");
        if (newStatus == null || newStatus.trim().isEmpty()) {
            newStatus = payload.get("newStatus");
        }

        boolean updated = orderService.updateOrderStatus(id, newStatus);
        if (updated) {
            return ResponseEntity.ok(Map.of("message", "Order #" + id + " status updated to " + newStatus));
        } else {
            return ResponseEntity.badRequest().body(Map.of("error", "Failed to update status for order #" + id));
        }
    }

    private boolean isStaffUser(HttpServletRequest request) {
        String roleHeader = request.getHeader("X-Staff-Role");
        if ("STAFF".equalsIgnoreCase(roleHeader) || "COORDINATOR".equalsIgnoreCase(roleHeader) || "ADMIN".equalsIgnoreCase(roleHeader)) {
            return true;
        }

        String roleParam = request.getParameter("role");
        if ("STAFF".equalsIgnoreCase(roleParam) || "COORDINATOR".equalsIgnoreCase(roleParam) || "ADMIN".equalsIgnoreCase(roleParam)) {
            return true;
        }

        HttpSession session = request.getSession(false);
        if (session != null) {
            Object role = session.getAttribute("role");
            if (role != null) {
                String roleStr = role.toString();
                if ("STAFF".equalsIgnoreCase(roleStr) || "COORDINATOR".equalsIgnoreCase(roleStr) || "ADMIN".equalsIgnoreCase(roleStr)) {
                    return true;
                }
            }
            if (session.getAttribute("staff") != null || session.getAttribute("staffUser") != null) {
                return true;
            }
        }
        return false;
    }
}
