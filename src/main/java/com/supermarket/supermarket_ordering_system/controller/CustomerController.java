package com.supermarket.supermarket_ordering_system.controller;

import com.supermarket.supermarket_ordering_system.model.Customer;
import com.supermarket.supermarket_ordering_system.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController // tells spring this class handles web requests
@RequestMapping("/api/customers") // base URL (so all endpoints start with /api/customers)
public class CustomerController {

    private final CustomerRepository customerRepository;

    public CustomerController(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    // CREATE: Register a new customer
    @PostMapping("/register") // post use to assign values to db
    public Customer createCustomer(@RequestBody java.util.Map<String, String> requestData) {

        // extract the raw text data sent from our HTML form
        String name = requestData.get("name");
        String email = requestData.get("email");
        String password = requestData.get("password");
        String contactNumber = requestData.get("contactNumber");
        String address = requestData.get("address");

        // create the new object
        Customer newCustomer = new Customer(name, email, password, contactNumber, address);

        // save it to the database.
        return customerRepository.save(newCustomer);
    }

    // READ: The Login Method
    @PostMapping("/login")
    public Customer loginCustomer(@RequestBody Customer loginRequest) {

        // first ask the repository to search the database for this specific email
        Customer existingCustomer = customerRepository.findByEmail(loginRequest.getEmail());

        // then check if the customer actually exists AND if the passwords match exactly
        if (existingCustomer != null && existingCustomer.getPassword().equals(loginRequest.getPassword())) {
            return existingCustomer;
        } else {
            // EXCEPTION HANDLING
            throw new RuntimeException("Invalid email or password");
        }
    }

    // UPDATE: Change a customer's profile details
    @PutMapping("/update")
    public Customer updateCustomerProfile(@RequestBody Customer updatedData) {

        // Search the database for the customer using the email they typed
        Customer existingCustomer = customerRepository.findByEmail(updatedData.getEmail());

        if (existingCustomer != null) {
            existingCustomer.setName(updatedData.getName());

            if (updatedData.getContactNumber() != null && !updatedData.getContactNumber().isEmpty()) {
                existingCustomer.setContactNumber(updatedData.getContactNumber());
            }
            if (updatedData.getAddress() != null && !updatedData.getAddress().isEmpty()) {
                existingCustomer.setAddress(updatedData.getAddress());
            }

            // Save the modified object back into MS SQL Server
            return customerRepository.save(existingCustomer);
        } else {
            throw new RuntimeException("Customer not found!");
        }
    }

    // DELETE: Remove a customer account
    @DeleteMapping("/delete")
    public void deleteCustomerAccount(@RequestBody java.util.Map<String, String> requestData) {

        // get the email AND password from the frontend Danger Zone
        String email = requestData.get("email");
        String password = requestData.get("password");

        // Search for the customer in the database
        Customer customerToDelete = customerRepository.findByEmail(email);

        if (customerToDelete != null && customerToDelete.getPassword().equals(password)) {
            customerRepository.delete(customerToDelete);
        } else {
            // Exception Handling
            throw new RuntimeException("Security Error: Invalid email or password.");
        }
    }

    // Fetch the complete customer profile
    @GetMapping("/profile/{email}")
    public ResponseEntity<Customer> getCustomerProfile(@PathVariable String email) {

        // Ask the database to find the customer by their email
        Customer customer = customerRepository.findByEmail(email);

        if (customer != null) {
            return ResponseEntity.ok(customer); // Sends the data with a 200 OK status
        } else {
            return ResponseEntity.notFound().build(); // Sends a 404 Not Found status
        }
    }
}