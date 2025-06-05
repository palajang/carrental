package com.carrental.backend.controller;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.Document;
import org.bson.types.ObjectId;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import static com.mongodb.client.model.Sorts.descending;

@RestController
@RequestMapping("/customer/rentals")
@CrossOrigin(origins = "http://localhost:3000")
public class CustomerRentalController {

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

    private MongoCollection<Document> getPaymentCollection() {
        return getDatabase().getCollection("payments");
    }

    private String getCarModelById(String carIdStr) {
        try {
            ObjectId carId = new ObjectId(carIdStr);
            Document carDoc = getCarCollection().find(Filters.eq("_id", carId)).first();
            if (carDoc != null) {
                return carDoc.getString("model");
            } else {
                System.out.println("⚠️ Car not found for ID: " + carIdStr);
                return "Unknown Car";
            }
        } catch (Exception e) {
            System.out.println("❌ Invalid carId format: " + carIdStr);
            return "Invalid Car ID";
        }
    }

    private Double getPaymentAmountByRentalId(ObjectId rentalId) {
        String rentalIdStr = rentalId.toHexString();
        System.out.println("🔍 Looking for payment with rentalId: " + rentalIdStr);

        Document paymentDoc = getPaymentCollection()
                .find(Filters.eq("rentalId", rentalIdStr))
                .first();

        if (paymentDoc != null) {
            System.out.println("💰 Payment found for rentalId " + rentalIdStr + ": " + paymentDoc.toJson());
            Number amt = paymentDoc.get("amount", Number.class);
            return amt != null ? amt.doubleValue() : null;
        } else {
            System.out.println("⚠️ No payment found for rentalId: " + rentalIdStr);
            return null;
        }
    }

    @GetMapping("/{customerId}")
    public ResponseEntity<List<Document>> getRentalsForCustomer(@PathVariable String customerId) {
        List<Document> rentalHistory = new ArrayList<>();
        System.out.println("📨 Fetching rental history for customer ID: " + customerId);

        try {
            // ✅ Correct field name: "customer_id" as string
            FindIterable<Document> rentals = getRentalCollection()
                    .find(Filters.eq("customer_id", customerId))
                    .sort(descending("startDate"));

            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            int count = 0;

            for (Document doc : rentals) {
                ObjectId rentalId = doc.getObjectId("_id");
                String carIdStr = doc.getString("car_id"); 

                System.out.println("➡️ Processing rental ID: " + rentalId);

                String model = carIdStr != null ? getCarModelById(carIdStr) : "Unknown Car";
                Double amount = getPaymentAmountByRentalId(rentalId);

                Date start = doc.getDate("startDate");
                Date end = doc.getDate("endDate");

                int rentalPeriod = 0;
                if (start != null && end != null) {
                    long diff = end.getTime() - start.getTime();
                    rentalPeriod = (int) (diff / (1000 * 60 * 60 * 24));
                }

                Document result = new Document();
                result.put("car_model", model);
                result.put("amount", amount != null ? amount : "N/A");
                result.put("startDate", start != null ? sdf.format(start) : "N/A");
                result.put("endDate", end != null ? sdf.format(end) : "N/A");
                result.put("rental_period", rentalPeriod > 0 ? rentalPeriod : "N/A");

                rentalHistory.add(result);
                count++;
            }

            System.out.println("✅ Total rentals returned: " + count);
            return ResponseEntity.ok(rentalHistory);

        } catch (Exception e) {
            System.err.println("❌ Exception while fetching rental history: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.status(500).body(new ArrayList<>());
        }
    }
}