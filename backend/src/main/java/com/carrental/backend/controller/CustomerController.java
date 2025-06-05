package com.carrental.backend.controller;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carrental.backend.model.Customer;
import com.carrental.backend.repository.CustomerRepository;

@RestController
@RequestMapping("/customers")
public class CustomerController {

    @Autowired
    private CustomerRepository customerRepository;

    @GetMapping("/lookup/{identifier}")
    public ResponseEntity<Customer> getCustomerByIdentifier(@PathVariable String identifier) {
        Optional<Customer> customer = customerRepository.findByEmail(identifier);
        if (customer.isEmpty()) {
            customer = customerRepository.findByUsername(identifier);
        }

        return customer.map(ResponseEntity::ok)
                       .orElse(ResponseEntity.notFound().build());
    }
}
