package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.InventoryLog;
import com.supermarket.supermarket_ordering_system.service.InventoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventory-logs")
@CrossOrigin("*")
public class InventoryLogController {

    private final InventoryService inventoryService;

    // Constructor Injection
    public InventoryLogController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public List<InventoryLog> getHistory() {
        return inventoryService.getHistory();
    }
}
