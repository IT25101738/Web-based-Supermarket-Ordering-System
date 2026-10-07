package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.CartItem;
import com.supermarket.supermarket_ordering_system.model.Customer;
import com.supermarket.supermarket_ordering_system.model.Notification;
import com.supermarket.supermarket_ordering_system.model.Order;
import com.supermarket.supermarket_ordering_system.model.OrderItem;
import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import com.supermarket.supermarket_ordering_system.repository.CartItemRepository;
import com.supermarket.supermarket_ordering_system.repository.CustomerRepository;
import com.supermarket.supermarket_ordering_system.repository.NotificationRepository;
import com.supermarket.supermarket_ordering_system.repository.OrderRepository;
import com.supermarket.supermarket_ordering_system.repository.ProductInventoryRepository;
import com.supermarket.supermarket_ordering_system.pattern.payment.PaymentStrategy;
import com.supermarket.supermarket_ordering_system.pattern.payment.PaymentStrategyFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import com.supermarket.supermarket_ordering_system.model.DiscountedProduct;
import com.supermarket.supermarket_ordering_system.repository.DiscountedProductRepository;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * ShoppingCartController manages customer shopping cart and checkout placement (UC-04).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation, Constructor Injection, Object Relationships (CartItem has Product and Customer).
 * - Design Patterns: Strategy Pattern (PaymentStrategy) + Factory Pattern (PaymentStrategyFactory).
 * - Procedural Basics: enhanced for-loops, if/else validations, arithmetic accumulation.
 * - Transactions: @Transactional ensures complete checkout consistency.
 * - Collections: List<CartItem>.
 */
// @CrossOrigin: Enables web browser client interaction across domains
@CrossOrigin("*")
// @RestController: Spring REST controller returning JSON/text responses
@RestController
// @RequestMapping: Base route for shopping cart endpoints
@RequestMapping("/api/cart")
public class ShoppingCartController {

    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductInventoryRepository productInventoryRepository;
    private final OrderRepository orderRepository;
    private final NotificationRepository notificationRepository;
    private final PaymentStrategyFactory paymentStrategyFactory;
    private final DiscountedProductRepository discountedProductRepository;

    private static final String UPLOAD_DIR = "uploads/receipts/";

    /**
     * Parameterized Constructor for dependency injection.
     */
    public ShoppingCartController(CartItemRepository cartItemRepository,
                                  CustomerRepository customerRepository,
                                  ProductInventoryRepository productInventoryRepository,
                                  OrderRepository orderRepository,
                                  NotificationRepository notificationRepository,
                                  PaymentStrategyFactory paymentStrategyFactory,
                                  DiscountedProductRepository discountedProductRepository) {
        this.cartItemRepository = cartItemRepository;
        this.customerRepository = customerRepository;
        this.productInventoryRepository = productInventoryRepository;
        this.orderRepository = orderRepository;
        this.notificationRepository = notificationRepository;
        this.paymentStrategyFactory = paymentStrategyFactory;
        this.discountedProductRepository = discountedProductRepository;
    }

