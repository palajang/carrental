package com.carrental.backend.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.carrental.backend.model.Customer;
import com.carrental.backend.repository.CustomerRepository;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private CustomerRepository customerRepository;

    @PostMapping("/register")
    public String register(@RequestBody Customer customer) {
        if (customerRepository.existsByUsername(customer.getUsername())) {
            return "Username already exists";
        }
        if (customerRepository.existsByEmail(customer.getEmail())) {
            return "Email already exists";
        }
        if (customerRepository.existsByDriversLicense(customer.getDriversLicense())) {
            return "Driver's License already exists";
        }

        customerRepository.save(customer);
        return "Customer registered successfully";
    }

    @PostMapping("/login")
    public String login(@RequestParam String loginId, @RequestParam String password) {
        Optional<Customer> optionalCustomer = customerRepository.findByUsername(loginId);
        if (optionalCustomer.isEmpty()) {
            optionalCustomer = customerRepository.findByEmail(loginId);
        }

        if (optionalCustomer.isPresent() && optionalCustomer.get().getPassword().equals(password)) {
            return "Login successful";
        } else {
            return "Invalid credentials";
        }
    }
}
