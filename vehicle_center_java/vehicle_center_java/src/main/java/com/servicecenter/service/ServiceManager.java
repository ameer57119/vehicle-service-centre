package com.servicecenter.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.servicecenter.model.Bill;
import com.servicecenter.model.Booking;
import com.servicecenter.model.ServiceItem;

import java.io.*;
import java.lang.reflect.Type;
import java.util.*;

public class ServiceManager {
    private static final String DATA_FILE = "data_bookings.json";
    private List<Booking> bookings = new ArrayList<>();
    private List<ServiceItem> catalog = new ArrayList<>();
    private Gson gson = new Gson();

    public ServiceManager() {
        // Initialize Service Catalog (Collections)
        catalog.add(new ServiceItem("S101", "Full Engine Synthetic Oil Change", "Maintenance", 65.00));
        catalog.add(new ServiceItem("S102", "Complete Brake Pad & Rotor Inspection", "Brakes", 120.00));
        catalog.add(new ServiceItem("S103", "4-Wheel Computerized Alignment", "Tires", 85.00));
        catalog.add(new ServiceItem("S104", "AC Evaporator & Sanitization Service", "AC System", 50.00));

        loadFromFile();
    }

    // Persistence: File Reading with Exception Handling
    private void loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) return;

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            Type listType = new TypeToken<ArrayList<Booking>>() {}.getType();
            List<Booking> loaded = gson.fromJson(reader, listType);
            if (loaded != null) {
                this.bookings = loaded;
            }
        } catch (IOException e) {
            System.err.println("File I/O Error reading bookings: " + e.getMessage());
        }
    }

    // Persistence: File Writing with Exception Handling
    private void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FILE))) {
            gson.toJson(this.bookings, writer);
        } catch (IOException e) {
            System.err.println("File I/O Error saving bookings: " + e.getMessage());
        }
    }

    // Validation & Business Logic
    public Booking addBooking(String customerName, String vehicleNo, String serviceId) throws Exception {
        if (customerName == null || customerName.trim().isEmpty() ||
            vehicleNo == null || vehicleNo.trim().isEmpty() ||
            serviceId == null || serviceId.trim().isEmpty()) {
            throw new IllegalArgumentException("Validation Failed: All fields are required.");
        }

        String bookingId = "BK-" + (1000 + new Random().nextInt(9000));
        Booking booking = new Booking(bookingId, customerName, vehicleNo, serviceId);
        bookings.add(booking);
        saveToFile();
        return booking;
    }

    // Searching Algorithm (Filter by title or category)
    public List<ServiceItem> searchCatalog(String query) {
        if (query == null || query.trim().isEmpty()) return catalog;
        String q = query.toLowerCase();
        List<ServiceItem> results = new ArrayList<>();
        for (ServiceItem item : catalog) {
            if (item.getTitle().toLowerCase().contains(q) || item.getCategory().toLowerCase().contains(q)) {
                results.add(item);
            }
        }
        return results;
    }

    // Sorting Algorithm (Sort by date created - newest first)
    public List<Booking> getSortedBookings() {
        List<Booking> sortedList = new ArrayList<>(bookings);
        sortedList.sort((a, b) -> b.getCreatedAt().compareTo(a.getCreatedAt()));
        return sortedList;
    }

    // Billing Logic (Tax calculation)
    public Bill generateBill(String bookingId) throws Exception {
        Booking booking = bookings.stream()
                .filter(b -> b.getId().equalsIgnoreCase(bookingId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("Booking ID not found: " + bookingId));

        ServiceItem item = catalog.stream()
                .filter(s -> s.getId().equalsIgnoreCase(booking.getServiceId()))
                .findFirst()
                .orElse(new ServiceItem("S000", "General Repair Service", "General", 50.00));

        double subtotal = item.getPrice();
        double tax = subtotal * 0.18; // 18% Tax
        double total = subtotal + tax;

        return new Bill("INV-" + System.currentTimeMillis(), booking.getId(), booking.getCustomerName(),
                booking.getVehicleNo(), item.getTitle(), subtotal, tax, total);
    }
}
