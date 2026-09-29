package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import com.supermarket.supermarket_ordering_system.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * InventoryController manages inventory catalog endpoints and stock level adjustments.
 * Concepts Demonstrated:
 * - OOP: Layered architecture (Controller delegates to Service), Encapsulation.
 * - Procedural Basics: try-catch blocks, type parsing (Integer.parseInt).
 * - Collections: List<ProductInventory>, HashMap<String, String>.
 * - File I/O: java.nio.file.Path and MultipartFile handling.
 */
// @RestController: Designates this class as a Spring REST controller returning JSON responses
@RestController
// @RequestMapping: Base route for all inventory API requests
@RequestMapping("/api/inventory")
// @CrossOrigin: Allows browser frontend to communicate across ports
@CrossOrigin("*")
public class InventoryController {

    private final InventoryService inventoryService;

    /**
     * Parameterized Constructor for dependency injection.
     */
    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * [READ OPERATION]
     * GET /api/inventory
     * Returns all active products in the supermarket catalog.
     */
    @GetMapping
    public List<ProductInventory> getAll() {
        return inventoryService.getAllActiveInventory();
    }

    /**
     * [READ OPERATION]
     * GET /api/inventory/alerts
     * Returns active items with stock less than or equal to the reorder level.
     */
    @GetMapping("/alerts")
    public List<ProductInventory> getAlerts() {
        return inventoryService.getLowStockAlerts();
    }

    /**
     * [CREATE OPERATION]
     * POST /api/inventory
     * Adds a new product batch to the inventory.
     */
    @PostMapping
    public ProductInventory addProduct(
            @RequestBody ProductInventory product,
            @RequestHeader(value = "X-Staff-Username", defaultValue = "UNKNOWN") String staffUser) {
        if (product.getUnitType() == null || product.getUnitType().trim().isEmpty()) {
            product.setUnitType("PER_UNIT");
        }
        if (product.getStatus() == null || product.getStatus().trim().isEmpty()) {
            product.setStatus("ACTIVE");
        }
        if (product.getReorderLevel() <= 0) {
            product.setReorderLevel(5);
        }
        if (product.getDescription() == null) {
            product.setDescription("");
        }
        return inventoryService.addStockBatch(product, staffUser);
    }

    /**
     * [UPDATE OPERATION]
     * PUT /api/inventory/{id}/adjust
     * Adjusts the stock quantity of a product with reason and action type.
     */
    @PutMapping("/{id}/adjust")
    public ResponseEntity<?> adjustStock(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload,
            @RequestHeader(value = "X-Staff-Username", defaultValue = "UNKNOWN") String staffUser) {
        try {
            int amount = Integer.parseInt(payload.get("amount"));
            String reason = payload.get("reason");
            String actionType = payload.get("actionType");

            ProductInventory updated = inventoryService.updateStock(id, amount, reason, staffUser, actionType);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (IllegalStateException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(errorResponse);
        } catch (Exception e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "An unexpected error occurred.");
            return ResponseEntity.internalServerError().body(errorResponse);
        }
    }

    /**
     * [DELETE / UPDATE OPERATION]
     * DELETE /api/inventory/{id}
     * Marks an item as obsolete in the catalog.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> obsoleteProduct(
            @PathVariable Long id,
            @RequestBody(required = false) Map<String, String> payload,
            @RequestHeader(value = "X-Staff-Username", defaultValue = "UNKNOWN") String staffUser) {
        String reason = "";
        if (payload != null && payload.containsKey("reason")) {
            reason = payload.get("reason");
        }
        inventoryService.markAsObsolete(id, staffUser, reason);
        return ResponseEntity.ok().build();
    }

    /**
     * [CREATE / FILE UPLOAD OPERATION]
     * POST /api/inventory/upload-image
     * Saves a product image file to the local uploads directory and returns its relative web URL.
     */
    @PostMapping("/upload-image")
    public ResponseEntity<?> uploadProductImage(@RequestParam("image") MultipartFile image) {
        try {
            // Absolute path ensures reliable resolution on Windows and across environments
            Path uploadDir = Paths.get("uploads/product-images/").toAbsolutePath();
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            // Clean original filename to ensure filesystem safety
            String safeOriginalName = image.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_");
            String filename = System.currentTimeMillis() + "_" + safeOriginalName;
            Path destination = uploadDir.resolve(filename);

            // Save the uploaded bytes to the local file
            image.transferTo(destination.toFile());

            Map<String, String> response = new HashMap<>();
            response.put("imageUrl", "/product-images/" + filename);
            return ResponseEntity.ok(response);
        } catch (IOException e) {
            Map<String, String> errorResponse = new HashMap<>();
            errorResponse.put("error", "Image upload failed: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }
}
