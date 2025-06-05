package com.carrental.backend.controller;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.carrental.backend.model.Car;
import com.carrental.backend.model.Rental;
import com.carrental.backend.repository.CarRepository;
import com.carrental.backend.repository.RentalRepository;

@RestController
@RequestMapping("/cars")
public class CarController {

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private RentalRepository rentalRepository;

    // ✅ 1. Get all cars
    @GetMapping
    public List<Car> getAllCars() {
        return carRepository.findAll();
    }

    // ✅ 2. Get cars by location
    @GetMapping("/location/{location}")
    public List<Car> getCarsByLocation(@PathVariable String location) {
        return carRepository.findByLocation(location);
    }

    // ✅ 3. Get unavailable dates for a car
    @GetMapping("/{carId}/availability")
    public List<Map<String, String>> getUnavailableDates(@PathVariable String carId) {
        List<Rental> rentals = rentalRepository.findByCarId(carId);

        List<Map<String, String>> blockedDates = new ArrayList<>();
        for (Rental rental : rentals) {
            Map<String, String> dateRange = new HashMap<>();
            dateRange.put("start", rental.getStartDate().toString());
            dateRange.put("end", rental.getEndDate().toString());
            blockedDates.add(dateRange);
        }
        return blockedDates;
    }

    // ✅ 4. Check if a car is available for a selected date range
    @GetMapping("/{carId}/check-availability")
    public boolean checkAvailability(
            @PathVariable String carId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
    
        System.out.println("Checking availability for Car ID: " + carId);
        System.out.println("Selected Start: " + startDate + " End: " + endDate);
    
        List<Rental> rentals = rentalRepository.findAll()
            .stream()
            .filter(r -> {
                if (r.getCarId() == null) return false;
                return r.getCarId().equals(carId);
            })
            .toList();
    
        System.out.println("Found " + rentals.size() + " rental(s) for car:");
        for (Rental rental : rentals) {
            System.out.println(" ➔ Rental: Start=" + rental.getStartDate() + ", End=" + rental.getEndDate() + ", RentalId=" + rental.getId());
    
            boolean overlaps = !(endDate.isBefore(rental.getStartDate()) || startDate.isAfter(rental.getEndDate()));
    
            if (overlaps) {
                System.out.println("❌ Conflict FOUND with Rental ID: " + rental.getId());
                return false;
            } else {
                System.out.println("✅ No conflict with this rental.");
            }
        }
    
        System.out.println("✅ FINAL: No conflicts, available!");
        return true;
    }
    

    

}
