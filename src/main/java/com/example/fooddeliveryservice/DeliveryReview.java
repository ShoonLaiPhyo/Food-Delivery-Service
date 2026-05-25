package com.example.fooddeliveryservice;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class DeliveryReview {
    private int id;
    private int orderId;
    private int restaurantId;
    private String restaurantName;
    private int customerId;
    private String customerName;
    private int rating;
    private String reviewText;
    private LocalDateTime reviewDate;
    private String formattedDate;

    public DeliveryReview(int id, int orderId, int restaurantId, String restaurantName,
                          int customerId, String customerName, int rating,
                          String reviewText, LocalDateTime reviewDate) {
        this.id = id;
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.customerId = customerId;
        this.customerName = customerName;
        this.rating = rating;
        this.reviewText = reviewText;
        this.reviewDate = reviewDate;

        if (reviewDate != null) {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
            this.formattedDate = reviewDate.format(formatter);
        } else {
            this.formattedDate = "-";
        }
    }

    // Getters
    public int getId() { return id; }
    public int getOrderId() { return orderId; }
    public int getRestaurantId() { return restaurantId; }
    public String getRestaurantName() { return restaurantName; }
    public int getCustomerId() { return customerId; }
    public String getCustomerName() { return customerName; }
    public int getRating() { return rating; }
    public String getReviewText() { return reviewText; }
    public LocalDateTime getReviewDate() { return reviewDate; }
    public String getFormattedDate() { return formattedDate; }

    // Star display (★ for filled, ☆ for empty)
    public String getStarDisplay() {
        StringBuilder stars = new StringBuilder();
        for (int i = 0; i < rating; i++) {
            stars.append("★");
        }
        for (int i = rating; i < 5; i++) {
            stars.append("☆");
        }
        return stars.toString();
    }
}