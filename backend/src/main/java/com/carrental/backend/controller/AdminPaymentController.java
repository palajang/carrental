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
@RequestMapping("/admin/payments")
public class AdminPaymentController {

    @Autowired
    private MongoClient mongoClient;

    private MongoDatabase getDatabase() {
        return mongoClient.getDatabase("carrentaldb");
    }

    private MongoCollection<Document> getPaymentCollection() {
        return getDatabase().getCollection("payments");
    }

    private MongoCollection<Document> getRentalCollection() {
        return getDatabase().getCollection("rentals");
    }

    private String getRentalDisplayId(ObjectId rentalId) {
        return rentalId != null ? rentalId.toHexString() : "Unknown";
    }

    private ObjectId getRentalObjectIdFromString(String rentalIdStr) {
        try {
            return new ObjectId(rentalIdStr);
        } catch (Exception e) {
            return null;
        }
    }

    private Date parseDateSafely(String input) {
        try {
            return new SimpleDateFormat("yyyy-MM-dd").parse(input);
        } catch (Exception e) {
            return null;
        }
    }

    @GetMapping
    public List<Document> getAllPayments() {
        List<Document> results = new ArrayList<>();
        for (Document doc : getPaymentCollection().find()) {
            Object rentalIdRaw = doc.get("rentalId");

            ObjectId rentalId = rentalIdRaw instanceof ObjectId ? (ObjectId) rentalIdRaw : null;
            doc.put("_id", doc.getObjectId("_id").toHexString());
            doc.put("rentalId", rentalId != null ? rentalId.toHexString() : rentalIdRaw.toString());

            results.add(doc);
        }
        System.out.println("✅ Retrieved payments: " + results.size());
        return results;
    }

    @PostMapping
    public ResponseEntity<?> insertPayment(@RequestBody Document data) {
        try {
            System.out.println("📥 Inserting payment: " + data.toJson());

            ObjectId rentalId = getRentalObjectIdFromString(data.getString("rentalId"));
            if (rentalId == null) {
                return ResponseEntity.badRequest().body("Invalid rentalId format.");
            }

            Double amount = Double.valueOf(data.get("amount").toString());
            String method = data.getString("paymentMethod");
            Date date = parseDateSafely(data.getString("paymentDate"));

            if (date == null) {
                return ResponseEntity.badRequest().body("Invalid date format. Use yyyy-MM-dd.");
            }

            Document doc = new Document()
                    .append("rentalId", rentalId)
                    .append("amount", amount)
                    .append("paymentMethod", method)
                    .append("paymentDate", date);

            getPaymentCollection().insertOne(doc);
            doc.put("_id", doc.getObjectId("_id").toHexString());
            doc.put("rentalId", rentalId.toHexString());

            System.out.println("✅ Payment inserted: " + doc.toJson());
            return ResponseEntity.ok(doc);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(500).body("Insert failed: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePayment(@PathVariable String id, @RequestBody Document data) {
        try {
            System.out.println("🛠️ Updating payment with ID: " + id);
            ObjectId paymentId = new ObjectId(id);

            ObjectId rentalId = getRentalObjectIdFromString(data.getString("rentalId"));
            if (rentalId == null) {
                return ResponseEntity.badRequest().body("Invalid rentalId format.");
            }

            Double amount = Double.valueOf(data.get("amount").toString());
            String method = data.getString("paymentMethod");
            Date date = parseDateSafely(data.getString("paymentDate"));
            if (date == null) {
                return ResponseEntity.badRequest().body("Invalid payment date format.");
            }

            Document update = new Document("$set", new Document()
                    .append("rentalId", rentalId)
                    .append("amount", amount)
                    .append("paymentMethod", method)
                    .append("paymentDate", date));

            getPaymentCollection().updateOne(new Document("_id", paymentId), update);
            System.out.println("✅ Payment updated successfully");
            return ResponseEntity.ok("Updated successfully");
        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Update failed: " + e.getMessage());
            return ResponseEntity.status(500).body("Update failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePayment(@PathVariable String id) {
        try {
            ObjectId objectId = new ObjectId(id);
            getPaymentCollection().deleteOne(new Document("_id", objectId));
            System.out.println("🗑️ Payment deleted with ID: " + id);
            return ResponseEntity.ok("Deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Delete failed: " + e.getMessage());
        }
    }
}