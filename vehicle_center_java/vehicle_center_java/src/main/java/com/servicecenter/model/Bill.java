package com.servicecenter.model;

public class Bill {
    private String invoiceId;
    private String bookingId;
    private String customerName;
    private String vehicleNo;
    private String serviceName;
    private double subtotal;
    private double taxAmount;
    private double totalAmount;

    public Bill(String invoiceId, String bookingId, String customerName, String vehicleNo, String serviceName, double subtotal, double taxAmount, double totalAmount) {
        this.invoiceId = invoiceId;
        this.bookingId = bookingId;
        this.customerName = customerName;
        this.vehicleNo = vehicleNo;
        this.serviceName = serviceName;
        this.subtotal = subtotal;
        this.taxAmount = taxAmount;
        this.totalAmount = totalAmount;
    }

    public String getInvoiceId() { return invoiceId; }
    public String getBookingId() { return bookingId; }
    public String getCustomerName() { return customerName; }
    public String getVehicleNo() { return vehicleNo; }
    public String getServiceName() { return serviceName; }
    public double getSubtotal() { return subtotal; }
    public double getTaxAmount() { return taxAmount; }
    public double getTotalAmount() { return totalAmount; }
}