    /**
     * [CREATE / UPDATE OPERATION]
     * POST /api/cart/add
     * Adds an item to the customer's cart or increments its quantity if already present.
     */
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Object> requestData) {
        String customerEmail = (String) requestData.get("customerEmail");
        Long productId = Long.valueOf(requestData.get("productId").toString());
        int quantity = Integer.parseInt(requestData.get("quantity").toString());

        Customer customer = customerRepository.findByEmail(customerEmail);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Customer not found");
        }

        // Standard Optional handling replacing .orElse(null)
        Optional<ProductInventory> optionalProduct = productInventoryRepository.findById(productId);
        if (!optionalProduct.isPresent()) {
            return ResponseEntity.badRequest().body("Product not found");
        }
        ProductInventory product = optionalProduct.get();

        if (product.getStockQty() < quantity) {
            return ResponseEntity.badRequest().body("Insufficient stock");
        }

        CartItem existingItem = cartItemRepository.findByCustomerAndProductId(customer, productId);
        if (existingItem != null) {
            existingItem.setQuantity(existingItem.getQuantity() + quantity);
            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = new CartItem(customer, product, quantity);
            cartItemRepository.save(newItem);
        }
        syncReservedQty(product);

        return ResponseEntity.ok("Item added to cart");
    }

    /**
     * [READ OPERATION]
     * GET /api/cart/{email}
     * Returns all cart items belonging to the customer.
     */
    @GetMapping("/{email}")
    public ResponseEntity<?> viewCart(@PathVariable String email) {
        Customer customer = customerRepository.findByEmail(email);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Customer not found");
        }

        List<CartItem> cartItems = cartItemRepository.findByCustomer(customer);
        return ResponseEntity.ok(cartItems);
    }

    /**
     * [UPDATE OPERATION]
     * PUT /api/cart/update/{itemId}
     * Updates the quantity of a cart item or removes it if quantity is 0.
     */
    @PutMapping("/update/{itemId}")
    public ResponseEntity<?> updateQuantity(@PathVariable Long itemId, @RequestBody Map<String, Integer> requestData) {
        int quantity = requestData.get("quantity");

        Optional<CartItem> optionalItem = cartItemRepository.findById(itemId);
        if (!optionalItem.isPresent()) {
            return ResponseEntity.badRequest().body("Item not found");
        }
        CartItem item = optionalItem.get();
        ProductInventory product = item.getProduct();

        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            if (item.getProduct().getStockQty() < quantity) {
                return ResponseEntity.badRequest().body("Insufficient stock");
            }
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
        syncReservedQty(product);
        return ResponseEntity.ok("Quantity updated");
    }

    /**
     * [DELETE OPERATION]
     * DELETE /api/cart/remove/{itemId}
     * Removes an item from the customer's cart.
     */
    @DeleteMapping("/remove/{itemId}")
    public ResponseEntity<?> removeItem(@PathVariable Long itemId) {
        Optional<CartItem> optionalItem = cartItemRepository.findById(itemId);
        if (optionalItem.isPresent()) {
            CartItem item = optionalItem.get();
            ProductInventory product = item.getProduct();
            cartItemRepository.delete(item);
            syncReservedQty(product);
        }
        return ResponseEntity.ok("Item removed");
    }

    private void syncReservedQty(ProductInventory product) {
        if (product == null || product.getId() == null) return;
        List<CartItem> allItems = cartItemRepository.findAll();
        int totalReserved = 0;
        for (CartItem ci : allItems) {
            if (ci.getProduct() != null && product.getId().equals(ci.getProduct().getId())) {
                totalReserved += ci.getQuantity();
            }
        }
        product.setReservedQty(totalReserved);
        productInventoryRepository.save(product);
    }

    /**
     * [CREATE OPERATION]
     * POST /api/cart/checkout
     * Validates stock, calculates order total, saves receipt file if provided, creates an Order record,
     * deducts physical stock, and empties the shopping cart within a database transaction.
     */
    // @Transactional: Ensures all database writes succeed together, or roll back if any error occurs
    @PostMapping("/checkout")
    @Transactional
    public ResponseEntity<?> checkout(
            @RequestParam("customerEmail") String customerEmail,
            @RequestParam("deliveryType") String deliveryType,
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "paymentMethod", required = false) String paymentMethod,
            @RequestParam(value = "receipt", required = false) MultipartFile receipt) {

        Customer customer = customerRepository.findByEmail(customerEmail);
        if (customer == null) {
            return ResponseEntity.badRequest().body("Customer not found");
        }

        List<CartItem> cartItems = cartItemRepository.findByCustomer(customer);
        if (cartItems.isEmpty()) {
            return ResponseEntity.badRequest().body("Cart is empty");
        }

        List<DiscountedProduct> activeDeals = discountedProductRepository.findCurrentlyActive(LocalDate.now());
        Map<Long, Double> discountPriceMap = new HashMap<>();
        for (DiscountedProduct dp : activeDeals) {
            if (dp.getProductId() != null && dp.getDiscountedPrice() > 0) {
                discountPriceMap.put(dp.getProductId(), dp.getDiscountedPrice());
            }
        }

        double totalAmount = 0.0;
        // Procedural loop: Verify stock and calculate total amount
        for (CartItem item : cartItems) {
            ProductInventory product = item.getProduct();
            if (product.getStockQty() < item.getQuantity()) {
                return ResponseEntity.badRequest().body("Product " + product.getName() + " is out of stock.");
            }
            double effectivePrice = discountPriceMap.getOrDefault(product.getId(), product.getPrice());
            totalAmount = totalAmount + (effectivePrice * item.getQuantity());
            // Deduct stock quantity and release reserved quantity
            product.setStockQty(product.getStockQty() - item.getQuantity());
            product.setReservedQty(Math.max(0, product.getReservedQty() - item.getQuantity()));
            productInventoryRepository.save(product);
        }

        // Add standard home delivery fee (LKR 300.00) or LKR 0.00 for Store Pickup
        double deliveryFee = "home".equalsIgnoreCase(deliveryType) ? 300.0 : 0.0;
        totalAmount += deliveryFee;

        String receiptFileName = null;
        if (receipt != null && !receipt.isEmpty()) {
            try {
                Path uploadPath = Paths.get(UPLOAD_DIR).toAbsolutePath();
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                String safeName = receipt.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
                receiptFileName = System.currentTimeMillis() + "_" + safeName;
                File destinationFile = uploadPath.resolve(receiptFileName).toFile();
                receipt.transferTo(destinationFile);
            } catch (IOException e) {
                return ResponseEntity.status(500).body("File upload failed: " + e.getMessage());
            }
        }

        // =========================================================================
        // [DESIGN PATTERNS APPLIED: FACTORY PATTERN + STRATEGY PATTERN]
        // =========================================================================
        // 1. Determine method: use submitted parameter or auto-detect from order context
        String chosenMethod = paymentMethod;
        if (chosenMethod == null || chosenMethod.trim().isEmpty()) {
            if (receiptFileName != null) {
                chosenMethod = "Bank Transfer";
            } else if ("home".equalsIgnoreCase(deliveryType)) {
                chosenMethod = "Cash on Delivery";
            } else {
                chosenMethod = "Pay at Store Counter";
            }
        }

        // 2. Factory Pattern (Creational): Instantiate strategy without hardcoding concrete classes
        PaymentStrategy strategy = paymentStrategyFactory.getPaymentStrategy(chosenMethod);

        // 3. Strategy Pattern (Behavioral): Polymorphically execute payment verification algorithm
        boolean paymentSuccess = strategy.processPayment(totalAmount, receiptFileName);
        if (!paymentSuccess) {
            return ResponseEntity.badRequest().body("Payment processing failed for " + strategy.getPaymentMethodName());
        }

        Order order = new Order(customer, totalAmount, deliveryType, address, receiptFileName);
        order.setPaymentMethod(strategy.getPaymentMethodName());
        order.setCustomerPhone(customer.getContactNumber());
        if (address != null && !address.trim().isEmpty()) {
            order.setAddress(address.trim());
        } else if (customer.getAddress() != null) {
            order.setAddress(customer.getAddress().trim());
        }

        StringBuilder summaryBuilder = new StringBuilder();
        for (CartItem item : cartItems) {
            ProductInventory product = item.getProduct();
            double effectivePrice = discountPriceMap.getOrDefault(product.getId(), product.getPrice());
            OrderItem oi = new OrderItem(
                order,
                product.getId(),
                product.getName(),
                product.getCategory(),
                item.getQuantity(),
                effectivePrice,
                effectivePrice * item.getQuantity(),
                product.getImageUrl()
            );
            order.getOrderItems().add(oi);

            if (summaryBuilder.length() > 0) summaryBuilder.append(", ");
            summaryBuilder.append(product.getName()).append(" (x").append(item.getQuantity()).append(")");
        }
        order.setItemsSummary(summaryBuilder.toString());
        orderRepository.save(order);

        // Empty the cart after successful checkout
        cartItemRepository.deleteByCustomer(customer);

        // [CREATE] Automatically create notification for customer upon order placement
        if (customer.getEmail() != null) {
            String title = "Order #" + order.getId() + " Placed";
            String message = "Your order #" + order.getId() + " has been placed successfully for LKR " + String.format("%.2f", totalAmount) + ". Current status: Pending.";
            Notification notification = new Notification(customer.getEmail(), title, message);
            notificationRepository.save(notification);
        }

        return ResponseEntity.ok("Order placed successfully with ID: " + order.getId());
    }
}
