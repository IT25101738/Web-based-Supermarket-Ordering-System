package com.supermarket.supermarket_ordering_system.model;

import jakarta.persistence.*;
import java.time.LocalDate;

/**
 * DiscountedProduct represents a promotional campaign applied to a catalog item (UC-06).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation (private fields, public getters and setters).
 * - Constructors: Default and parameterized constructors.
 * - Framework Mapping: @Entity, @Table, @Column.
 */
@Entity
@Table(name = "discounted_products")
public class DiscountedProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category;
    private String description;

    @Column(name = "original_price")
    private Double originalPrice = 0.0;

    @Column(name = "discount_percentage")
    private Double discountPercentage = 0.0;

    @Column(name = "discounted_price")
    private Double discountedPrice = 0.0;

    @Column(name = "valid_until")
    private LocalDate validUntil;

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "product_id")
    private Long productId;

    @Column(name = "image_emoji")
    private String imageEmoji = "🛒";

    @Column(name = "image_url")
    private String imageUrl;

    /**
     * Default No-Arg Constructor (required by JPA).
     */
    public DiscountedProduct() {
        super();
    }

    /**
     * Parameterized Constructor.
     */
    public DiscountedProduct(String name, String category, String description, Double originalPrice, Double discountPercentage, Double discountedPrice, LocalDate startDate, LocalDate validUntil, Long productId, String imageEmoji) {
        super();
        this.name = name;
        this.category = category;
        this.description = description;
        this.originalPrice = originalPrice != null ? originalPrice : 0.0;
        this.discountPercentage = discountPercentage != null ? discountPercentage : 0.0;
        this.discountedPrice = discountedPrice != null ? discountedPrice : 0.0;
        this.startDate = startDate;
        this.validUntil = validUntil;
        this.productId = productId;
        this.imageEmoji = imageEmoji;
        this.isActive = true;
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

    public double getOriginalPrice() {
        return this.originalPrice != null ? this.originalPrice : 0.0;
    }

    public void setOriginalPrice(Double originalPrice) {
        this.originalPrice = originalPrice != null ? originalPrice : 0.0;
    }

    public double getDiscountPercentage() {
        return this.discountPercentage != null ? this.discountPercentage : 0.0;
    }

    public void setDiscountPercentage(Double discountPercentage) {
        this.discountPercentage = discountPercentage != null ? discountPercentage : 0.0;
    }

    public double getDiscountedPrice() {
        return this.discountedPrice != null ? this.discountedPrice : 0.0;
    }

    public void setDiscountedPrice(Double discountedPrice) {
        this.discountedPrice = discountedPrice != null ? discountedPrice : 0.0;
    }

    public LocalDate getValidUntil() {
        return this.validUntil;
    }

    public void setValidUntil(LocalDate validUntil) {
        this.validUntil = validUntil;
    }

    public boolean isActive() {
        return this.isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public LocalDate getStartDate() {
        return this.startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public Long getProductId() {
        return this.productId;
    }

    public void setProductId(Long productId) {
        this.productId = productId;
    }

    public String getImageEmoji() {
        return this.imageEmoji;
    }

    public void setImageEmoji(String imageEmoji) {
        this.imageEmoji = imageEmoji;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }
}
