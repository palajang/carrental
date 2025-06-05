package com.carrental.backend.repository;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.carrental.backend.model.Payment;

public interface PaymentRepository extends MongoRepository<Payment, String> {
    // No extra code needed for now!
}
