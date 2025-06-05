package com.carrental.backend.controller;

import java.util.ArrayList;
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
@RequestMapping("/admin/customers")
public class AdminCustomerController {

    @Autowired
    private MongoClient mongoClient;

    private MongoCollection<Document> getCustomerCollection() {
        MongoDatabase db = mongoClient.getDatabase("carrentaldb");
        return db.getCollection("customers");
    }

    @GetMapping
    public List<Document> getAllCustomers() {
        List<Document> customers = new ArrayList<>();
        for (Document doc : getCustomerCollection().find()) {
            doc.put("_id", doc.getObjectId("_id").toHexString());
            customers.add(doc);
        }
        return customers;
    }

    @PostMapping
    public ResponseEntity<?> insertCustomer(@RequestBody Document customerData) {
        Document doc = new Document()
                .append("firstName", customerData.getString("firstName"))
                .append("lastName", customerData.getString("lastName"))
                .append("username", customerData.getString("username"))
                .append("email", customerData.getString("email"))
                .append("password", customerData.getString("password"))
                .append("driversLicense", customerData.getString("driversLicense"))
                .append("phoneNumber", customerData.getString("phoneNumber"));

        getCustomerCollection().insertOne(doc);
        doc.put("_id", doc.getObjectId("_id").toHexString());
        return ResponseEntity.ok(doc);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCustomer(@PathVariable String id, @RequestBody Document customerData) {
        try {
            ObjectId objectId = new ObjectId(id);

            Document query = new Document("_id", objectId);
            Document updateFields = new Document()
                    .append("firstName", customerData.getString("firstName"))
                    .append("lastName", customerData.getString("lastName"))
                    .append("username", customerData.getString("username"))
                    .append("email", customerData.getString("email"))
                    .append("password", customerData.getString("password"))
                    .append("driversLicense", customerData.getString("driversLicense"))
                    .append("phoneNumber", customerData.getString("phoneNumber"));

            Document update = new Document("$set", updateFields);

            getCustomerCollection().updateOne(query, update);
            return ResponseEntity.ok("Updated successfully");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ID format");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Update failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCustomer(@PathVariable String id) {
        try {
            Document query = new Document("_id", new ObjectId(id));
            getCustomerCollection().deleteOne(query);
            return ResponseEntity.ok("Deleted successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ID format");
        }
    }
}