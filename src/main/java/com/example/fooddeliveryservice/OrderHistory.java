package com.example.fooddeliveryservice;

import java.time.LocalDateTime;

public class OrderHistory {
    private int transactionId;
    private LocalDateTime assignedDate;
    private String restaurantName;
    private String customerAddress;
    private String customerPhone;
    private int itemCount;
    private double deliveryDistance;
    private double deliveryFee;
    private double totalAmount;
    private String status;

    // For display purposes
    private String formattedDate;
    private String customerInfo;
    private String formattedDeliveryFee;
    private String formattedTotal;

    public OrderHistory() {}

    public OrderHistory(int transactionId, LocalDateTime assignedDate,
                        String restaurantName, String customerAddress,
                        String customerPhone, int itemCount,
                        double deliveryDistance, double deliveryFee,
                        double totalAmount, String status) {
        this.transactionId = transactionId;
        this.assignedDate = assignedDate;
        this.restaurantName = restaurantName;
        this.customerAddress = customerAddress;
        this.customerPhone = customerPhone;
        this.itemCount = itemCount;
        this.deliveryDistance = deliveryDistance;
        this.deliveryFee = deliveryFee;
        this.totalAmount = totalAmount;
        this.status = status;

        // Format for display
        this.formattedDate = assignedDate != null ?
                assignedDate.toString() : "-";
        this.customerInfo = (customerAddress != null ? customerAddress : "-") +
                " | " + (customerPhone != null ? customerPhone : "-");
        this.formattedDeliveryFee = String.format("%,d Ks", (int) deliveryFee);
        this.formattedTotal = String.format("%,d Ks", (int) totalAmount);
    }

    // Getters
    public int getTransactionId() { return transactionId; }
    public LocalDateTime getAssignedDate() { return assignedDate; }
    public String getRestaurantName() { return restaurantName; }
    public String getCustomerAddress() { return customerAddress; }
    public String getCustomerPhone() { return customerPhone; }
    public int getItemCount() { return itemCount; }
    public double getDeliveryDistance() { return deliveryDistance; }
    public double getDeliveryFee() { return deliveryFee; }
    public double getTotalAmount() { return totalAmount; }
    public String getStatus() { return status; }

    // Display getters
    public String getFormattedDate() { return formattedDate; }
    public String getCustomerInfo() { return customerInfo; }
    public String getFormattedDeliveryFee() { return formattedDeliveryFee; }
    public String getFormattedTotal() { return formattedTotal; }
}