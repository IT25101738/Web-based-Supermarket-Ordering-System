package com.supermarket.supermarket_ordering_system.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

/**
 * OrderItem Entity for Function 4: Order Management (IT25100675 - Gajasingha P.B)
 * Maps cleanly to SQL Server table 'order_items' in smartmartdb via Spring Data JPA.
 */
@Entity
@Table(name = "order_items")
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "order_item_id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    @JsonBackReference
    private Order order;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", referencedColumnName = "id", nullable = false)
    @org.hibernate.annotations.NotFound(action = org.hibernate.annotations.NotFoundAction.IGNORE)
    private ProductInventory product;

    @Column(name = "quantity", nullable = false)
    private Integer quantity;

    @Column(name = "unit_price", nullable = false)
    private Double unitPrice;

    @Column(name = "subtotal", nullable = false)
    private Double subtotal;

    public OrderItem() {
    }

    public OrderItem(Order order, ProductInventory product, Integer quantity, Double unitPrice, Double subtotal) {
        this.order = order;
        this.product = product;
        this.quantity = (quantity != null && quantity > 0) ? quantity : 1;
        this.unitPrice = (unitPrice != null && unitPrice > 0) ? unitPrice : 0.0;
        this.subtotal = (subtotal != null && subtotal > 0) ? subtotal : (this.unitPrice * this.quantity);
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getOrderItemId() {
        return id;
    }

    public void setOrderItemId(Long orderItemId) {
        this.id = orderItemId;
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public ProductInventory getProduct() {
        return product;
    }

    public void setProduct(ProductInventory product) {
        this.product = product;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(Double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(Double subtotal) {
        this.subtotal = subtotal;
    }
}
