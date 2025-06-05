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
@RequestMapping("/admin/locations")
public class AdminLocationController {

    @Autowired
    private MongoClient mongoClient;

    private MongoCollection<Document> getLocationCollection() {
        MongoDatabase db = mongoClient.getDatabase("carrentaldb");
        return db.getCollection("locations");
    }

    @GetMapping
    public List<Document> getAllLocations() {
        List<Document> locations = new ArrayList<>();
        for (Document doc : getLocationCollection().find()) {
            doc.put("_id", doc.getObjectId("_id").toHexString());
            locations.add(doc);
        }
        return locations;
    }

    @PostMapping
    public ResponseEntity<?> insertLocation(@RequestBody Document locationData) {
        Document doc = new Document()
                .append("city", locationData.getString("city"))
                .append("state", locationData.getString("state"))
                .append("zip", locationData.getString("zip"));

        getLocationCollection().insertOne(doc);
        doc.put("_id", doc.getObjectId("_id").toHexString());
        return ResponseEntity.ok(doc);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateLocation(@PathVariable String id, @RequestBody Document locationData) {
        try {
            ObjectId objectId = new ObjectId(id);
            Document query = new Document("_id", objectId);

            Document updateFields = new Document()
                    .append("city", locationData.getString("city"))
                    .append("state", locationData.getString("state"))
                    .append("zip", locationData.getString("zip"));

            Document update = new Document("$set", updateFields);

            getLocationCollection().updateOne(query, update);
            return ResponseEntity.ok("Updated successfully");

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ID format");
        } catch (Exception e) {
            return ResponseEntity.status(500).body("Update failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteLocation(@PathVariable String id) {
        try {
            Document query = new Document("_id", new ObjectId(id));
            getLocationCollection().deleteOne(query);
            return ResponseEntity.ok("Deleted successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ID format");
        }
    }
}
