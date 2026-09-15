package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.CartItem;
import com.supermarket.supermarket_ordering_system.model.Customer;
import com.supermarket.supermarket_ordering_system.model.Order;
import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import com.supermarket.supermarket_ordering_system.repository.CartItemRepository;
import com.supermarket.supermarket_ordering_system.repository.OrderRepository;
import com.supermarket.supermarket_ordering_system.repository.CustomerRepository;
import com.supermarket.supermarket_ordering_system.repository.ProductInventoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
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
    private OrderRepository orderRepository;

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

    // UPDATE item quantity
    @PutMapping("/update/{itemId}")
    public ResponseEntity<?> updateQuantity(@PathVariable Long itemId, @RequestBody Map<String, Integer> requestData) {
        int quantity = requestData.get("quantity");
        CartItem item = cartItemRepository.findById(itemId).orElse(null);
        if (item == null) return ResponseEntity.badRequest().body("Item not found");
        
        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            if (item.getProduct().getStockQty() < quantity) {
                return ResponseEntity.badRequest().body("Insufficient stock");
            }
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
        return ResponseEntity.ok("Quantity updated");
    }

    // REMOVE item from cart
    @DeleteMapping("/remove/{itemId}")
    public ResponseEntity<?> removeItem(@PathVariable Long itemId) {
        cartItemRepository.deleteById(itemId);
        return ResponseEntity.ok("Item removed");
    }

    // CHECKOUT process
    @PostMapping("/checkout")
    @Transactional
    public ResponseEntity<?> checkout(
            @RequestParam("customerEmail") String customerEmail,
            @RequestParam("deliveryType") String deliveryType,
            @RequestParam(value = "address", required = false) String address,
            @RequestParam(value = "receipt", required = false) MultipartFile receipt) {

        Customer customer = customerRepository.findByEmail(customerEmail);
        if (customer == null) return ResponseEntity.badRequest().body("Customer not found");

        List<CartItem> cartItems = cartItemRepository.findByCustomer(customer);
        if (cartItems.isEmpty()) return ResponseEntity.badRequest().body("Cart is empty");

        double totalAmount = 0;
        for (CartItem item : cartItems) {
            ProductInventory product = item.getProduct();
            if (product.getStockQty() < item.getQuantity()) {
                return ResponseEntity.badRequest().body("Product " + product.getName() + " is out of stock.");
            }
            totalAmount += product.getPrice() * item.getQuantity();
            // Decrease stock automatically per UC-02 requirement if desired, but this is UC-04
            // Let's deduct stock to be safe
            product.setStockQty(product.getStockQty() - item.getQuantity());
            productInventoryRepository.save(product);
        }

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
            } catch (IOException e) {
                return ResponseEntity.status(500).body("File upload failed");
            }
        }

        Order order = new Order(customer, totalAmount, deliveryType, address, receiptFileName);
        orderRepository.save(order);

        // Clear cart after successful checkout
        cartItemRepository.deleteByCustomer(customer);

        return ResponseEntity.ok("Order placed successfully with ID: " + order.getId());
    }
}
