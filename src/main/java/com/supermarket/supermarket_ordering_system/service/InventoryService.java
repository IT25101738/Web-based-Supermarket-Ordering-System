package com.supermarket.supermarket_ordering_system.service;

import com.supermarket.supermarket_ordering_system.model.InventoryLog;
import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import com.supermarket.supermarket_ordering_system.repository.InventoryLogRepository;
import com.supermarket.supermarket_ordering_system.repository.ProductInventoryRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class InventoryService {

    private final ProductInventoryRepository productRepository;
    private final InventoryLogRepository logRepository;

    public InventoryService(ProductInventoryRepository productRepository, InventoryLogRepository logRepository) {
        this.productRepository = productRepository;
        this.logRepository = logRepository;
    }

    public List<ProductInventory> getAllActiveInventory() {
        return productRepository.findByStatus("ACTIVE");
    }

    public List<ProductInventory> getLowStockAlerts() {
        return productRepository.findByStockQtyLessThanEqualAndStatus(5, "ACTIVE");
    }

    public List<InventoryLog> getHistory() {
        return logRepository.findAllByOrderByCreatedAtDesc();
    }

    public ProductInventory addStockBatch(ProductInventory item, String staffUser) {
        item.setStatus("ACTIVE");
        ProductInventory saved = productRepository.save(item);
        createLog(saved, staffUser, "NEW_BATCH", saved.getStockQty(), "Initial batch or new product added");
        return saved;
    }

    public ProductInventory updateStock(Long id, int inputAmount, String reason, String staffUser, String actionType) {
        // Extension 4a: Negative/Invalid Quantity Rejection
        if (inputAmount <= 0) {
            throw new IllegalArgumentException("Quantity must be a positive number.");
        }

        ProductInventory item = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        int amountChange = inputAmount;
        if (actionType.equals("DAMAGED_GOODS") || actionType.equals("EXPIRED")) {
            amountChange = -inputAmount;
        } else if (actionType.equals("RESTOCK") || actionType.equals("RETURNED")) {
            amountChange = inputAmount;
        } else {
            throw new IllegalArgumentException("Invalid action type.");
        }

        // Extension 4b: Reserved Stock Conflict Validation
        if (amountChange < 0) {
            int deduction = Math.abs(amountChange);
            if ((item.getStockQty() - deduction) < item.getReservedQty()) {
                throw new IllegalStateException("Reserved Stock Conflict: Cannot reduce stock below currently reserved cart quantity (" + item.getReservedQty() + ").");
            }
        }
        
        item.setStockQty(item.getStockQty() + amountChange);
        ProductInventory saved = productRepository.save(item);
        
        createLog(saved, staffUser, actionType, amountChange, reason);
        return saved;
    }

    public void markAsObsolete(Long id, String staffUser, String reason) {
        ProductInventory item = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        item.setStatus("OBSOLETE");
        int oldStock = item.getStockQty();
        item.setStockQty(0);
        productRepository.save(item);
        
        createLog(item, staffUser, "OBSOLETE", -oldStock, reason != null ? reason : "Item marked as obsolete");
    }

    private void createLog(ProductInventory item, String staffUser, String action, int qtyChange, String notes) {
        InventoryLog log = new InventoryLog();
        log.setProductId(item.getId());
        log.setProductName(item.getName());
        log.setStaffUsername(staffUser != null ? staffUser : "SYSTEM");
        log.setActionType(action);
        log.setQuantityChange(qtyChange);
        log.setQuantityAfter(item.getStockQty());
        log.setNotes(notes);
        log.setCreatedAt(LocalDateTime.now());
        logRepository.save(log);
    }
}
