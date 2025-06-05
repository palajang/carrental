package com.carrental.backend.controller;

import java.text.ParseException;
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
@RequestMapping("/admin/maintenanceRecords")
public class AdminMaintenanceController {

    @Autowired
    private MongoClient mongoClient;

    private MongoDatabase getDatabase() {
        return mongoClient.getDatabase("carrentaldb");
    }

    private MongoCollection<Document> getMaintenanceCollection() {
        return getDatabase().getCollection("maintenanceRecords");
    }

    private MongoCollection<Document> getCarCollection() {
        return getDatabase().getCollection("cars");
    }

    private String getCarModelById(ObjectId carId) {
        Document carDoc = getCarCollection().find(new Document("_id", carId)).first();
        return carDoc != null ? carDoc.getString("model") : "Unknown";
    }

    private ObjectId getCarIdByModel(String model) {
        Document carDoc = getCarCollection().find(new Document("model", model)).first();
        return carDoc != null ? carDoc.getObjectId("_id") : null;
    }

    private Date parseDateSafe(String dateStr) throws ParseException {
        if (dateStr == null || dateStr.isEmpty()) return null;
        return new SimpleDateFormat("yyyy-MM-dd").parse(dateStr);
    }

    @GetMapping
    public List<Document> getAllRecords() {
        List<Document> results = new ArrayList<>();
        for (Document doc : getMaintenanceCollection().find()) {
            ObjectId carId = doc.getObjectId("car_id");
            doc.put("_id", doc.getObjectId("_id").toHexString());
            doc.put("car_model", getCarModelById(carId));
            doc.remove("car_id");
            results.add(doc);
        }
        System.out.println("✅ Fetched maintenance records: " + results.size());
        return results;
    }

    @PostMapping
    public ResponseEntity<?> insertMaintenanceRecord(@RequestBody Document data) {
        try {
            System.out.println("📥 Inserting maintenance record: " + data.toJson());

            ObjectId carId = getCarIdByModel(data.getString("car_model"));
            if (carId == null) {
                System.err.println("❌ Car model not found: " + data.getString("car_model"));
                return ResponseEntity.badRequest().body("Car model not found: " + data.getString("car_model"));
            }

            Date maintenanceDate = parseDateSafe(data.getString("maintenance_date"));
            Date nextDueDate = parseDateSafe(data.getString("next_due_date"));

            double cost = data.containsKey("cost") ? data.get("cost") instanceof Number
                    ? ((Number) data.get("cost")).doubleValue() : Double.parseDouble(data.getString("cost")) : 0;

            Document doc = new Document()
                    .append("car_id", carId)
                    .append("maintenance_date", maintenanceDate)
                    .append("maintenance_type", data.getString("maintenance_type"))
                    .append("next_due_date", nextDueDate)
                    .append("cost", cost);

            getMaintenanceCollection().insertOne(doc);
            doc.put("_id", doc.getObjectId("_id").toHexString());
            doc.put("car_model", data.getString("car_model"));
            doc.remove("car_id");

            System.out.println("✅ Inserted: " + doc.toJson());
            return ResponseEntity.ok(doc);

        } catch (Exception e) {
            System.err.println("❌ Insert failed: " + e.getMessage());
            return ResponseEntity.status(500).body("Insert failed: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRecord(@PathVariable String id, @RequestBody Document data) {
        try {
            System.out.println("🔧 Updating maintenance record with ID: " + id);
            ObjectId objectId = new ObjectId(id);

            ObjectId carId = getCarIdByModel(data.getString("car_model"));
            if (carId == null) {
                System.err.println("❌ Car model not found: " + data.getString("car_model"));
                return ResponseEntity.badRequest().body("Car model not found: " + data.getString("car_model"));
            }

            Date maintenanceDate = parseDateSafe(data.getString("maintenance_date"));
            Date nextDueDate = parseDateSafe(data.getString("next_due_date"));
            double cost = data.containsKey("cost") ? data.get("cost") instanceof Number
                    ? ((Number) data.get("cost")).doubleValue() : Double.parseDouble(data.getString("cost")) : 0;

            Document update = new Document("$set", new Document()
                    .append("car_id", carId)
                    .append("maintenance_date", maintenanceDate)
                    .append("maintenance_type", data.getString("maintenance_type"))
                    .append("next_due_date", nextDueDate)
                    .append("cost", cost));

            getMaintenanceCollection().updateOne(new Document("_id", objectId), update);
            System.out.println("✅ Updated successfully");
            return ResponseEntity.ok("Updated successfully");

        } catch (Exception e) {
            System.err.println("❌ Update failed: " + e.getMessage());
            return ResponseEntity.status(500).body("Update failed: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRecord(@PathVariable String id) {
        try {
            System.out.println("🗑️ Deleting maintenance record with ID: " + id);
            ObjectId objectId = new ObjectId(id);
            getMaintenanceCollection().deleteOne(new Document("_id", objectId));
            System.out.println("✅ Deleted successfully");
            return ResponseEntity.ok("Deleted successfully");
        } catch (Exception e) {
            System.err.println("❌ Delete failed: " + e.getMessage());
            return ResponseEntity.status(500).body("Delete failed: " + e.getMessage());
        }
    }
}