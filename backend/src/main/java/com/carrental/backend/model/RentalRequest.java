package com.carrental.backend.model;

import lombok.Data;

@Data
public class RentalRequest {
    private String carId;           // Mongo ObjectId as string
    private String customerId;      // Mongo ObjectId as string
    private String startDate;       // Format: yyyy-MM-dd
    private String endDate;         // Format: yyyy-MM-dd
}
