package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class GlobalCart {

    private static GlobalCart instance;
    private ObservableList<CartItem> cartItems;

    // Private constructor for Singleton
    private GlobalCart() {
        cartItems = FXCollections.observableArrayList();
    }

    // Get single instance
    public static GlobalCart getInstance() {
        if (instance == null) {
            instance = new GlobalCart();
        }
        return instance;
    }

    public ObservableList<CartItem> getCartItems() {
        return cartItems;
    }

    public void addItem(CartItem item) {
        // Check if item already exists
        for (CartItem existingItem : cartItems) {
            if (existingItem.getName().equals(item.getName()) &&
                    existingItem.getRestaurantName().equals(item.getRestaurantName())) {
                existingItem.setQuantity(existingItem.getQuantity() + item.getQuantity());
                return;
            }
        }
        cartItems.add(item);
    }

    public void removeItem(CartItem item) {
        cartItems.remove(item);
    }

    public void clearCart() {
        cartItems.clear();
    }

    public double getTotalPrice() {
        return cartItems.stream()
                .mapToDouble(CartItem::getTotal)
                .sum();
    }

    public int getItemCount() {
        return cartItems.size();
    }
}