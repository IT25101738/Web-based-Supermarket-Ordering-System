package com.supermarket.supermarket_ordering_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * SupermarketOrderingSystemApplication is the main entry point for the SmartMart application.
 * Concepts Demonstrated:
 * - Static Members: The static main method serves as the standard execution starting point.
 * - Framework Initialization: SpringApplication.run boots up the embedded web server (Tomcat).
 */
// @SpringBootApplication: Convenience annotation enabling auto-configuration, component scanning, and property support
@SpringBootApplication
public class SupermarketOrderingSystemApplication {

    /**
     * Standard Main Method.
     * Starts the Spring Boot backend server.
     */
    public static void main(String[] args) {
        SpringApplication.run(SupermarketOrderingSystemApplication.class, args);
    }
}
