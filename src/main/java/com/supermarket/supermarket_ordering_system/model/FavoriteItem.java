package com.supermarket.supermarket_ordering_system.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * FavoriteItem represents an item bookmarked by a customer in their favorites list (UC-03).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation (private fields, public getters and setters).
 * - Constructors: Default and overloaded parameterized constructors.
 * - Framework Mapping: @Entity, @Table, @Id, @GeneratedValue.
 */
@Entity
@Table(name = "favorite_items")
public class FavoriteItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String customerEmail;
    private Long productId;
    private String productName;
    private String productCategory;
    private double productPrice;
    private String imageUrl;
    private String description;
    private LocalDateTime addedAt = LocalDateTime.now();

    /**
     * Default No-Arg Constructor (required by JPA).
     */
    public FavoriteItem() {
        super();
    }

    /**
     * Parameterized Constructor (without ID for new records).
     */
    public FavoriteItem(String customerEmail, Long productId, String productName, String productCategory, double productPrice, String imageUrl, String description) {
        super();
        this.customerEmail = customerEmail;
        this.productId = productId;
        this.productName = productName;
        this.productCategory = productCategory;
        this.productPrice = productPrice;
        this.imageUrl = imageUrl;
        this.description = description;
        this.addedAt = LocalDateTime.now();
    }

    // --- Encapsulation: Standard Public Getters and Setters ---

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCustomerEmail() {
        return this.customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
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

    public String getProductCategory() {
        return this.productCategory;
    }

    public void setProductCategory(String productCategory) {
        this.productCategory = productCategory;
    }

    public double getProductPrice() {
        return this.productPrice;
    }

    public void setProductPrice(double productPrice) {
        this.productPrice = productPrice;
    }

    public LocalDateTime getAddedAt() {
        return this.addedAt;
    }

    public void setAddedAt(LocalDateTime addedAt) {
        this.addedAt = addedAt;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return this.description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
