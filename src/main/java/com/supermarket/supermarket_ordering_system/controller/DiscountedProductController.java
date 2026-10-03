package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.DiscountedProduct;
import com.supermarket.supermarket_ordering_system.repository.DiscountedProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * DiscountedProductController manages promotional discounts and special sales offers.
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation, Constructor Injection, Object Manipulation.
 * - Procedural Basics: Arithmetic calculations, if/else conditions.
 * - Collections: List<DiscountedProduct>.
 */
// @RestController: Spring REST Controller that serializes responses to JSON
@RestController
// @RequestMapping: Base route for discount operations
@RequestMapping("/api/discounts")
// @CrossOrigin: Enables cross-origin HTTP calls from web browsers
@CrossOrigin("*")
public class DiscountedProductController {

    private final DiscountedProductRepository discountRepo;

    /**
     * Parameterized Constructor for dependency injection.
     */
    public DiscountedProductController(DiscountedProductRepository discountRepo) {
        this.discountRepo = discountRepo;
    }

    /**
     * Helper Method: Computes discounted price rounded to 2 decimal places.
     */
    private double calculateDiscountedPrice(double originalPrice, double discountPercentage) {
        double discounted = originalPrice * (1.0 - (discountPercentage / 100.0));
        return Math.round(discounted * 100.0) / 100.0;
    }

    /**
     * [READ OPERATION]
     * GET /api/discounts
     * Returns all configured discounts ordered by validity date (Staff view).
     */
    @GetMapping
    public List<DiscountedProduct> getAllDiscounts() {
        return discountRepo.findAllByOrderByValidUntilAsc();
    }

    /**
     * [READ OPERATION]
     * GET /api/discounts/active
     * Returns all active discounts.
     */
    @GetMapping("/active")
    public List<DiscountedProduct> getActiveDiscounts() {
        return discountRepo.findByIsActiveTrue();
    }

    /**
     * [READ OPERATION]
     * GET /api/discounts/current
     * Returns discounts that are currently active and within valid calendar dates.
     */
    @GetMapping("/current")
    public List<DiscountedProduct> getCurrentDiscounts() {
        return discountRepo.findCurrentlyActive(LocalDate.now());
    }

    /**
     * [CREATE OPERATION]
     * POST /api/discounts
     * Creates a new product discount and calculates the final promotional price.
     */
    @PostMapping
    public ResponseEntity<DiscountedProduct> createDiscount(@RequestBody DiscountedProduct product) {
        double discountedPrice = calculateDiscountedPrice(product.getOriginalPrice(), product.getDiscountPercentage());
        product.setDiscountedPrice(discountedPrice);
        DiscountedProduct saved = discountRepo.save(product);
        return ResponseEntity.ok(saved);
    }

    /**
     * [UPDATE OPERATION]
     * PUT /api/discounts/{id}
     * Updates promotional terms, percentages, and dates for an existing discount.
     */
    @PutMapping("/{id}")
    public ResponseEntity<DiscountedProduct> updateDiscount(
            @PathVariable Long id,
            @RequestBody DiscountedProduct updated) {
        Optional<DiscountedProduct> opt = discountRepo.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }

        DiscountedProduct existing = opt.get();
        existing.setName(updated.getName());
        existing.setCategory(updated.getCategory());
        existing.setDescription(updated.getDescription());
        existing.setOriginalPrice(updated.getOriginalPrice());
        existing.setDiscountPercentage(updated.getDiscountPercentage());
        existing.setValidUntil(updated.getValidUntil());
        existing.setStartDate(updated.getStartDate());
        existing.setProductId(updated.getProductId());
        existing.setImageEmoji(updated.getImageEmoji());
        existing.setImageUrl(updated.getImageUrl());

        double discountedPrice = calculateDiscountedPrice(updated.getOriginalPrice(), updated.getDiscountPercentage());
        existing.setDiscountedPrice(discountedPrice);

        DiscountedProduct saved = discountRepo.save(existing);
        return ResponseEntity.ok(saved);
    }

    /**
     * [DELETE OPERATION]
     * DELETE /api/discounts/{id}
     * Deletes a discount record by ID.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDiscount(@PathVariable Long id) {
        if (!discountRepo.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        discountRepo.deleteById(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * [UPDATE OPERATION]
     * PATCH /api/discounts/{id}/toggle
     * Toggles whether a discount is currently active or disabled.
     */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<DiscountedProduct> toggleActive(@PathVariable Long id) {
        Optional<DiscountedProduct> opt = discountRepo.findById(id);
        if (!opt.isPresent()) {
            return ResponseEntity.notFound().build();
        }
        DiscountedProduct d = opt.get();
        d.setActive(!d.isActive());
        DiscountedProduct saved = discountRepo.save(d);
        return ResponseEntity.ok(saved);
    }
}
