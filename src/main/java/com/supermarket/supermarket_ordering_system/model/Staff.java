package com.supermarket.supermarket_ordering_system.model;

import jakarta.persistence.*;

/**
 * Staff represents a store employee, manager, or system administrator.
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation (private fields, public getters and setters).
 * - Constructors: Default and parameterized constructors.
 * - Framework Mapping: @Entity and @Table for ORM mapping.
 */
// @Entity: Marks this class as a persistent database entity
@Entity
// @Table: Name of table in MS SQL Server
@Table(name = "staff")
public class Staff {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password;
    private String role; // e.g. "Inventory Supervisor", "System Admin", "Store Manager"

    /**
     * Default No-Arg Constructor (required by JPA).
     */
    public Staff() {
        super();
    }

    /**
     * Parameterized Constructor.
     */
    public Staff(String username, String password, String role) {
        super();
        this.username = username;
        this.password = password;
        this.role = role;
    }

    // --- Encapsulation: Standard Public Getters and Setters ---

    public Long getId() {
        return this.id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return this.username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getRole() {
        return this.role;
    }

    public void setRole(String role) {
        this.role = role;
    }
}