package com.example.fooddeliveryservice;

public class Restaurant {
    private int id;
    private String name;
    private String phone;
    private String address;
    private String photoPath;
    private double latitude;
    private double longitude;
    private boolean isOpen;  // For open/closed status
    private String status;// For pending/approved/rejected status

    private String city;
    private String district;
    private String street;

    // Getters and Setters
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    // Full constructor with all fields
    public Restaurant(int id, String name, String phone, String address, String photo, double lat, double lng, boolean isOpen, String status) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.photoPath = photo;
        this.latitude = lat;
        this.longitude = lng;
        this.isOpen = isOpen;
        this.status = status;
    }

    // Constructor with isOpen only (status default = "approved")
    public Restaurant(int id, String name, String phone, String address, String photo, double lat, double lng, boolean isOpen) {
        this(id, name, phone, address, photo, lat, lng, isOpen, "approved");
    }

    // Constructor without isOpen (default isOpen = true, status = "approved")
    public Restaurant(int id, String name, String phone, String address, String photo, double lat, double lng) {
        this(id, name, phone, address, photo, lat, lng, true, "approved");
    }

    // Constructor for basic info (no location)
    public Restaurant(int id, String resName, String phone, String address, String photoPath) {
        this.id = id;
        this.name = resName;
        this.phone = phone;
        this.address = address;
        this.photoPath = photoPath;
        this.latitude = 0;
        this.longitude = 0;
        this.isOpen = true;
        this.status = "approved";
    }

    // Add these fields to Restaurant.java
    private String kpayPhone;
    private String wavePhone;
   // private String bankAccount;

    // Getters and Setters
    public String getKpayPhone() { return kpayPhone; }
    public void setKpayPhone(String kpayPhone) { this.kpayPhone = kpayPhone; }

    public String getWavePhone() { return wavePhone; }
    public void setWavePhone(String wavePhone) { this.wavePhone = wavePhone; }


    // Default constructor
    public Restaurant() {
        this.isOpen = true;
        this.status = "pending";
    }

    // Getters and Setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public String getPhoto() {
        return photoPath;
    }

    public double getPlat() {
        return latitude;
    }

    public void setPlat(double latitude) {
        this.latitude = latitude;
    }

    public double getPLng() {
        return longitude;
    }

    public void setPLng(double longitude) {
        this.longitude = longitude;
    }


    public boolean isOpen() {
        return isOpen;
    }

    public void setOpen(boolean open) {
        isOpen = open;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Helper methods
    public String getStatusText() {
        return isOpen ? "🟢 Open" : "🔴 Closed";
    }

    public String getStatusColor() {
        return isOpen ? "#4CAF50" : "#FF5252";
    }

    public String getApprovalStatusText() {
        if (status == null) return "❓ Unknown";
        switch (status) {
            case "pending": return "⏳ Pending Approval";
            case "approved": return "✅ Approved";
            case "rejected": return "❌ Rejected";
            default: return "❓ Unknown";
        }
    }

    public String getApprovalStatusColor() {
        if (status == null) return "#6b7280";
        switch (status) {
            case "pending": return "#f59e0b";  // Orange
            case "approved": return "#10b981"; // Green
            case "rejected": return "#ef4444"; // Red
            default: return "#6b7280";         // Gray
        }
    }

    @Override
    public String toString() {
        return name + " | " + phone + " | " + address;
    }
}