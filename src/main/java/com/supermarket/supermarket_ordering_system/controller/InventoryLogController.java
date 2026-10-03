package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.InventoryLog;
import com.supermarket.supermarket_ordering_system.service.InventoryService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * [READ OPERATION]
     * GET /api/inventory-logs/analytics
     * Computes analytics on shipments, restocks, damaged goods, expired goods, and today's operational summary.
     */
    @GetMapping("/analytics")
    public ResponseEntity<Map<String, Object>> getInventoryAnalytics() {
        List<InventoryLog> logs = inventoryService.getHistory();
        LocalDate today = LocalDate.now();

        int shipmentsCount = 0;
        int unitsRestocked = 0;
        int damagedUnits = 0;
        int damagedEvents = 0;
        int expiredUnits = 0;
        int expiredEvents = 0;

        int todayRestockedUnits = 0;
        int todayDamagedUnits = 0;
        int todayExpiredUnits = 0;
        int todayOperations = 0;

        for (InventoryLog log : logs) {
            String type = log.getActionType() != null ? log.getActionType() : "";
            int change = log.getQuantityChange();
            boolean isToday = log.getCreatedAt() != null && log.getCreatedAt().toLocalDate().isEqual(today);

            if (isToday) {
                todayOperations++;
            }

            if ("RESTOCK".equalsIgnoreCase(type) || "NEW_BATCH".equalsIgnoreCase(type)) {
                shipmentsCount++;
                int added = Math.max(0, change);
                unitsRestocked += added;
                if (isToday) {
                    todayRestockedUnits += added;
                }
            } else if ("DAMAGED_GOODS".equalsIgnoreCase(type)) {
                damagedEvents++;
                int lost = Math.abs(change);
                damagedUnits += lost;
                if (isToday) {
                    todayDamagedUnits += lost;
                }
            } else if ("EXPIRED".equalsIgnoreCase(type)) {
                expiredEvents++;
                int lost = Math.abs(change);
                expiredUnits += lost;
                if (isToday) {
                    todayExpiredUnits += lost;
                }
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("shipmentsCount", shipmentsCount);
        result.put("unitsRestocked", unitsRestocked);
        result.put("damagedUnits", damagedUnits);
        result.put("damagedEvents", damagedEvents);
        result.put("expiredUnits", expiredUnits);
        result.put("expiredEvents", expiredEvents);
        result.put("todayRestockedUnits", todayRestockedUnits);
        result.put("todayDamagedUnits", todayDamagedUnits);
        result.put("todayExpiredUnits", todayExpiredUnits);
        result.put("todayOperations", todayOperations);

        return ResponseEntity.ok(result);
    }
}
