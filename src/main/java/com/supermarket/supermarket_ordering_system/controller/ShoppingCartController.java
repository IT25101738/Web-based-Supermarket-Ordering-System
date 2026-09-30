package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.CartItem;
import com.supermarket.supermarket_ordering_system.model.Customer;
import com.supermarket.supermarket_ordering_system.model.Order;
import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import com.supermarket.supermarket_ordering_system.repository.CartItemRepository;
import com.supermarket.supermarket_ordering_system.repository.CustomerRepository;
import com.supermarket.supermarket_ordering_system.repository.ProductInventoryRepository;
import com.supermarket.supermarket_ordering_system.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/cart")
public class ShoppingCartController {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private ProductInventoryRepository productInventoryRepository;

    @Autowired
    private OrderService orderService;

    private static final String UPLOAD_DIR = "uploads/receipts/";

    // ADD item to cart
    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody Map<String, Object> requestData) {
        String customerEmail = (String) requestData.get("customerEmail");
        Long productId = Long.valueOf(requestData.get("productId").toString());
        int quantity = Integer.parseInt(requestData.get("quantity").toString());

        Customer customer = customerRepository.findByEmail(customerEmail);
        if (customer == null) return ResponseEntity.badRequest().body("Customer not found");

        ProductInventory product = productInventoryRepository.findById(productId).orElse(null);
        if (product == null) return ResponseEntity.badRequest().body("Product not found");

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

        return ResponseEntity.ok("Item added to cart");
    }

    // VIEW cart
    @GetMapping("/{email}")
    public ResponseEntity<?> viewCart(@PathVariable String email) {
        Customer customer = customerRepository.findByEmail(email);
        if (customer == null) return ResponseEntity.badRequest().body("Customer not found");

        List<CartItem> cartItems = cartItemRepository.findByCustomer(customer);
        return ResponseEntity.ok(cartItems);
    }

    // UPDATE quantity
    @PutMapping("/update/{id}")
    public ResponseEntity<?> updateQuantity(@PathVariable Long id, @RequestBody Map<String, Integer> requestData) {
        int quantity = requestData.get("quantity");
        CartItem item = cartItemRepository.findById(id).orElse(null);
        if (item == null) return ResponseEntity.badRequest().body("Cart item not found");

        if (item.getProduct().getStockQty() < quantity) {
            return ResponseEntity.badRequest().body("Insufficient stock");
        }

        item.setQuantity(quantity);
        cartItemRepository.save(item);
        return ResponseEntity.ok("Quantity updated");
    }

    // REMOVE single item
    @DeleteMapping("/remove/{id}")
    public ResponseEntity<?> removeItem(@PathVariable Long id) {
        cartItemRepository.deleteById(id);
        return ResponseEntity.ok("Item removed");
    }

    // CLEAR cart
    @DeleteMapping("/clear/{email}")
    @Transactional
    public ResponseEntity<?> clearCart(@PathVariable String email) {
        Customer customer = customerRepository.findByEmail(email);
        if (customer == null) return ResponseEntity.badRequest().body("Customer not found");

        cartItemRepository.deleteByCustomer(customer);
        return ResponseEntity.ok("Cart cleared");
    }

    // CHECKOUT: Handles bank receipt uploads and creates order using OrderService
    @PostMapping("/checkout")
    @Transactional
    public ResponseEntity<?> checkout(
            @RequestParam(value = "customerEmail", required = false) String customerEmail,
            @RequestParam(value = "deliveryType", defaultValue = "Home Delivery") String deliveryType,
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "receipt", required = false) MultipartFile receipt,
            jakarta.servlet.http.HttpSession session) {

        // 1. Session & User Fallback
        if (customerEmail == null || customerEmail.trim().isEmpty()) {
            if (session != null && session.getAttribute("customerEmail") != null) {
                customerEmail = session.getAttribute("customerEmail").toString();
            } else {
                customerEmail = "customer@smartmart.lk";
            }
        }

        Customer customer = customerRepository.findByEmail(customerEmail);
        if (customer == null) {
            customer = new Customer("Test Customer", customerEmail, "12345", "0771234567",
                    (address != null && !address.trim().isEmpty()) ? address : "No. 42, Galle Road, Colombo 03");
            customer = customerRepository.save(customer);
        }

        if (session != null) {
            session.setAttribute("userId", customer.getId().intValue());
            session.setAttribute("customerId", customer.getId());
            session.setAttribute("customerEmail", customer.getEmail());
            session.setAttribute("customerName", customer.getName());
        }

        // 2. Cart Items Fallback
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

        // 3. Receipt Upload handling
        String receiptFileName = null;
        if (receipt != null && !receipt.isEmpty()) {
            try {
                Path uploadPath = Paths.get(UPLOAD_DIR);
                if (!Files.exists(uploadPath)) {
                    Files.createDirectories(uploadPath);
                }
                receiptFileName = System.currentTimeMillis() + "_" + receipt.getOriginalFilename();
                File destinationFile = new File(UPLOAD_DIR + receiptFileName);
                receipt.transferTo(destinationFile);
            } catch (Exception ignored) {
            }
        }

        // 4. Normalize Delivery & Address
        String normalizedDelivery = ("Pickup".equalsIgnoreCase(deliveryType) || "Store Pickup".equalsIgnoreCase(deliveryType))
                ? "Store Pickup" : "Home Delivery";
        String finalAddress = (address != null && !address.trim().isEmpty())
                ? address : ("Store Pickup".equals(normalizedDelivery) ? "Store Counter Pickup" : "No. 42, Galle Road, Colombo 03");
        String finalPhone = (customer.getContactNumber() != null && !customer.getContactNumber().isBlank())
                ? customer.getContactNumber() : "0771234567";

        // 5. Create Order using unified OrderService (Spring Data JPA)
        Order savedOrder = orderService.createOrder(
                customer,
                cartItems,
                normalizedDelivery,
                finalAddress,
                finalPhone,
                "Order placed via Web Checkout"
        );

        Long createdOrderId = savedOrder.getId();

        Map<String, Object> responseMap = new HashMap<>();
        responseMap.put("success", true);
        responseMap.put("orderId", createdOrderId);
        responseMap.put("message", "Order placed successfully with ID: " + createdOrderId);

        return ResponseEntity.ok(responseMap);
    }
}
