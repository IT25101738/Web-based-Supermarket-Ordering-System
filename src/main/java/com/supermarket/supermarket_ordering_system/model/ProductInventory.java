package com.supermarket.supermarket_ordering_system.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

/**
 * ProductInventory represents a grocery item in the supermarket inventory catalog.
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation (private fields, public getters and setters).
 * - Constructors: Default no-arg constructor with explicit chaining, parameterized constructor.
 * - Framework Mapping: @Entity and @Table map this Java class to the 'product_inventory' database table.
 */
// @Entity: Marks this class as a persistent database entity managed by Hibernate/JPA
@Entity
// @Table: Specifies the database table name where records are stored
@Table(name = "product_inventory")
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductInventory {

    // @Id: Designates this field as the primary key of the table
    // @GeneratedValue: Tells the database to automatically generate auto-incrementing ID values
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;
    private String description = "";
    private double price = 0.0;

    // @Column: Maps the Java field name to the exact column name in SQL Server
    @Column(name = "stock_qty")
    private int stockQty = 0;

    @Column(name = "reserved_qty")
    private int reservedQty = 0;

    @Column(name = "reorder_level")
    private int reorderLevel = 5;

    private String status = "ACTIVE"; // "ACTIVE" or "OBSOLETE"

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "unit_type")
    private String unitType = "PER_UNIT"; // "PER_UNIT" or "PER_KG" or "PER_100G"

    /**
     * Default No-Arg Constructor.
     * Required by JPA/Hibernate and Jackson to instantiate entity objects.
     */
    @JsonCreator
    public ProductInventory() {
        super();
        this.status = "ACTIVE";
        this.reservedQty = 0;
        this.reorderLevel = 5;
        this.unitType = "PER_UNIT";
        this.description = "";
    }

    /**
     * Parameterized Constructor.
     * Demonstrates compile-time constructor overloading and 'this' keyword to initialize object state.
     */
    public ProductInventory(String name, String category, String description, double price, int stockQty, int reorderLevel, String unitType) {
        super();
        this.name = name;
        this.category = category;
        this.description = description != null ? description : "";
        this.price = price;
        this.stockQty = stockQty;
        this.reorderLevel = reorderLevel > 0 ? reorderLevel : 5;
        this.unitType = unitType != null ? unitType : "PER_UNIT";
        this.status = "ACTIVE";
        this.reservedQty = 0;
    }

    // --- Encapsulation: Standard Public Getters and Setters ---

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return this.category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public double getPrice() {
        return this.price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public int getStockQty() {
        return this.stockQty;
    }

    public void setStockQty(int stockQty) {
        this.stockQty = stockQty;
    }

    public int getReservedQty() {
        return this.reservedQty;
    }

    public void setReservedQty(int reservedQty) {
        this.reservedQty = reservedQty;
    }

    public int getReorderLevel() {
        return this.reorderLevel;
    }

    public void setReorderLevel(int reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getUnitType() {
        if (this.unitType == null || this.unitType.trim().isEmpty()) {
            return "PER_UNIT";
        }
        return this.unitType;
    }

    public void setUnitType(String unitType) {
        this.unitType = unitType != null ? unitType : "PER_UNIT";
    }
}
