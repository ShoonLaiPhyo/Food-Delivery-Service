//package com.example.fooddeliveryservice;
//
//import java.sql.Timestamp;
//
//public class Order {
//    private int id;
//    private String itemName;
//    private String restaurantName;
//    private int quantity;
//    private String address;
//    private String phone;
//    private double totalAmount;
//    private double deliveryFee;
//    private double restaurantLat;
//    private double restaurantLng;
//    private Timestamp orderDate;
//    private String status;
//    private  int userid;
//
//    private String paymentMethod;
//    private String paymentReferenceNo;
//    private String paymentStatus;
//
//    // Default constructor
//    public Order() {
//    }
//
//    // Constructor for order history (without ID and date)
//    public Order(String itemName, String restaurantName, int quantity,
//                 String address, String phone, double totalAmount,
//                 double deliveryFee, double restaurantLat, double restaurantLng,int userid) {
//        this.itemName = itemName;
//        this.restaurantName = restaurantName;
//        this.quantity = quantity;
//        this.address = address;
//        this.phone = phone;
//        this.totalAmount = totalAmount;
//        this.deliveryFee = deliveryFee;
//        this.restaurantLat = restaurantLat;
//        this.restaurantLng = restaurantLng;
//        this.userid=userid;
//    }
//
//    // Full constructor (with ID and date)
//    public Order(int id, String itemName, String restaurantName, int quantity,
//                 String address, String phone, double totalAmount,
//                 double deliveryFee, double restaurantLat, double restaurantLng,int userid,
//                 Timestamp orderDate) {
//        this.id = id;
//        this.itemName = itemName;
//        this.restaurantName = restaurantName;
//        this.quantity = quantity;
//        this.address = address;
//        this.phone = phone;
//        this.totalAmount = totalAmount;
//        this.deliveryFee = deliveryFee;
//        this.restaurantLat = restaurantLat;
//        this.restaurantLng = restaurantLng;
//        this.orderDate = orderDate;
//        this.userid=userid;
//    }
//
//    public Order(String itemName, String restaurantName, int quantity,
//                 String address, String phone, double totalAmount,
//                 double deliveryFee, double restaurantLat, double restaurantLng) {
//        this.itemName = itemName;
//        this.restaurantName = restaurantName;
//        this.quantity = quantity;
//        this.address = address;
//        this.phone = phone;
//        this.totalAmount = totalAmount;
//        this.deliveryFee = deliveryFee;
//        this.restaurantLat = restaurantLat;
//        this.restaurantLng = restaurantLng;
//    }
//
//    public int getUserid() {
//        return userid;
//    }
//
//    public void setUserid(int userid) {
//        this.userid = userid;
//    }
//
//
//
//    // Getters and Setters
//    public int getId() { return id; }
//    public void setId(int id) { this.id = id; }
//
//    public String getItemName() { return itemName; }
//    public void setItemName(String itemName) { this.itemName = itemName; }
//
//    public String getStatus() { return status; }
//    public void setStatus(String status) { this.status = status; }
//
//    public String getRestaurantName() { return restaurantName; }
//    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
//
//    public int getQuantity() { return quantity; }
//    public void setQuantity(int quantity) { this.quantity = quantity; }
//
//    public String getAddress() { return address; }
//    public void setAddress(String address) { this.address = address; }
//
//    public String getPhone() { return phone; }
//    public void setPhone(String phone) { this.phone = phone; }
//
//    public double getTotalAmount() { return totalAmount; }
//    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
//
//    public double getDeliveryFee() { return deliveryFee; }
//    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }
//
//    public double getRestaurantLat() { return restaurantLat; }
//    public void setRestaurantLat(double restaurantLat) { this.restaurantLat = restaurantLat; }
//
//    public double getRestaurantLng() { return restaurantLng; }
//    public void setRestaurantLng(double restaurantLng) { this.restaurantLng = restaurantLng; }
//
//    public Timestamp getOrderDate() { return orderDate; }
//    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }
//
//    // Helper method to get formatted total
//    public String getFormattedTotal() {
//        return String.format("%,d Ks", (int) totalAmount);
//    }
//
//    // Helper method to get formatted delivery fee
//    public String getFormattedDeliveryFee() {
//        return String.format("%,d Ks", (int) deliveryFee);
//    }
//
//    public String getResName() { ;
//        return restaurantName;
//    }
//    public void setResName(String resName) { this.restaurantName = resName; }
//
//    public String getPaymentMethod() {
//        return paymentMethod;
//    }
//
//    public void setPaymentMethod(String paymentMethod) {
//        this.paymentMethod = paymentMethod;
//    }
//
//    public String getPaymentReferenceNo() {
//        return paymentReferenceNo;
//    }
//
//    public void setPaymentReferenceNo(String paymentReferenceNo) {
//        this.paymentReferenceNo = paymentReferenceNo;
//    }
//
//    public String getPaymentStatus() {
//        return paymentStatus;
//    }
//
//    public void setPaymentStatus(String paymentStatus) {
//        this.paymentStatus = paymentStatus;
//    }
//
//    @Override
//    public String toString() {
//        return "Order{" +
//                "id=" + id +
//                ", itemName='" + itemName + '\'' +
//                ", restaurantName='" + restaurantName + '\'' +
//                ", quantity=" + quantity +
//                ", totalAmount=" + totalAmount +
//                ", status='" + status + '\'' +
//                ", paymentMethod='" + paymentMethod + '\'' +
//                ", paymentStatus='" + paymentStatus + '\'' +
//                '}';
//    }
//
//
//
//}

