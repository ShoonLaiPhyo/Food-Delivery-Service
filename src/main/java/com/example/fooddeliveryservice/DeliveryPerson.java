package com.example.fooddeliveryservice;

import javafx.beans.property.*;

public class DeliveryPerson {

    private final SimpleIntegerProperty id = new SimpleIntegerProperty();
    private final SimpleIntegerProperty deliPerId = new SimpleIntegerProperty();
    private final SimpleStringProperty name = new SimpleStringProperty();
    private final SimpleStringProperty phone = new SimpleStringProperty();
    private final SimpleStringProperty email = new SimpleStringProperty();
    private final SimpleStringProperty address = new SimpleStringProperty();
    private final SimpleStringProperty city = new SimpleStringProperty();
    private final SimpleStringProperty password = new SimpleStringProperty();
    private final SimpleStringProperty profilePhoto = new SimpleStringProperty();
    private final SimpleIntegerProperty isAva = new SimpleIntegerProperty();
    private final SimpleDoubleProperty lat = new SimpleDoubleProperty();
    private final SimpleDoubleProperty lng = new SimpleDoubleProperty();
    private final SimpleStringProperty status = new SimpleStringProperty();

    private final SimpleDoubleProperty distanceToRestaurant = new SimpleDoubleProperty();  // distance
    private final SimpleBooleanProperty hasOrder = new SimpleBooleanProperty();  // order ရှိ/မရှိ
    private final SimpleIntegerProperty todayDeliveries = new SimpleIntegerProperty();
    private final SimpleDoubleProperty todayEarnings = new SimpleDoubleProperty();
    private final SimpleDoubleProperty totalEarnings = new SimpleDoubleProperty();
    private final SimpleStringProperty lastEarningDate = new SimpleStringProperty();

    public DeliveryPerson() {
        this.id.set(0);
        this.deliPerId.set(0);
        this.todayDeliveries.set(0);
        this.todayEarnings.set(0);
        this.totalEarnings.set(0);
        this.hasOrder.set(false);
        this.distanceToRestaurant.set(0);
        this.lat.set(0.0);
        this.lng.set(0.0);
        this.isAva.set(1);
    }


    public DeliveryPerson(int id, int deliPerId, double lat, double lng, String name, String phone,
                          String email, String address, String city, String password,
                          String profilePhoto, int isAva) {
        this.id.set(id);
        this.deliPerId.set(deliPerId);
        this.lat.set(lat);
        this.lng.set(lng);
        this.name.set(name);
        this.phone.set(phone);
        this.email.set(email);
        this.address.set(address);
        this.city.set(city);  // ✅ city set
        this.password.set(password);
        this.profilePhoto.set(profilePhoto);
        this.isAva.set(isAva);
        this.status.set("pending");
    }


    public DeliveryPerson(int id, int deliPerId, String name, String phone,
                          String email, String address, String city, String password, int isAva) {
        this.id.set(id);
        this.deliPerId.set(deliPerId);
        this.name.set(name);
        this.phone.set(phone);
        this.email.set(email);
        this.address.set(address);
        this.city.set(city);
        this.password.set(password);
        this.profilePhoto.set("");
        this.isAva.set(isAva);
        this.lat.set(0.0);
        this.lng.set(0.0);
        this.status.set("pending");
    }


    public DeliveryPerson(int id, double lat, double lng, String name, String phone,
                          String email, String address, String city, String password,
                          String profilePhoto, int isAva) {
        this.id.set(id);
        this.deliPerId.set(0);
        this.lat.set(lat);
        this.lng.set(lng);
        this.name.set(name);
        this.phone.set(phone);
        this.email.set(email);
        this.address.set(address);
        this.city.set(city);
        this.password.set(password);
        this.profilePhoto.set(profilePhoto);
        this.isAva.set(isAva);
        this.status.set("pending");
    }

    public DeliveryPerson(int id, int deliPerId, String name, String phone,
                          String email, String address, String city, String password,
                          int isAva, double lat, double lng, String profilePhoto, String status) {
        this.id.set(id);
        this.deliPerId.set(deliPerId);
        this.name.set(name);
        this.phone.set(phone);
        this.email.set(email);
        this.address.set(address);
        this.city.set(city);
        this.password.set(password);
        this.isAva.set(isAva);
        this.lat.set(lat);
        this.lng.set(lng);
        this.profilePhoto.set(profilePhoto);
        this.status.set(status);
    }


    public DeliveryPerson(int id, int deliPerId, String name, String phone,
                          String email, String address, String city, String password,
                          int isAva, String profilePhoto) {
        this.id.set(id);
        this.deliPerId.set(deliPerId);
        this.name.set(name);
        this.phone.set(phone);
        this.email.set(email);
        this.address.set(address);
        this.city.set(city);
        this.password.set(password);
        this.profilePhoto.set(profilePhoto);
        this.isAva.set(isAva);
        this.lat.set(0.0);
        this.lng.set(0.0);
        this.status.set("confirmed");
    }

