package com.carrental.backend.model;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import lombok.Data;

@Data
@Document(collection = "rentals")
public class Rental {
    @Id
    private String id;

    @Field("car_id")
    private String carId;  // Keep it String

    @Field("customer_id")
    private String customerId;

    private LocalDate startDate;
    private LocalDate endDate;

    @Field("rental_period")
    private int rentalPeriod;  // ✨ NEW FIELD added
}
