package com.example.fooddeliveryservice;

import javafx.beans.property.*;

public class CartItem {
    private final SimpleStringProperty imagePath;
    private final SimpleStringProperty name;
    private final SimpleStringProperty restaurantName;
    private final SimpleIntegerProperty quantity;
    private final SimpleDoubleProperty price;
    private final SimpleDoubleProperty total;

    private MenuItem menuItem;
    private double restaurantLat;
    private double restaurantLng;
    private int restaurantId;  //


    // Constructor
    public CartItem(MenuItem menuItem, int quantity) {
        this.menuItem = menuItem;
        this.imagePath = new SimpleStringProperty(menuItem.getPhotoPath());
        this.name = new SimpleStringProperty(menuItem.getName());
        this.restaurantName = new SimpleStringProperty(menuItem.getRestaurantName());
        this.quantity = new SimpleIntegerProperty(quantity);
        this.price = new SimpleDoubleProperty(menuItem.getPrice());
        this.total = new SimpleDoubleProperty(menuItem.getPrice() * quantity);
        this.restaurantLat = menuItem.getRestaurantLat();
        this.restaurantLng = menuItem.getRestaurantLng();
        this.restaurantId = menuItem.getRestaurantId();
    }

    // Getters
    public String getImagePath() { return imagePath.get(); }
    public String getName() { return name.get(); }
    public String getRestaurantName() { return restaurantName.get(); }
    public int getQuantity() { return quantity.get(); }
    public double getPrice() { return price.get(); }
    public double getTotal() { return total.get(); }
    public MenuItem getMenuItem() { return menuItem; }
    public double getRestaurantLat() { return restaurantLat; }
    public double getRestaurantLng() { return restaurantLng; }
    public int getRestaurantId() { return restaurantId; }

    // Setters
    public void setQuantity(int quantity) {
        this.quantity.set(quantity);
        this.total.set(price.get() * quantity);
    }

    public void setRestaurantLat(double restaurantLat) {
        this.restaurantLat = restaurantLat;
    }

    public void setRestaurantLng(double restaurantLng) {
        this.restaurantLng = restaurantLng;
    }

    public void setRestaurantId(int restaurantId) {  // ✅ ထည့်ချင်ရင်
        this.restaurantId = restaurantId;
    }
}