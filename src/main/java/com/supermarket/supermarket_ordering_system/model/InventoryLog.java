package com.supermarket.supermarket_ordering_system.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * InventoryLog represents an immutable audit log entry for every stock modification (UC-02).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation (private fields, getters/setters).
 * - Constructors: Default and parameterized constructors.
 * - Framework Mapping: @Entity, @Table, @Column.
 */
@Entity
@Table(name = "inventory_logs")
public class InventoryLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "product_name")
    private String productName;

    @Column(name = "staff_username")
    private String staffUsername;

    @Column(name = "action_type")
    private String actionType; // "RESTOCK", "DAMAGED_GOODS", "EXPIRED", "RETURNED", "NEW_BATCH", "OBSOLETE"

    @Column(name = "quantity_change")
    private int quantityChange;

    @Column(name = "quantity_after")
    private int quantityAfter;

    private String notes;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * Default No-Arg Constructor (required by JPA).
     */
    public InventoryLog() {
        super();
    }

    /**
     * Parameterized Constructor for audit logging.
     */
    public InventoryLog(Long productId, String productName, String staffUsername, String actionType, int quantityChange, int quantityAfter, String notes) {
        super();
        this.productId = productId;
        this.productName = productName;
        this.staffUsername = staffUsername;
        this.actionType = actionType;
        this.quantityChange = quantityChange;
        this.quantityAfter = quantityAfter;
        this.notes = notes;
        this.createdAt = LocalDateTime.now();
    }

    // --- Encapsulation: Standard Public Getters and Setters ---

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getProductId() {
        return this.productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getProductName() {
        return this.productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getStaffUsername() {
        return this.staffUsername;
    }

    public void setStaffUsername(String staffUsername) {
        this.staffUsername = staffUsername;
    }

    public String getActionType() {
        return this.actionType;
    }

    public void setActionType(String actionType) {
        this.actionType = actionType;
    }

    public int getQuantityChange() {
        return this.quantityChange;
    }

    public void setQuantityChange(int quantityChange) {
        this.quantityChange = quantityChange;
    }

    public int getQuantityAfter() {
        return this.quantityAfter;
    }

    public void setQuantityAfter(int quantityAfter) {
        this.quantityAfter = quantityAfter;
    }

    public String getNotes() {
        return this.notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
