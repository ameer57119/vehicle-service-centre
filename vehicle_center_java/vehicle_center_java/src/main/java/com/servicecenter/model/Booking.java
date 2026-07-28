package com.servicecenter.model;

import java.time.LocalDateTime;

public class Booking {
    private String id;
    private String customerName;
    private String vehicleNo;
    private String serviceId;
    private String status;
    private String createdAt;

    public Booking(String id, String customerName, String vehicleNo, String serviceId) {
        this.id = id;
        this.customerName = customerName;
        this.vehicleNo = vehicleNo;
        this.serviceId = serviceId;
        this.status = "Pending";
        this.createdAt = LocalDateTime.now().toString();
    }

    public String getId() { return id; }
    public String getCustomerName() { return customerName; }
    public String getVehicleNo() { return vehicleNo; }
    public String getServiceId() { return serviceId; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
}
