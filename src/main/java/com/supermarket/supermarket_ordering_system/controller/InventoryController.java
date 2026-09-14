package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.ProductInventory;
import com.supermarket.supermarket_ordering_system.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/inventory")
@CrossOrigin("*")
public class InventoryController {

    private final InventoryService inventoryService;

    public InventoryController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<ProductInventory> getAll() {
        return inventoryService.getAllActiveInventory();
    }

    @GetMapping("/alerts")
    public List<ProductInventory> getAlerts() {
        return inventoryService.getLowStockAlerts();
    }

    @PostMapping
    public ProductInventory addProduct(@RequestBody ProductInventory product, @RequestHeader(value = "X-Staff-Username", defaultValue = "UNKNOWN") String staffUser) {
        return inventoryService.addStockBatch(product, staffUser);
    }

    @PutMapping("/{id}/adjust")
    public ResponseEntity<?> adjustStock(@PathVariable Long id, @RequestBody Map<String, String> payload, @RequestHeader(value = "X-Staff-Username", defaultValue = "UNKNOWN") String staffUser) {
        try {
            int amount = Integer.parseInt(payload.get("amount"));
            String reason = payload.get("reason");
            String actionType = payload.get("actionType"); 
            ProductInventory updated = inventoryService.updateStock(id, amount, reason, staffUser, actionType);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException | IllegalStateException e) {
            // Return validation errors
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "An unexpected error occurred."));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> obsoleteProduct(@PathVariable Long id, @RequestBody(required = false) Map<String, String> payload, @RequestHeader(value = "X-Staff-Username", defaultValue = "UNKNOWN") String staffUser) {
        String reason = payload != null ? payload.get("reason") : "";
        inventoryService.markAsObsolete(id, staffUser, reason);
        return ResponseEntity.ok().build();
    }
}