    public DeliveryPerson(int id, int deliPerId, String name, String phone, String email, String address, String password, int isAva) {
        this.id.set(id);
        this.deliPerId.set(deliPerId);
        this.name.set(name);
        this.phone.set(phone);
        this.email.set(email);
        this.address.set(address);
        this.password.set(password);
        this.isAva.set(isAva);
    }


    public int getId() { return id.get(); }
    public void setId(int id) { this.id.set(id); }
    public SimpleIntegerProperty idProperty() { return id; }

    public int getDeliPerId() { return deliPerId.get(); }
    public void setDeliPerId(int deliPerId) { this.deliPerId.set(deliPerId); }
    public SimpleIntegerProperty deliPerIdProperty() { return deliPerId; }

    public String getName() { return name.get(); }
    public void setName(String name) { this.name.set(name); }
    public SimpleStringProperty nameProperty() { return name; }

    public String getPhone() { return phone.get(); }
    public void setPhone(String phone) { this.phone.set(phone); }
    public SimpleStringProperty phoneProperty() { return phone; }

    public String getEmail() { return email.get(); }
    public void setEmail(String email) { this.email.set(email); }
    public SimpleStringProperty emailProperty() { return email; }

    public String getAddress() { return address.get(); }
    public void setAddress(String address) { this.address.set(address); }
    public SimpleStringProperty addressProperty() { return address; }

    // ✅ City Getters and Setters
    public String getCity() { return city.get(); }
    public void setCity(String city) { this.city.set(city); }
    public SimpleStringProperty cityProperty() { return city; }

    public String getPassword() { return password.get(); }
    public void setPassword(String password) { this.password.set(password); }
    public SimpleStringProperty passwordProperty() { return password; }

    public String getProfilePhoto() { return profilePhoto.get(); }
    public void setProfilePhoto(String profilePhoto) { this.profilePhoto.set(profilePhoto); }
    public SimpleStringProperty profilePhotoProperty() { return profilePhoto; }

    public int getIsAva() { return isAva.get(); }
    public void setIsAva(int isAva) { this.isAva.set(isAva); }
    public SimpleIntegerProperty isAvaProperty() { return isAva; }

    public double getLat() { return lat.get(); }
    public void setLat(double lat) { this.lat.set(lat); }
    public SimpleDoubleProperty latProperty() { return lat; }

    public double getLng() { return lng.get(); }
    public void setLng(double lng) { this.lng.set(lng); }
    public SimpleDoubleProperty lngProperty() { return lng; }

    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
    public SimpleStringProperty statusProperty() { return status; }

    public String getAvailabilityStatus() {
        return isAva.get() == 1 ? "Available" : "Not Available";
    }

    // ==================== Static methods for current agent ====================

    private static DeliveryPerson currentAgent = null;

    public static void setCurrentAgent(DeliveryPerson agent) {
        currentAgent = agent;
    }

    public static DeliveryPerson getCurrentAgent() {
        return currentAgent;
    }

    public static boolean isLoggedIn() {
        return currentAgent != null;
    }


    public double getDistanceToRestaurant() { return distanceToRestaurant.get(); }
    public void setDistanceToRestaurant(double distance) { this.distanceToRestaurant.set(distance); }
    public SimpleDoubleProperty distanceToRestaurantProperty() { return distanceToRestaurant; }

    public boolean isHasOrder() { return hasOrder.get(); }
    public void setHasOrder(boolean hasOrder) { this.hasOrder.set(hasOrder); }
    public SimpleBooleanProperty hasOrderProperty() { return hasOrder; }

    public int getTodayDeliveries() { return todayDeliveries.get(); }
    public void setTodayDeliveries(int todayDeliveries) { this.todayDeliveries.set(todayDeliveries); }
    public SimpleIntegerProperty todayDeliveriesProperty() { return todayDeliveries; }

    public double getTodayEarnings() { return todayEarnings.get(); }
    public void setTodayEarnings(double todayEarnings) { this.todayEarnings.set(todayEarnings); }
    public SimpleDoubleProperty todayEarningsProperty() { return todayEarnings; }

    public double getTotalEarnings() { return totalEarnings.get(); }
    public void setTotalEarnings(double totalEarnings) { this.totalEarnings.set(totalEarnings); }
    public SimpleDoubleProperty totalEarningsProperty() { return totalEarnings; }

    public String getLastEarningDate() { return lastEarningDate.get(); }
    public void setLastEarningDate(String lastEarningDate) { this.lastEarningDate.set(lastEarningDate); }
    public SimpleStringProperty lastEarningDateProperty() { return lastEarningDate; }

    // ==================== Helper Methods ====================


    public String getFormattedDistance() {
        double distance = distanceToRestaurant.get();
        if (distance < 1) {
            int meters = (int)(distance * 1000);
            return String.format("%d m", meters);
        } else {
            return String.format("%.2f km", distance);
        }
    }


    @Override
    public String toString() {
        return "DeliveryAgent{" +
                "id=" + getId() +
                ", agentId=" + getDeliPerId() +
                ", name=" + getName() +
                ", phone=" + getPhone() +
                ", city=" + getCity() +
                ", status=" + getStatus() +
                ", isAvailable=" + getAvailabilityStatus() +
                ", todayEarnings=" + getTodayEarnings() +
                '}';
    }
}
