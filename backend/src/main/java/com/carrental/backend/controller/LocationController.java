package com.carrental.backend.controller;

import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

@RestController
@RequestMapping("/admin/locations")
public class LocationController {

    @Autowired
    private MongoClient mongoClient;

    private MongoCollection<Document> getLocationCollection() {
        MongoDatabase db = mongoClient.getDatabase("carrentaldb");
        return db.getCollection("locations");
    }

    /**
     * Returns a list of distinct city names from the locations collection.
     */
    @GetMapping("/cities")
    public ResponseEntity<List<String>> getCities() {
        try {
            List<String> cities = new ArrayList<>();
            getLocationCollection().distinct("city", String.class).into(cities);
            System.out.println("✅ Retrieved cities: " + cities);
            return ResponseEntity.ok(cities);
        } catch (Exception e) {
            System.err.println("❌ Failed to fetch cities: " + e.getMessage());
            return ResponseEntity.status(500).body(new ArrayList<>());
        }
    }
}