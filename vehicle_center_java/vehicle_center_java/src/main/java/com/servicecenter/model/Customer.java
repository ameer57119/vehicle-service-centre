package com.servicecenter.model;

public class Customer extends User {
    private String phone;

    public Customer(String id, String name, String email, String phone) {
        super(id, name, email, "Customer");
        this.phone = phone;
    }

    public String getPhone() { return phone; }
}
