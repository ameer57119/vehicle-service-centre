package com.servicecenter.model;

public class ServiceItem {
    private String id;
    private String title;
    private String category;
    private double price;

    public ServiceItem(String id, String title, String category, double price) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.price = price;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public double getPrice() { return price; }
}
