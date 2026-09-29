package com.supermarket.supermarket_ordering_system.service;

import com.supermarket.supermarket_ordering_system.model.InventoryLog;
import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import com.supermarket.supermarket_ordering_system.repository.InventoryLogRepository;
import com.supermarket.supermarket_ordering_system.repository.ProductInventoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * InventoryService encapsulates the core business logic for UC-02 Inventory Management.
 * Concepts Demonstrated:
 * - OOP: Service Layer Abstraction, Encapsulation, Constructor Injection (Aggregation).
 * - Exception Handling: Explicit throw new IllegalArgumentException(), IllegalStateException(), RuntimeException().
 * - Procedural Basics: if/else validation checks, arithmetic calculations.
 * - Collections: List<ProductInventory> and List<InventoryLog>.
 */
// @Service: Spring annotation designating this class as a business service component
@Service
public class InventoryService {

    private final ProductInventoryRepository productRepository;
    private final InventoryLogRepository logRepository;

    /**
     * Parameterized Constructor.
     * Injects the required data repositories.
     */
    public InventoryService(ProductInventoryRepository productRepository, InventoryLogRepository logRepository) {
        this.productRepository = productRepository;
        this.logRepository = logRepository;
    }

    /**
     * [READ OPERATION]
     * Retrieves all active inventory items.
     */
    public List<ProductInventory> getAllActiveInventory() {
        return productRepository.findByStatus("ACTIVE");
    }

    /**
     * [READ OPERATION]
     * Retrieves active products whose stock quantity is at or below the reorder threshold (5 units).
     */
    public List<ProductInventory> getLowStockAlerts() {
        return productRepository.findByStockQtyLessThanEqualAndStatus(5, "ACTIVE");
    }

    /**
     * [READ OPERATION]
     * Retrieves the audit log history in reverse chronological order.
     */
    public List<InventoryLog> getHistory() {
        return logRepository.findAllByOrderByCreatedAtDesc();
    }

    /**
     * [CREATE OPERATION]
     * Adds a new batch of products into the catalog and automatically records an audit log.
     */
    public ProductInventory addStockBatch(ProductInventory item, String staffUser) {
        item.setStatus("ACTIVE");
        ProductInventory saved = productRepository.save(item);
        createLog(saved, staffUser, "NEW_BATCH", saved.getStockQty(), "Initial batch or new product added");
        return saved;
    }

    /**
     * [UPDATE OPERATION]
     * Adjusts the stock quantity of a product based on specific staff actions (RESTOCK, DAMAGED_GOODS, EXPIRED, RETURNED).
     * Demonstrates procedural validation and explicit exception handling without lambdas.
     */
    public ProductInventory updateStock(Long id, int inputAmount, String reason, String staffUser, String actionType) {
        // Validation 1: Negative or Zero quantity rejection
        if (inputAmount <= 0) {
            throw new IllegalArgumentException("Quantity must be a positive number.");
        }

        // Standard Optional handling replacing .orElseThrow lambda
        Optional<ProductInventory> optionalProduct = productRepository.findById(id);
        if (!optionalProduct.isPresent()) {
            throw new RuntimeException("Product not found");
        }
        ProductInventory item = optionalProduct.get();

        // Calculate quantity change based on action type
        int amountChange = inputAmount;
        if ("DAMAGED_GOODS".equals(actionType) || "EXPIRED".equals(actionType)) {
            amountChange = -inputAmount;
        } else if ("RESTOCK".equals(actionType) || "RETURNED".equals(actionType)) {
            amountChange = inputAmount;
        } else {
            throw new IllegalArgumentException("Invalid action type.");
        }

        // Validation 2: Reserved Stock Conflict Validation
        if (amountChange < 0) {
            int deduction = Math.abs(amountChange);
            if ((item.getStockQty() - deduction) < item.getReservedQty()) {
                throw new IllegalStateException("Reserved Stock Conflict: Cannot reduce stock below currently reserved cart quantity (" + item.getReservedQty() + ").");
            }
        }

        // Update the model and persist
        item.setStockQty(item.getStockQty() + amountChange);
        ProductInventory saved = productRepository.save(item);

        // Record audit trail entry
        createLog(saved, staffUser, actionType, amountChange, reason);
        return saved;
    }

    /**
     * [UPDATE / SOFT DELETE OPERATION]
     * Marks a product as OBSOLETE, clears its stock to 0, and records the audit log.
     */
    public void markAsObsolete(Long id, String staffUser, String reason) {
        Optional<ProductInventory> optionalProduct = productRepository.findById(id);
        if (!optionalProduct.isPresent()) {
            throw new RuntimeException("Product not found");
        }
        ProductInventory item = optionalProduct.get();

        item.setStatus("OBSOLETE");
        int oldStock = item.getStockQty();
        item.setStockQty(0);
        productRepository.save(item);

        String noteText = "Item marked as obsolete";
        if (reason != null && !reason.trim().isEmpty()) {
            noteText = reason;
        }
        createLog(item, staffUser, "OBSOLETE", -oldStock, noteText);
    }

    /**
     * Helper Method: Creates and saves an InventoryLog entity.
     * Demonstrates encapsulation and object creation.
     */
    private void createLog(ProductInventory item, String staffUser, String action, int qtyChange, String notes) {
        InventoryLog log = new InventoryLog();
        log.setProductId(item.getId());
        log.setProductName(item.getName());
        if (staffUser != null && !staffUser.trim().isEmpty()) {
            log.setStaffUsername(staffUser);
        } else {
            log.setStaffUsername("SYSTEM");
        }
        log.setActionType(action);
        log.setQuantityChange(qtyChange);
        log.setQuantityAfter(item.getStockQty());
        log.setNotes(notes);
        log.setCreatedAt(LocalDateTime.now());
        logRepository.save(log);
    }
}
