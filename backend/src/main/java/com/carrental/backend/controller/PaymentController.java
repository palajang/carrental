package com.carrental.backend.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carrental.backend.model.Payment;
import com.carrental.backend.repository.PaymentRepository;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentRepository paymentRepository;

    @PostMapping
public Payment createPayment(@RequestBody Payment payment) {
    payment.setPaymentDate(LocalDate.now()); 
    Payment saved = paymentRepository.save(payment);
    System.out.println("💰 Payment saved: " + saved);
    return saved;
}
    }

