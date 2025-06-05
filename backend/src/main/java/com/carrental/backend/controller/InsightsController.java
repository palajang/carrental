package com.carrental.backend.controller;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

@RestController
@RequestMapping("/insights")
public class InsightsController {

    @Autowired
    private MongoClient mongoClient;

    private MongoDatabase getDatabase() {
        return mongoClient.getDatabase("carrentaldb");
    }

    @GetMapping("/top-revenue-cars")
    public ResponseEntity<?> getTopRevenueCars(
            @RequestParam String location,
            @RequestParam String startDate,
            @RequestParam String endDate) {

        System.out.println("[INSIGHTS] Top Revenue Cars Request");
        System.out.println("Location: " + location);
        System.out.println("Dates: " + startDate + " to " + endDate);

        Date start, end;
        try {
            start = Date.from(Instant.parse(startDate + "T00:00:00Z"));
            end = Date.from(Instant.parse(endDate + "T23:59:59Z"));
        } catch (DateTimeParseException e) {
            System.err.println(" Invalid date format.");
            return ResponseEntity.badRequest().body(List.of(new Document("error", "Invalid date format")));
        }

        MongoCollection<Document> rentals = getDatabase().getCollection("rentals");

        List<Document> pipeline = Arrays.asList(
            new Document("$match", new Document("startDate", new Document("$gte", start))
                .append("endDate", new Document("$lte", end))),
            new Document("$lookup", new Document("from", "cars")
                .append("localField", "carId")
                .append("foreignField", "_id")
                .append("as", "car")),
            new Document("$unwind", "$car"),
            new Document("$match", new Document("car.location", location)),
            new Document("$lookup", new Document("from", "payments")
                .append("localField", "_id")
                .append("foreignField", "rentalId")
                .append("as", "payment")),
            new Document("$unwind", "$payment"),
            new Document("$group", new Document("_id", "$car.model")
                .append("totalRevenue", new Document("$sum", "$payment.amount"))),
            new Document("$sort", new Document("totalRevenue", -1)),
            new Document("$limit", 3),
            new Document("$project", new Document("car", "$_id")
                .append("totalRevenue", 1)
                .append("_id", 0))
        );

        List<Document> results = rentals.aggregate(pipeline).into(new java.util.ArrayList<>());

        System.out.println(" Aggregation complete. Results:");
        if (results.isEmpty()) {
            System.out.println("No rentals found in the given date range.");
            return ResponseEntity.ok(List.of(new Document("message", "No rentals found in the given date range.")));
        }

        results.forEach(System.out::println);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/revenue-vs-maintenance")
    public ResponseEntity<List<Document>> getRevenueVsMaintenanceByCity(@RequestParam String location) {
        System.out.println("[INSIGHTS] Revenue vs Maintenance by City");
        System.out.println(" Location: " + location);

        MongoCollection<Document> rentals = getDatabase().getCollection("rentals");
        MongoCollection<Document> cars = getDatabase().getCollection("cars");
        MongoCollection<Document> payments = getDatabase().getCollection("payments");
        MongoCollection<Document> maintenance = getDatabase().getCollection("maintenanceRecords");

        List<Object> carIds = cars.find(new Document("location", location))
                .map(doc -> doc.getObjectId("_id"))
                .into(new java.util.ArrayList<>());

        if (carIds.isEmpty()) {
            return ResponseEntity.ok(List.of(new Document("message", "No cars found in the selected city.")));
        }

        List<Document> revenuePipeline = Arrays.asList(
            new Document("$match", new Document("carId", new Document("$in", carIds))),
            new Document("$lookup", new Document("from", "payments")
                .append("localField", "_id")
                .append("foreignField", "rentalId")
                .append("as", "payment")),
            new Document("$unwind", "$payment"),
            new Document("$group", new Document("_id", null)
                .append("totalRevenue", new Document("$sum", "$payment.amount")))
        );

        List<Document> revenueResults = rentals.aggregate(revenuePipeline).into(new java.util.ArrayList<>());

  
        List<Document> maintenancePipeline = Arrays.asList(
            new Document("$match", new Document("car_id", new Document("$in", carIds))),
            new Document("$group", new Document("_id", null)
                .append("totalMaintenanceCost", new Document("$sum", "$cost")))
        );

        List<Document> maintenanceResults = maintenance.aggregate(maintenancePipeline).into(new java.util.ArrayList<>());

        double revenue = revenueResults.isEmpty() ? 0 : toDouble(revenueResults.get(0).get("totalRevenue"));
        double maintenanceCost = maintenanceResults.isEmpty() ? 0 : toDouble(maintenanceResults.get(0).get("totalMaintenanceCost"));

        Document result = new Document("city", location)
                .append("totalRevenue", revenue)
                .append("totalMaintenanceCost", maintenanceCost);

        return ResponseEntity.ok(List.of(result));
    }

    // 🔧 Helper method to safely convert Object to Double
    private double toDouble(Object value) {
        if (value instanceof Number) {
            return ((Number) value).doubleValue();
        }
        try {
            return Double.parseDouble(value.toString());
        } catch (Exception e) {
            return 0.0;
        }
    }

    @GetMapping("/top-customers-by-city")
public ResponseEntity<List<Document>> getTopCustomersByCity(@RequestParam String location) {
    System.out.println(" [INSIGHTS] Top customers by city");
    System.out.println("Location: " + location);

    MongoCollection<Document> rentals = getDatabase().getCollection("rentals");

    List<Document> pipeline = Arrays.asList(
        new Document("$lookup", new Document("from", "cars")
            .append("localField", "carId")
            .append("foreignField", "_id")
            .append("as", "car")),
        new Document("$unwind", "$car"),
        new Document("$match", new Document("car.location", location)),

        new Document("$lookup", new Document("from", "payments")
            .append("localField", "_id")
            .append("foreignField", "rentalId")
            .append("as", "payment")),
        new Document("$unwind", "$payment"),

        new Document("$lookup", new Document("from", "customers")
            .append("localField", "customerId")
            .append("foreignField", "_id")
            .append("as", "customer")),
        new Document("$unwind", "$customer"),

        new Document("$sort", new Document("payment.amount", -1)),
        new Document("$limit", 3),

        new Document("$project", new Document("_id", 0)
            .append("firstName", "$customer.firstName")
            .append("lastName", "$customer.lastName")
            .append("amountPaid", "$payment.amount")
            .append("carModel", "$car.model"))
    );

    List<Document> results = rentals.aggregate(pipeline).into(new java.util.ArrayList<>());

    if (results.isEmpty()) {
        return ResponseEntity.ok(List.of(new Document("message", "No rentals found for the selected city.")));
    }

    System.out.println(" Top customers retrieved:");
    results.forEach(System.out::println);

    return ResponseEntity.ok(results);
}

@GetMapping("/model-revenue")
public ResponseEntity<?> getRevenueByCarModel(
        @RequestParam String model,
        @RequestParam String startDate,
        @RequestParam String endDate) {

    System.out.println(" [INSIGHTS] Revenue by model");
    System.out.println("Model: " + model);
    System.out.println("Range: " + startDate + " to " + endDate);

    Date start, end;
    try {
        start = Date.from(Instant.parse(startDate + "T00:00:00Z"));
        end = Date.from(Instant.parse(endDate + "T23:59:59Z"));
    } catch (DateTimeParseException e) {
        return ResponseEntity.badRequest().body(List.of(new Document("message", "Invalid date format")));
    }

    MongoCollection<Document> rentals = getDatabase().getCollection("rentals");

    List<Document> pipeline = Arrays.asList(
        new Document("$match", new Document("startDate", new Document("$gte", start))
            .append("endDate", new Document("$lte", end))),

        new Document("$lookup", new Document("from", "cars")
            .append("localField", "carId")
            .append("foreignField", "_id")
            .append("as", "car")),
        new Document("$unwind", "$car"),

        new Document("$match", new Document("car.model", model)),

        new Document("$lookup", new Document("from", "payments")
            .append("localField", "_id")
            .append("foreignField", "rentalId")
            .append("as", "payment")),
        new Document("$unwind", "$payment"),

        new Document("$group", new Document("_id", "$car.model")
            .append("totalRevenue", new Document("$sum", "$payment.amount"))
            .append("numberOfRentals", new Document("$sum", 1))),

        new Document("$project", new Document("_id", 0)
            .append("model", "$_id")
            .append("totalRevenue", 1)
            .append("numberOfRentals", 1))
    );

    List<Document> results = rentals.aggregate(pipeline).into(new java.util.ArrayList<>());

    if (results.isEmpty()) {
        return ResponseEntity.ok(List.of(new Document("message", "No revenue found for this model in given range.")));
    }

    return ResponseEntity.ok(results);
}
}