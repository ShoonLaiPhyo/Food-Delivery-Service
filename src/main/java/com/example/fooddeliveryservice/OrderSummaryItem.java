package com.example.fooddeliveryservice;

import java.security.Timestamp;


public class OrderSummaryItem {
    private int orderId;
    private String itemName;
    private String restaurantName;
    private int quantity;
    private double subtotal;
    private String address;
    private String phone;
    private String deliveryFee;
    private double restaurantLat;
    private double restaurantLng;
    private double deliveryFeeAmount;

    // ✅ Payment fields
    private String paymentStatus;
    private String paymentMethod;
    private String paymentReferenceNo;

    private String orderDate;
    private Timestamp orderTimestamp;

    public String getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(String orderDate) {
        this.orderDate = orderDate;
    }

    public Timestamp getOrderTimestamp() {
        return orderTimestamp;
    }


    public void setOrderTimestamp(Timestamp orderTimestamp) {
        this.orderTimestamp = orderTimestamp;
        if (orderTimestamp != null) {
            // Format: 2024-01-15 14:30:25 (remove milliseconds)
            String fullDate = orderTimestamp.toString();
            if (fullDate.contains(".")) {
                fullDate = fullDate.substring(0, fullDate.indexOf("."));
            }
            this.orderDate = fullDate;
        }

    }
        // Constructor
    public OrderSummaryItem(String itemName, String restaurantName, int quantity,
                            double subtotal, String address, String phone,String paymentReferenceNo,
                            String paymentMethod, double restaurantLat,
                            double restaurantLng, double deliveryFeeAmount) {
        this.itemName = itemName;
        this.restaurantName = restaurantName;
        this.quantity = quantity;
        this.subtotal = subtotal;
        this.address = address;
        this.phone = phone;
        this.paymentReferenceNo=paymentReferenceNo;
        this.paymentMethod = paymentMethod;
        this.deliveryFee = deliveryFee;
        this.restaurantLat = restaurantLat;
        this.restaurantLng = restaurantLng;
        this.deliveryFeeAmount = deliveryFeeAmount;


        this.paymentStatus = "pending";


        System.out.println("✅ OrderSummaryItem created: " + itemName +
                " | Delivery Fee: " + deliveryFeeAmount);
    }


    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public String getItemName() {
        return itemName;
    }

    public String getRestaurantName() {
        return restaurantName;
    }

    public int getQuantity() {
        return quantity;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public double getDeliveryFee() {
        return deliveryFeeAmount;
    }

    public double getDeliveryFeeAmount() {
        return deliveryFeeAmount;
    }

    public double getRestaurantLat() {
        return restaurantLat;
    }

    public double getRestaurantLng() {
        return restaurantLng;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getPaymentReferenceNo() {
        return paymentReferenceNo;
    }


    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setPaymentMethod(String paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public void setPaymentReferenceNo(String paymentReferenceNo) {
        this.paymentReferenceNo = paymentReferenceNo;
    }
}