package com.example.fooddeliveryservice;

import java.sql.Timestamp;

public class Order {
    private int id;
    private String itemName;
    private String restaurantName;
    private int quantity;
    private String address;
    private String phone;
    private double totalAmount;
    private double deliveryFee;
    private double restaurantLat;
    private double restaurantLng;
    private Timestamp orderDate;
    private String status;
    private int userid;

    private String paymentMethod;
    private String paymentReferenceNo;
    private String paymentStatus;

    // ✅ NEW: Reject Reason field
    private String rejectReason;

    // Default constructor
    public Order() {
    }

    // Constructor for order history (without ID and date)
    public Order(String itemName, String restaurantName, int quantity,
                 String address, String phone, double totalAmount,
                 double deliveryFee, double restaurantLat, double restaurantLng, int userid) {
        this.itemName = itemName;
        this.restaurantName = restaurantName;
        this.quantity = quantity;
        this.address = address;
        this.phone = phone;
        this.totalAmount = totalAmount;
        this.deliveryFee = deliveryFee;
        this.restaurantLat = restaurantLat;
        this.restaurantLng = restaurantLng;
        this.userid = userid;
    }

    // Full constructor (with ID and date)
    public Order(int id, String itemName, String restaurantName, int quantity,
                 String address, String phone, double totalAmount,
                 double deliveryFee, double restaurantLat, double restaurantLng, int userid,
                 Timestamp orderDate) {
        this.id = id;
        this.itemName = itemName;
        this.restaurantName = restaurantName;
        this.quantity = quantity;
        this.address = address;
        this.phone = phone;
        this.totalAmount = totalAmount;
        this.deliveryFee = deliveryFee;
        this.restaurantLat = restaurantLat;
        this.restaurantLng = restaurantLng;
        this.orderDate = orderDate;
        this.userid = userid;
    }

    public Order(String itemName, String restaurantName, int quantity,
                 String address, String phone, double totalAmount,
                 double deliveryFee, double restaurantLat, double restaurantLng) {
        this.itemName = itemName;
        this.restaurantName = restaurantName;
        this.quantity = quantity;
        this.address = address;
        this.phone = phone;
        this.totalAmount = totalAmount;
        this.deliveryFee = deliveryFee;
        this.restaurantLat = restaurantLat;
        this.restaurantLng = restaurantLng;
    }

    // ✅ NEW: Constructor with rejectReason
    public Order(int id, String itemName, String restaurantName, int quantity,
                 String address, String phone, double totalAmount,
                 double deliveryFee, String status, Timestamp orderDate, String rejectReason) {
        this.id = id;
        this.itemName = itemName;
        this.restaurantName = restaurantName;
        this.quantity = quantity;
        this.address = address;
        this.phone = phone;
        this.totalAmount = totalAmount;
        this.deliveryFee = deliveryFee;
        this.status = status;
        this.orderDate = orderDate;
        this.rejectReason = rejectReason;
    }

    // ========== Getters and Setters ==========

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getRestaurantName() { return restaurantName; }
    public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public double getDeliveryFee() { return deliveryFee; }
    public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }

    public double getRestaurantLat() { return restaurantLat; }
    public void setRestaurantLat(double restaurantLat) { this.restaurantLat = restaurantLat; }

    public double getRestaurantLng() { return restaurantLng; }
    public void setRestaurantLng(double restaurantLng) { this.restaurantLng = restaurantLng; }

    public Timestamp getOrderDate() { return orderDate; }
    public void setOrderDate(Timestamp orderDate) { this.orderDate = orderDate; }

    public int getUserid() { return userid; }
    public void setUserid(int userid) { this.userid = userid; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentReferenceNo() { return paymentReferenceNo; }
    public void setPaymentReferenceNo(String paymentReferenceNo) { this.paymentReferenceNo = paymentReferenceNo; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    // ✅ NEW: Reject Reason Getter & Setter
    public String getRejectReason() { return rejectReason; }
    public void setRejectReason(String rejectReason) { this.rejectReason = rejectReason; }

    // Helper methods
    public String getFormattedTotal() {
        return String.format("%,d Ks", (int) totalAmount);
    }

    public String getFormattedDeliveryFee() {
        return String.format("%,d Ks", (int) deliveryFee);
    }

    public String getResName() {
        return restaurantName;
    }

    public void setResName(String resName) {
        this.restaurantName = resName;
    }

    @Override
    public String toString() {
        return "Order{" +
                "id=" + id +
                ", itemName='" + itemName + '\'' +
                ", restaurantName='" + restaurantName + '\'' +
                ", quantity=" + quantity +
                ", totalAmount=" + totalAmount +
                ", status='" + status + '\'' +
                ", paymentMethod='" + paymentMethod + '\'' +
                ", paymentStatus='" + paymentStatus + '\'' +
                ", rejectReason='" + rejectReason + '\'' +
                '}';
    }
}
