package com.carrental.backend.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import lombok.Data;

@Data
@Document(collection = "cars")
public class Car {
    @Id
    private String id;

    private String model;
    private double pricePerDay;
    private String location;
    private String imageName;  // ✅ Make sure this exists
}