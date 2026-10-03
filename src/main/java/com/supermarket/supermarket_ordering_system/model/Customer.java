package com.supermarket.supermarket_ordering_system.model;

import jakarta.persistence.*;

/**
 * Customer represents a registered customer account in the SmartMart system.
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation (private fields, public getters and setters).
 * - Constructors: Default and parameterized constructors.
 * - Framework Mapping: @Entity and @Table for ORM database mapping.
 */
// @Entity: Marks this class as a persistent database entity
@Entity
// @Table: Name of table in MS SQL Server
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String email;
    @com.fasterxml.jackson.annotation.JsonProperty(access = com.fasterxml.jackson.annotation.JsonProperty.Access.WRITE_ONLY)
    private String password;
    private String contactNumber;
    private String address;

    /**
     * Default No-Arg Constructor (required by JPA).
     */
    public Customer() {
        super();
    }

    /**
     * Parameterized Constructor for initializing a new Customer.
     */
    public Customer(String name, String email, String password, String contactNumber, String address) {
        super();
        this.name = name;
        this.email = email;
        this.password = password;
        this.contactNumber = contactNumber;
        this.address = address;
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

    public String getEmail() {
        return this.email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getContactNumber() {
        return this.contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }
}
