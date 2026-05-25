package com.example.fooddeliveryservice;

import com.mysql.cj.conf.StringProperty;
import javafx.beans.property.SimpleStringProperty;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class TransactionItem {
    private int transactionId;
    private int userorderId;
    private int restaurantId;
    private int agentId;
    private String itemName;
    private String restaurantName;
    private int quantity;
    private double subtotal;
    private double deliFee;
    private String address;
    private String phone;
    private String status;
    private double restaurantLat;
    private double restaurantLng;
    private LocalDateTime assignedDate;
    private String formattedDate;
    private boolean selected;
    private final SimpleStringProperty paymentMethod = new SimpleStringProperty();
//    private boolean selected = false;

    private String paymentReferenceNo;
    private String paymentStatus = "pending";

    public TransactionItem(int transactionId, int userorderId, int restaurantId, String itemName, int quantity, double subtotal, double deliFee, String address, String phone, String status,String paymentMethod, double restaurantLat, double restaurantLng, int agentId) {
        this.transactionId = transactionId;
        this.userorderId = userorderId;
        this.restaurantId = restaurantId;
        this.itemName = itemName;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.deliFee = deliFee;
        this.address = address;
        this.phone = phone;
        this.status = status;
        this.setPaymentMethod(paymentMethod);
        this.restaurantLat = restaurantLat;
        this.restaurantLng = restaurantLng;
        this.agentId = agentId;
    }

    // Simple boolean

    public boolean isSelected() {
        return selected;
    }

    public void setSelected(boolean selected) {
        this.selected = selected;
        System.out.println("TransactionItem.setSelected called: " + selected); // Debug
    }


    // ========== CONSTRUCTORS ==========

    // Constructor 1: Full constructor (14 arguments) - Delivery History အတွက်
    public TransactionItem(int transactionId, int userorderId, int restaurantId,
                           String itemName, String restaurantName, int quantity,
                           double subtotal, double deliFee, String address,
                           String phone, String status, double restaurantLat,
                           double restaurantLng, int agentId) {
        this.transactionId = transactionId;
        this.userorderId = userorderId;
        this.restaurantId = restaurantId;
        this.itemName = itemName;
        this.restaurantName = restaurantName;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.deliFee = deliFee;
        this.address = address;
        this.phone = phone;
        this.status = status;
        this.restaurantLat = restaurantLat;
        this.restaurantLng = restaurantLng;
        this.agentId = agentId;
    }

    // Constructor 2: Without lat/lng (12 arguments) - User Order History အတွက်
    public TransactionItem(int transactionId, int userorderId, int restaurantId,
                           String itemName, String restaurantName, int quantity,
                           double subtotal, double deliFee, String address,
                           String phone, String status, int agentId) {
        this(transactionId, userorderId, restaurantId, itemName, restaurantName,
                quantity, subtotal, deliFee, address, phone, status, 0.0, 0.0, agentId);
    }

    // Constructor 3: Simple constructor (for backward compatibility)
    public TransactionItem(int transactionId, String itemName, String restaurantName,
                           int quantity, double subtotal, String address,
                           String phone, String status, double restaurantLat,
                           double restaurantLng, double deliFee) {
        this(transactionId, 0, 0, itemName, restaurantName, quantity,
                subtotal, deliFee, address, phone, status, restaurantLat, restaurantLng, 0);
    }

    // Constructor 4: Without coordinates
    public TransactionItem(int transactionId, String itemName, String restaurantName,
                           int quantity, double subtotal, double deliFee,
                           String address, String phone, String status) {
        this(transactionId, 0, 0, itemName, restaurantName, quantity,
                subtotal, deliFee, address, phone, status, 0.0, 0.0, 0);
    }

    public TransactionItem(int id, String itemName, String resName, int quantity, double price, String address, String phone, String status, double restaurantLat, double restaurantLng) {
        this(id, itemName, resName, quantity,price,
                address, phone, status, restaurantLat, restaurantLng, 0);
    }

    // ========== GETTERS ==========

    public int getTransactionId() { return transactionId; }
    public int getUserorderId() { return userorderId; }
    public int getRestaurantId() { return restaurantId; }
    public int getAgentId() { return agentId; }
    public String getItemName() { return itemName; }
    public String getRestaurantName() { return restaurantName; }
    public int getQuantity() { return quantity; }
    public double getSubtotal() { return subtotal; }
    public double getDeliFee() { return deliFee; }
    public String getAddress() { return address; }
    public String getPhone() { return phone; }
    public String getStatus() { return status; }
    public double getRestaurantLat() { return restaurantLat; }
    public double getRestaurantLng() { return restaurantLng; }
    public LocalDateTime getAssignedDate() { return assignedDate; }
    public String getFormattedDate() { return formattedDate != null ? formattedDate : "-"; }

    public double getDeliveryFee() {
        return deliFee;
    }

    // Total amount
    public double getTotalAmount() {
        return subtotal + deliFee;
    }

    // ========== SETTERS ==========

    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }
    public void setUserorderId(int userorderId) { this.userorderId = userorderId; }
    public void setRestaurantId(int restaurantId) { this.restaurantId = restaurantId; }
    public void setAgentId(int agentId) { this.agentId = agentId; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public void setDeliFee(double deliFee) { this.deliFee = deliFee; }
    public void setAddress(String address) { this.address = address; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setStatus(String status) { this.status = status; }
    public void setRestaurantLat(double restaurantLat) { this.restaurantLat = restaurantLat; }
    public void setRestaurantLng(double restaurantLng) { this.restaurantLng = restaurantLng; }

//    public void setAssignedDate(LocalDateTime assignedDate) {
//        this.assignedDate = assignedDate;
//        if (assignedDate != null) {
//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
//            this.formattedDate = assignedDate.format(formatter);
//        } else {
//            this.formattedDate = "-";
//        }
//    }

    public void setAssignedDate(LocalDateTime assignedDate) {
        this.assignedDate = assignedDate;
        if (assignedDate != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
            this.formattedDate = assignedDate.format(formatter);
        }
    }

    @Override
    public String toString() {
        return "TransactionItem{" +
                "transactionId=" + transactionId +
                ", itemName='" + itemName + '\'' +
                ", restaurantName='" + restaurantName + '\'' +
                ", quantity=" + quantity +
                ", subtotal=" + subtotal +
                ", status='" + status + '\'' +
                '}';
    }

    public String getPaymentMethod() {
        return paymentMethod.get();
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod.set(paymentMethod);
    }

    public SimpleStringProperty paymentMethodProperty() {
        return paymentMethod;
    }
}