package com.supermarket.supermarket_ordering_system.model;

import jakarta.persistence.*;

/**
 * CartItem represents an item added to a customer's active shopping cart (UC-04).
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation (private fields, getters/setters).
 * - Relationships: Association / Aggregation (@ManyToOne Customer, @ManyToOne ProductInventory).
 * - Constructors: Default and parameterized constructors using 'this' and 'super()'.
 */
// @Entity: Maps this Java class to database table
@Entity
// @Table: Name of table in SQL Server
@Table(name = "cart_items")
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Association: Each cart item is linked to one Customer
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    // Association: Each cart item refers to one ProductInventory
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private ProductInventory product;

    private int quantity;

    /**
     * Default No-Arg Constructor (required by JPA).
     */
    public CartItem() {
        super();
    }

    /**
     * Parameterized Constructor.
     */
    public CartItem(Customer customer, ProductInventory product, int quantity) {
        super();
        this.customer = customer;
        this.product = product;
        this.quantity = quantity;
    }

    // --- Encapsulation: Standard Public Getters and Setters ---

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Customer getCustomer() {
        return this.customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public ProductInventory getProduct() {
        return this.product;
    }

    public void setProduct(ProductInventory product) {
        this.product = product;
    }

    public int getQuantity() {
        return this.quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
