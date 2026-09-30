package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.FavoriteItem;
import com.supermarket.supermarket_ordering_system.repository.FavoriteItemRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * FavoriteItemController manages customer wishlist/favorites items (UC-03).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation, Constructor Injection, Object Instantiation.
 * - Procedural Basics: if/else checks, type conversions.
 * - Collections: List<FavoriteItem>, HashMap<String, Object>.
 */
// @RestController: Spring REST controller returning JSON
@RestController
// @RequestMapping: Base route for customer favorites
@RequestMapping("/api/favorites")
// @CrossOrigin: Enables cross-origin calls from browser frontend
@CrossOrigin("*")
public class FavoriteItemController {

    private final FavoriteItemRepository favoriteItemRepository;

    /**
     * Parameterized Constructor for dependency injection.
     */
    public FavoriteItemController(FavoriteItemRepository favoriteItemRepository) {
        this.favoriteItemRepository = favoriteItemRepository;
    }

    /**
     * [READ OPERATION]
     * GET /api/favorites/{email}
     * Returns all favorite items for a customer ordered newest first.
     */
    @GetMapping("/{email}")
    public ResponseEntity<List<FavoriteItem>> getFavorites(@PathVariable String email) {
        List<FavoriteItem> favorites = favoriteItemRepository.findByCustomerEmailOrderByAddedAtDesc(email);
        return ResponseEntity.ok(favorites);
    }

    /**
     * [CREATE OPERATION]
     * POST /api/favorites
     * Adds a product to customer's favorites list. Rejects duplicates with 409 Conflict.
     */
    @PostMapping
    public ResponseEntity<?> addFavorite(@RequestBody Map<String, Object> body) {
        String customerEmail = (String) body.get("customerEmail");
        Long productId = Long.valueOf(body.get("productId").toString());
        String productName = (String) body.get("productName");
        String productCategory = (String) body.get("productCategory");
        double productPrice = Double.parseDouble(body.get("productPrice").toString());

        // Check if item already exists in customer's favorites
        if (favoriteItemRepository.existsByCustomerEmailAndProductId(customerEmail, productId)) {
            Map<String, String> conflictResponse = new HashMap<>();
            conflictResponse.put("message", "Product is already in favorites");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(conflictResponse);
        }

        // Instantiate and populate entity object
        FavoriteItem item = new FavoriteItem();
        item.setCustomerEmail(customerEmail);
        item.setProductId(productId);
        item.setProductName(productName);
        item.setProductCategory(productCategory);
        item.setProductPrice(productPrice);
        item.setAddedAt(LocalDateTime.now());

        FavoriteItem saved = favoriteItemRepository.save(item);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    /**
     * [DELETE OPERATION]
     * DELETE /api/favorites/{email}/{productId}
     * Removes a product from customer's favorites list.
     */
    @DeleteMapping("/{email}/{productId}")
    public ResponseEntity<?> removeFavorite(@PathVariable String email, @PathVariable Long productId) {
        if (!favoriteItemRepository.existsByCustomerEmailAndProductId(email, productId)) {
            return ResponseEntity.notFound().build();
        }
        favoriteItemRepository.deleteByCustomerEmailAndProductId(email, productId);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Removed from favorites");
        return ResponseEntity.ok(response);
    }

    /**
     * [READ OPERATION]
     * GET /api/favorites/{email}/check/{productId}
     * Checks if a specific product is favorited by the customer.
     */
    @GetMapping("/{email}/check/{productId}")
    public ResponseEntity<Map<String, Boolean>> checkFavorite(
            @PathVariable String email,
            @PathVariable Long productId) {
        boolean isFavorite = favoriteItemRepository.existsByCustomerEmailAndProductId(email, productId);
        Map<String, Boolean> result = new HashMap<>();
        result.put("isFavorite", isFavorite);
        return ResponseEntity.ok(result);
    }
}
