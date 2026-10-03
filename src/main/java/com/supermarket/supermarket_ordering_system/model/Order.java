package com.supermarket.supermarket_ordering_system.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * Order represents a completed checkout transaction placed by a customer.
 * Concepts Demonstrated:
 * - OOP: Encapsulation (private fields, getters/setters).
 * - Relationships: Association / Aggregation (@ManyToOne Customer).
 * - Constructors: Default no-arg and parameterized constructors using 'this' and 'super()'.
 */
// @Entity: Marks this class as a database table mapping
@Entity
// @Table: Name of the SQL table
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // @ManyToOne & @JoinColumn: Object Relationship representing Association / Aggregation
    // Multiple orders can belong to one customer. Stores customer_id as foreign key.
    @ManyToOne
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    private double totalAmount;
    private String deliveryType; // "Delivery" or "Pickup"
    private String address;
    private String customerPhone;
    private String itemsSummary;
    private String receiptFileName; // Path or filename of the bank transfer slip
    private String status = "Pending"; // "Pending", "Packed", "Dispatched", "Delivered", "Cancelled"
    private String paymentMethod = "Bank Transfer"; // "Bank Transfer", "Cash on Delivery", "Cash at Store"
    private LocalDateTime orderDate = LocalDateTime.now();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private java.util.List<OrderItem> orderItems = new java.util.ArrayList<>();

    /**
     * Default No-Arg Constructor (required by JPA).
     */
    public Order() {
        super();
    }

    /**
     * Parameterized Constructor.
     */
    public Order(Customer customer, double totalAmount, String deliveryType, String address, String receiptFileName) {
        super();
        this.customer = customer;
        this.totalAmount = totalAmount;
        this.deliveryType = deliveryType;
        this.address = address;
        this.receiptFileName = receiptFileName;
        this.status = "Pending";
        this.paymentMethod = "Bank Transfer";
        this.orderDate = LocalDateTime.now();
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

    public double getTotalAmount() {
        return this.totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getDeliveryType() {
        return this.deliveryType;
    }

    public void setDeliveryType(String deliveryType) {
        this.deliveryType = deliveryType;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getReceiptFileName() {
        return this.receiptFileName;
    }

    public void setReceiptFileName(String receiptFileName) {
        this.receiptFileName = receiptFileName;
    }

    public String getStatus() {
        return this.status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPaymentMethod() {
        return this.paymentMethod;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public LocalDateTime getOrderDate() {
        return this.orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public String getCustomerPhone() {
        return this.customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getItemsSummary() {
        return this.itemsSummary;
    }

    public void setItemsSummary(String itemsSummary) {
        this.itemsSummary = itemsSummary;
    }

    public java.util.List<OrderItem> getOrderItems() {
        return this.orderItems;
    }

    public void setOrderItems(java.util.List<OrderItem> orderItems) {
        this.orderItems = orderItems;
    }
}
