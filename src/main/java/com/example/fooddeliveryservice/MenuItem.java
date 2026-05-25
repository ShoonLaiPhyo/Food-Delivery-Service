package com.example.fooddeliveryservice;

import javafx.beans.property.*;

public class MenuItem {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final IntegerProperty restaurantId = new SimpleIntegerProperty();
    private final StringProperty restaurantName = new SimpleStringProperty();
    private final StringProperty name = new SimpleStringProperty();
  //  private final StringProperty category = new SimpleStringProperty();
    private final DoubleProperty price = new SimpleDoubleProperty();
  //  private final StringProperty regional = new SimpleStringProperty();
    private final StringProperty dishType = new SimpleStringProperty();
    private final StringProperty photoPath = new SimpleStringProperty();

    // ADD THESE TWO FIELDS
    private double restaurantLat;
    private double restaurantLng;


    // Original constructor - ADD coordinates parameters
    public MenuItem(int id, int restaurantId, String restaurantName, String name,
                     double price,
                    String dishType, String photoPath,
                    double restaurantLat, double restaurantLng) {  // ADD THESE
        setId(id);
        setRestaurantId(restaurantId);
        setRestaurantName(restaurantName);
        setName(name);
      //  setCategory(category);
        setPrice(price);
       // setRegional(regional);
        setDishType(dishType);
        setPhotoPath(photoPath);
        this.restaurantLat = restaurantLat;  // ADD THIS
        this.restaurantLng = restaurantLng;  // ADD THIS
    }

    // Second constructor - ADD coordinates parameters with defaults
    public MenuItem(int id, String name,double price,
                     String dishType, String photoPath,
                    double restaurantLat, double restaurantLng) {  // ADD THESE
        setId(id);
        setRestaurantId(0);
        setRestaurantName("");
        setName(name);
       // setCategory(category);
        setPrice(price);
       // setRegional(regional);
        setDishType(dishType);
        setPhotoPath(photoPath);
        this.restaurantLat = restaurantLat;
        this.restaurantLng = restaurantLng;
    }

    public String getDishName() {
        return getName();
    }


    public double getRestaurantLat() { return restaurantLat; }
    public void setRestaurantLat(double restaurantLat) { this.restaurantLat = restaurantLat; }

    public double getRestaurantLng() { return restaurantLng; }
    public void setRestaurantLng(double restaurantLng) { this.restaurantLng = restaurantLng; }


    public int getId() { return id.get(); }
    public void setId(int value) { id.set(value); }
    public IntegerProperty idProperty() { return id; }

    public int getRestaurantId() { return restaurantId.get(); }
    public void setRestaurantId(int value) { restaurantId.set(value); }
    public IntegerProperty restaurantIdProperty() { return restaurantId; }

    public String getRestaurantName() { return restaurantName.get(); }
    public void setRestaurantName(String value) { restaurantName.set(value); }
    public StringProperty restaurantNameProperty() { return restaurantName; }

    public String getName() { return name.get(); }
    public void setName(String value) { name.set(value); }
    public StringProperty nameProperty() { return name; }


    public double getPrice() { return price.get(); }
    public void setPrice(double value) { price.set(value); }
    public DoubleProperty priceProperty() { return price; }


    public String getDishType() { return dishType.get(); }
    public void setDishType(String value) { dishType.set(value); }
    public StringProperty dishTypeProperty() { return dishType; }

    public String getPhotoPath() { return photoPath.get(); }
    public void setPhotoPath(String value) { photoPath.set(value); }
    public StringProperty photoPathProperty() { return photoPath; }
}