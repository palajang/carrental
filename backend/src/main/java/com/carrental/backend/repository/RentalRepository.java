package com.carrental.backend.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.mongodb.repository.MongoRepository;

import com.carrental.backend.model.Rental;

public interface RentalRepository extends MongoRepository<Rental, String> {

    // ➔ This exists for overlap checking
    List<Rental> findByCarIdAndStartDateLessThanEqualAndEndDateGreaterThanEqual(
        String carId, LocalDate endDate, LocalDate startDate
    );

    // ➔ ADD THIS METHOD
    List<Rental> findByCarId(String carId);
}
