package com.carrental.backend.repository;

import java.util.Optional;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.carrental.backend.model.Customer;

public interface CustomerRepository extends MongoRepository<Customer, String> {
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    boolean existsByDriversLicense(String driversLicense);

    Optional<Customer> findByUsername(String username);
    Optional<Customer> findByEmail(String email);
}
