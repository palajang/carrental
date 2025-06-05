package com.carrental.backend.model;

import lombok.Data;

@Data
public class PaymentRequest {
    private String rentalId;
    private double amount;
    private String paymentMethod;
}
