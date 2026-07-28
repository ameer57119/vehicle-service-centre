package com.servicecenter;

import com.google.gson.Gson;
import com.servicecenter.model.Bill;
import com.servicecenter.model.Booking;
import com.servicecenter.model.ServiceItem;
import com.servicecenter.service.ServiceManager;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static spark.Spark.*;

public class MainApplication {
    public static void main(String[] args) {
        port(8080);
        staticFiles.location("/public");

        ServiceManager manager = new ServiceManager();
        Gson gson = new Gson();

        // 1. Search Service Catalog API
        get("/api/catalog", (req, res) -> {
            res.type("application/json");
            String search = req.queryParams("search");
            List<ServiceItem> items = manager.searchCatalog(search);
            return gson.toJson(items);
        });

        // 2. Create Booking API
        post("/api/bookings", (req, res) -> {
            res.type("application/json");
            Map<String, String> body = gson.fromJson(req.body(), Map.class);
            Map<String, Object> response = new HashMap<>();

            try {
                Booking newBooking = manager.addBooking(
                        body.get("customerName"),
                        body.get("vehicleNo"),
                        body.get("serviceId")
                );
                response.put("success", true);
                response.put("booking", newBooking);
                res.status(201);
            } catch (Exception e) {
                response.put("success", false);
                response.put("error", e.getMessage());
                res.status(400);
            }
            return gson.toJson(response);
        });

        // 3. Get Sorted Bookings API
        get("/api/bookings", (req, res) -> {
            res.type("application/json");
            return gson.toJson(manager.getSortedBookings());
        });

        // 4. Generate Billing API
        get("/api/billing/:bookingId", (req, res) -> {
            res.type("application/json");
            Map<String, Object> response = new HashMap<>();

            try {
                String bookingId = req.params(":bookingId");
                Bill bill = manager.generateBill(bookingId);
                response.put("success", true);
                response.put("bill", bill);
            } catch (Exception e) {
                response.put("success", false);
                response.put("error", e.getMessage());
                res.status(404);
            }
            return gson.toJson(response);
        });

        System.out.println("=================================================");
        System.out.println("🚗 Vehicle Service Center (Java Edition) Running!");
        System.out.println("🌐 Open in Browser: http://localhost:8080");
        System.out.println("=================================================");
    }
}
