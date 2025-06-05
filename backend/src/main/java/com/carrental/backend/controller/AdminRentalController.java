package com.carrental.backend.controller;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

@RestController
@RequestMapping("/admin/rentals")
public class AdminRentalController {

    @Autowired
    private MongoClient mongoClient;

    private MongoDatabase getDatabase() {
        return mongoClient.getDatabase("carrentaldb");
    }

    private MongoCollection<Document> getRentalCollection() {
        return getDatabase().getCollection("rentals");
    }

    private MongoCollection<Document> getCarCollection() {
        return getDatabase().getCollection("cars");
    }

    private MongoCollection<Document> getCustomerCollection() {
        return getDatabase().getCollection("customers");
    }

    private ObjectId getCarIdByModel(String model) {
        Document doc = getCarCollection().find(new Document("model", model)).first();
        return doc != null ? doc.getObjectId("_id") : null;
    }

    private String getCarModelById(ObjectId id) {
        Document doc = getCarCollection().find(new Document("_id", id)).first();
        return doc != null ? doc.getString("model") : "Unknown";
    }

    private ObjectId getCustomerIdByUsername(String username) {
        Document doc = getCustomerCollection().find(new Document("username", username)).first();
        return doc != null ? doc.getObjectId("_id") : null;
    }

    private String getCustomerUsernameById(ObjectId id) {
        Document doc = getCustomerCollection().find(new Document("_id", id)).first();
        return doc != null ? doc.getString("username") : "Unknown";
    }

    @GetMapping
    public List<Document> getAllRentals() {
        List<Document> results = new ArrayList<>();
        for (Document doc : getRentalCollection().find()) {
            ObjectId carId = doc.getObjectId("carId");
            ObjectId customerId = doc.getObjectId("customerId");
            doc.put("_id", doc.getObjectId("_id").toHexString());
            doc.put("car_model", getCarModelById(carId));
            doc.put("customer_name", getCustomerUsernameById(customerId));
            doc.remove("carId");
            doc.remove("customerId");
            results.add(doc);
        }
        System.out.println("📦 Retrieved rentals: " + results.size());
        return results;
    }

    @PostMapping
    public ResponseEntity<?> insertRental(@RequestBody Document data) {
        try {
            System.out.println("📥 Inserting rental: " + data.toJson());

            String carModel = data.getString("car_model");
            String customerName = data.getString("customer_name");
            String startDateStr = data.getString("startDate");
            String endDateStr = data.getString("endDate");
            String rentalPeriodStr = data.getString("rental_period");

            System.out.println("🔍 Extracted fields - car: " + carModel + ", customer: " + customerName +
                    ", start: " + startDateStr + ", end: " + endDateStr + ", period: " + rentalPeriodStr);

            ObjectId carId = getCarIdByModel(carModel);
            ObjectId customerId = getCustomerIdByUsername(customerName);

            if (carId == null) {
                System.err.println("❌ Car model not found: " + carModel);
                return ResponseEntity.badRequest().body("Car model not found: " + carModel);
            }
            if (customerId == null) {
                System.err.println("❌ Customer username not found: " + customerName);
                return ResponseEntity.badRequest().body("Customer not found: " + customerName);
            }

            int rentalPeriod = Integer.parseInt(rentalPeriodStr);
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date startDate = sdf.parse(startDateStr);
            Date endDate = sdf.parse(endDateStr);

            Document doc = new Document()
                    .append("carId", carId)
                    .append("customerId", customerId)
                    .append("startDate", startDate)
                    .append("endDate", endDate)
                    .append("rental_period", rentalPeriod);

            getRentalCollection().insertOne(doc);
            System.out.println("✅ Rental inserted: " + doc.toJson());
            return ResponseEntity.ok(doc);

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Insert failed: " + e.getMessage());
            return ResponseEntity.status(500).body("Insert failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRental(@PathVariable String id) {
        try {
            ObjectId objectId = new ObjectId(id);
            getRentalCollection().deleteOne(new Document("_id", objectId));
            return ResponseEntity.ok("Deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Delete failed: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRental(@PathVariable String id, @RequestBody Document data) {
        try {
            System.out.println("🔧 Updating rental with ID: " + id);
            ObjectId objectId = new ObjectId(id);

            ObjectId carId = getCarIdByModel(data.getString("car_model"));
            ObjectId customerId = getCustomerIdByUsername(data.getString("customer_name"));

            if (carId == null || customerId == null) {
                return ResponseEntity.badRequest().body("Invalid car model or customer username");
            }

            int rentalPeriod = Integer.parseInt(data.getString("rental_period"));
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date start = sdf.parse(data.getString("startDate"));
            Date end = sdf.parse(data.getString("endDate"));

            Document update = new Document("$set", new Document()
                    .append("carId", carId)
                    .append("customerId", customerId)
                    .append("startDate", start)
                    .append("endDate", end)
                    .append("rental_period", rentalPeriod));

            getRentalCollection().updateOne(new Document("_id", objectId), update);
            System.out.println("✅ Rental updated: ID " + id);
            return ResponseEntity.ok("Updated successfully");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Update failed: " + e.getMessage());
            return ResponseEntity.status(500).body("Update failed: " + e.getMessage());
        }
    }
}