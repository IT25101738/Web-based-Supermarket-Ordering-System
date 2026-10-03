package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.Customer;
import com.supermarket.supermarket_ordering_system.repository.CustomerRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * CustomerController manages customer registration, authentication, profile updates, and account deletion.
 * Concepts Demonstrated:
 * - Basic OOP: Encapsulation, Constructor Injection, Object Instantiation.
 * - Procedural Basics: if/else logic, string comparison, null checks.
 * - CRUD Operations: Full Create, Read, Update, Delete lifecycle.
 * - Exception Handling: Explicit throw new RuntimeException().
 */
// @RestController: Designates this class as a Spring REST controller producing JSON responses
@RestController
// @RequestMapping: Defines base URL path for all customer endpoints
@RequestMapping("/api/customers")
// @CrossOrigin: Allows frontend client to access endpoints
@CrossOrigin("*")
public class CustomerController {

    private final CustomerRepository customerRepository;

    /**
     * Parameterized Constructor for dependency injection.
     */
    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    /**
     * [CREATE OPERATION]
     * POST /api/customers/register
     * Registers a new customer in the database.
     */
    @PostMapping("/register")
    public Customer createCustomer(@RequestBody Map<String, String> requestData) {
        String name = requestData.get("name");
        String email = requestData.get("email");
        String password = requestData.get("password");
        String contactNumber = requestData.get("contactNumber");
        String address = requestData.get("address");

        Customer newCustomer = new Customer(name, email, password, contactNumber, address);
        return customerRepository.save(newCustomer);
    }

    /**
     * [READ / AUTHENTICATION OPERATION]
     * POST /api/customers/login
     * Authenticates customer credentials.
     */
    @PostMapping("/login")
    public Customer loginCustomer(@RequestBody Customer loginRequest) {
        Customer existingCustomer = customerRepository.findByEmail(loginRequest.getEmail());

        if (existingCustomer != null && existingCustomer.getPassword().equals(loginRequest.getPassword())) {
            return existingCustomer;
        } else {
            throw new RuntimeException("Invalid email or password");
        }
    }

    /**
     * [UPDATE OPERATION]
     * PUT /api/customers/update
     * Updates an existing customer's contact number, name, and delivery address.
     */
    @PutMapping("/update")
    public Customer updateCustomerProfile(@RequestBody Customer updatedData) {
        Customer existingCustomer = customerRepository.findByEmail(updatedData.getEmail());

        if (existingCustomer != null) {
            existingCustomer.setName(updatedData.getName());

            if (updatedData.getContactNumber() != null && !updatedData.getContactNumber().trim().isEmpty()) {
                existingCustomer.setContactNumber(updatedData.getContactNumber());
            }
            if (updatedData.getAddress() != null && !updatedData.getAddress().trim().isEmpty()) {
                existingCustomer.setAddress(updatedData.getAddress());
            }

            return customerRepository.save(existingCustomer);
        } else {
            throw new RuntimeException("Customer not found!");
        }
    }

    /**
     * [DELETE OPERATION]
     * DELETE /api/customers/delete
     * Deletes a customer account after password confirmation.
     */
    @DeleteMapping("/delete")
    public void deleteCustomerAccount(@RequestBody Map<String, String> requestData) {
        String email = requestData.get("email");
        String password = requestData.get("password");

        Customer customerToDelete = customerRepository.findByEmail(email);

        if (customerToDelete != null && customerToDelete.getPassword().equals(password)) {
            customerRepository.delete(customerToDelete);
        } else {
            throw new RuntimeException("Security Error: Invalid email or password.");
        }
    }

    /**
     * [READ OPERATION]
     * GET /api/customers/profile/{email}
     * Fetches the complete profile details of a customer.
     */
    @GetMapping("/profile/{email}")
    public ResponseEntity<Customer> getCustomerProfile(@PathVariable String email) {
        Customer customer = customerRepository.findByEmail(email);

        if (customer != null) {
            return ResponseEntity.ok(customer);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/profile")
    public ResponseEntity<Customer> getCustomerProfileParam(@RequestParam String email) {
        Customer customer = customerRepository.findByEmail(email);

        if (customer != null) {
            return ResponseEntity.ok(customer);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}