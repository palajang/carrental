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

import com.carrental.backend.model.Car;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;

@RestController
@RequestMapping("/admin/cars")
public class AdminCarController {

    @Autowired
    private MongoClient mongoClient;

    private MongoCollection<Document> getCarCollection() {
        MongoDatabase db = mongoClient.getDatabase("carrentaldb");
        return db.getCollection("cars");
    }

    @GetMapping
    public List<Document> getAllCars() {
        List<Document> cars = new ArrayList<>();
        for (Document doc : getCarCollection().find()) {
            ObjectId objectId = doc.getObjectId("_id");
            doc.put("_id", objectId.toHexString());  
            cars.add(doc);
        }
        return cars;
    }

    @PostMapping
    public ResponseEntity<?> insertCar(@RequestBody Car car) {
        Document doc = new Document()
                .append("model", car.getModel())
                .append("pricePerDay", car.getPricePerDay())
                .append("location", car.getLocation())
                .append("imageName", car.getImageName());

        getCarCollection().insertOne(doc);
        doc.put("_id", doc.getObjectId("_id").toHexString());  
        return ResponseEntity.ok(doc);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateCar(@PathVariable String id, @RequestBody Car car) {
        try {
            System.out.println(" Updating car with ID: " + id);
            ObjectId objectId = new ObjectId(id);

            Document query = new Document("_id", objectId);
            Document update = new Document("$set", new Document()
                    .append("model", car.getModel())
                    .append("pricePerDay", car.getPricePerDay())
                    .append("location", car.getLocation())
                    .append("imageName", car.getImageName()));

            getCarCollection().updateOne(query, update);
            return ResponseEntity.ok("Updated successfully");

        } catch (IllegalArgumentException e) {
            System.err.println("❌ Invalid ObjectId format: " + id);
            return ResponseEntity.badRequest().body("Invalid ID format");
        } catch (Exception e) {
            System.err.println("❌ Error during update: " + e.getMessage());
            return ResponseEntity.status(500).body("Update failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCar(@PathVariable String id) {
        try {
            Document query = new Document("_id", new ObjectId(id));
            getCarCollection().deleteOne(query);
            return ResponseEntity.ok("Deleted successfully");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid ID format");
        }
    }
}