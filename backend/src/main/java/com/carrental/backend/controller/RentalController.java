package com.carrental.backend.controller;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.carrental.backend.model.Rental;
import com.carrental.backend.model.RentalRequest;
import com.carrental.backend.repository.RentalRepository;

@RestController
@RequestMapping("/rentals")
public class RentalController {    

    @Autowired
    private RentalRepository rentalRepository;

    @PostMapping
    public Rental createRental(@RequestBody RentalRequest request) {
        Rental rental = new Rental();
        rental.setCarId(request.getCarId());
        rental.setCustomerId(request.getCustomerId());
        rental.setStartDate(LocalDate.parse(request.getStartDate()));
        rental.setEndDate(LocalDate.parse(request.getEndDate()));

       
        int rentalPeriod = (int) (rental.getEndDate().toEpochDay() - rental.getStartDate().toEpochDay()) + 1;
        rental.setRentalPeriod(rentalPeriod);

        return rentalRepository.save(rental);
    }
}
