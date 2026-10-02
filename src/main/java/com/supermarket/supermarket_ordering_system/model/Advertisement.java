package com.supermarket.supermarket_ordering_system.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Advertisement represents a marketing banner image and promotion link (UC-06).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation (private fields, getters/setters).
 * - Constructors: Default and parameterized constructors.
 * - Framework Mapping: @Entity, @Table, @Column.
 */
@Entity
@Table(name = "advertisements")
public class Advertisement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    @Column(name = "image_url")
    private String imageUrl;

    @Column(name = "link_url")
    private String linkUrl = "advertisement.html";

    @Column(name = "is_active")
    private boolean isActive = true;

    @Column(name = "display_order")
    private int displayOrder = 0;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    /**
     * Default No-Arg Constructor (required by JPA).
     */
    public Advertisement() {
        super();
    }

    /**
     * Parameterized Constructor.
     */
    public Advertisement(String title, String imageUrl, String linkUrl, int displayOrder) {
        super();
        this.title = title;
        this.imageUrl = imageUrl;
        this.linkUrl = linkUrl;
        this.displayOrder = displayOrder;
        this.isActive = true;
        this.createdAt = LocalDateTime.now();
    }

    // --- Encapsulation: Standard Public Getters and Setters ---

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return this.title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getImageUrl() {
        return this.imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getLinkUrl() {
        return this.linkUrl;
    }

    public void setLinkUrl(String linkUrl) {
        this.linkUrl = linkUrl;
    }

    public boolean isActive() {
        return this.isActive;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public int getDisplayOrder() {
        return this.displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public LocalDateTime getCreatedAt() {
        return this.createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
