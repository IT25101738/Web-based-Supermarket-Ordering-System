package com.supermarket.supermarket_ordering_system.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Order Entity for Function 4: Order Management (IT25100675 - Gajasingha P.B)
 * Maps cleanly to SQL Server table 'orders' in smartmartdb via Spring Data JPA.
 */
@Entity
@Table(name = "orders")
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_id")
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", referencedColumnName = "id", nullable = false)
    @org.hibernate.annotations.NotFound(action = org.hibernate.annotations.NotFoundAction.IGNORE)
    private Customer customer;

    @Column(name = "total_amount", nullable = false)
    private Double totalAmount = 0.0;

    @Column(name = "order_status", nullable = false, length = 20)
    private String status = "Pending"; // Pending, Confirmed, Shipped, Delivered, Cancelled

    @Column(name = "fulfillment_type", nullable = false, length = 20)
    private String deliveryType = "Home Delivery"; // Home Delivery, Store Pickup

    @Column(name = "shipping_address", length = 500)
    private String address;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "notes", length = 1000)
    private String notes;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime orderDate = LocalDateTime.now();

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @JsonManagedReference
    private List<OrderItem> items = new ArrayList<>();

    public Order() {
    }

    public Order(Customer customer, Double totalAmount, String deliveryType, String address, String phone, String notes) {
        this.customer = customer;
        this.totalAmount = (totalAmount != null && totalAmount > 0) ? totalAmount : 0.0;
        this.deliveryType = (deliveryType != null && !deliveryType.isBlank()) ? deliveryType : "Home Delivery";
        this.address = (address != null && !address.isBlank()) ? address : "No. 42, Galle Road, Colombo 03";
        this.phone = (phone != null && !phone.isBlank()) ? phone : "0771234567";
        this.notes = (notes != null && !notes.isBlank()) ? notes : "Order placed via Web Checkout";
        this.status = "Pending";
        this.orderDate = LocalDateTime.now();
    }

    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }

    public boolean canCancel() {
        return "Pending".equalsIgnoreCase(this.status);
    }

    public boolean canModify() {
        return "Pending".equalsIgnoreCase(this.status);
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderId() {
        return id;
    }

    public void setOrderId(Long orderId) {
        this.id = orderId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public Customer getUser() {
        return customer;
    }

    public void setUser(Customer user) {
        this.customer = user;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getOrderStatus() {
        return status;
    }

    public void setOrderStatus(String orderStatus) {
        this.status = orderStatus;
    }

    public String getDeliveryType() {
        return deliveryType;
    }

    public void setDeliveryType(String deliveryType) {
        this.deliveryType = deliveryType;
    }

    public String getFulfillmentType() {
        return deliveryType;
    }

    public void setFulfillmentType(String fulfillmentType) {
        this.deliveryType = fulfillmentType;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getShippingAddress() {
        return address;
    }

    public void setShippingAddress(String shippingAddress) {
        this.address = shippingAddress;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public LocalDateTime getCreatedAt() {
        return orderDate;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.orderDate = createdAt;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}
