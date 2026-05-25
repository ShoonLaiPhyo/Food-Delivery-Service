package com.example.fooddeliveryservice;

public class PaymentOrder {
    private int transactionId;
    private String referenceNo;
    private double amount;
    private String phone;
    private String createdAt;
    private String items;
    private String address;
    private String restaurantName;

    // Constructor
    public PaymentOrder() {}


    public int getTransactionId() { return transactionId; }
    public String getReferenceNo() { return referenceNo; }
    public double getAmount() { return amount; }
    public String getPhone() { return phone; }
    public String getCreatedAt() { return createdAt; }
    public String getItems() { return items; }
    public String getAddress() { return address; }
    public String getRestaurantName() { return restaurantName; }


    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }
    public void setReferenceNo(String referenceNo) { this.referenceNo = referenceNo; }
    public void setAmount(double amount) { this.amount = amount; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public void setItems(String items) { this.items = items; }
    public void setAddress(String address) { this.address = address; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
}