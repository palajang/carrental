package com.carrental.backend.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "payments")
public class Payment {
    @Id
    private String id;

    private String rentalId;
    private double amount;
    private String paymentMethod;
    private LocalDate paymentDate;
}
