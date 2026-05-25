package com.example.fooddeliveryservice;

import javafx.application.Platform;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ResRegisterController {

    @FXML private TextField address;
    @FXML private TextField name;
    @FXML private TextField phone;
    @FXML private PasswordField password;
    @FXML private TextField photoPath;
    @FXML private Label resultLabel;
    @FXML private Label titleLabel;
    @FXML private Button saveButton;
    @FXML private Text passwordOptionalText;
    @FXML private TextField cityField;

    private double selectedLat = 0;
    private double selectedLng = 0;
    private String selectedImagePath = null;
    private Stage mapStage;
    private Restaurant currentRestaurant;
    private boolean isEditMode = false;
    private ResListController parentController;
    private AnchorPane dashboard;

    @FXML
    void mapClick(MouseEvent event) {
        try {
            mapStage = new Stage();
            mapStage.setTitle("Select Restaurant Location");

            WebView webView = new WebView();
            WebEngine engine = webView.getEngine();

            double defaultLat = 21.9587;
            double defaultLng = 96.0891;

            if (isEditMode && currentRestaurant != null &&
                    currentRestaurant.getPlat() != 0 && currentRestaurant.getPLng() != 0) {
                defaultLat = currentRestaurant.getPlat();
                defaultLng = currentRestaurant.getPLng();
            }

            String html = getOpenStreetMapHtml(defaultLat, defaultLng);
            engine.loadContent(html);

            engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    JSObject window = (JSObject) engine.executeScript("window");
                    window.setMember("app", this);
                    System.out.println("✅ JavaScript bridge set up");
                }
            });

            VBox root = new VBox(10);
            root.setStyle("-fx-padding: 10; -fx-background-color: white;");

            Label instructionLabel = new Label("📍 Click on the map to select your restaurant location");
            instructionLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

            root.getChildren().addAll(instructionLabel, webView);
            VBox.setVgrow(webView, javafx.scene.layout.Priority.ALWAYS);

            Scene scene = new Scene(root, 900, 650);
            mapStage.setScene(scene);
            mapStage.initModality(Modality.APPLICATION_MODAL);
            mapStage.initOwner(address.getScene().getWindow());
            mapStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            resultLabel.setText("❌ Failed to open map: " + e.getMessage());
        }
    }

    private String getOpenStreetMapHtml(double centerLat, double centerLng) {
        String template = """
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
    <style>
        body { margin: 0; padding: 0; font-family: Arial, sans-serif; background: #f0f0f0; }
        #map { width: 100%; height: 70vh; }
        .info-panel {
            background: white;
            padding: 12px 20px;
            margin: 10px;
            border-radius: 8px;
            box-shadow: 0 2px 8px rgba(0,0,0,0.1);
            text-align: center;
        }
        .address-details {
            background: #f8f9fa;
            padding: 10px;
            margin: 10px 0;
            border-radius: 8px;
            text-align: left;
        }
        .address-details p {
            margin: 5px 0;
            font-size: 13px;
        }
        .address-details strong {
            color: #2c3e50;
        }
        .choose-btn {
            background: #27ae60;
            color: white;
            padding: 12px 40px;
            border: none;
            border-radius: 25px;
            font-size: 16px;
            font-weight: bold;
            cursor: pointer;
            margin: 10px;
            transition: all 0.3s;
        }
        .choose-btn:hover { 
            background: #2ecc71; 
            transform: scale(1.02);
        }
        .choose-btn:disabled { 
            background: #95a5a6; 
            cursor: not-allowed; 
            transform: none;
        }
        .location-text {
            color: #2c3e50;
            font-size: 14px;
            word-break: break-all;
        }
        .loading {
            display: none;
            color: #27ae60;
            margin: 5px;
        }
    </style>
</head>
<body>
    <div id="map"></div>
    <div class="info-panel">
        <div id="locationInfo" class="location-text">
            🗺️ Click on map to select your restaurant location
        </div>
        <div id="addressDetails" class="address-details" style="display:none;">
            <p><strong>🏠 Address:</strong> <span id="addressValue">-</span></p>
            <p><strong>🌆 City:</strong> <span id="cityValue">-</span></p>
        </div>
        <div id="loading" class="loading">⏳ Getting address...</div>
        <button id="chooseBtn" class="choose-btn" onclick="chooseLocation()" disabled>
            ✅ Confirm Location
        </button>
    </div>

    <script>
        var map = L.map('map').setView([CENTER_LAT, CENTER_LNG], 15);
        L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution: '© OpenStreetMap'
        }).addTo(map);

        var marker = null;
        var selectedLat = null;
        var selectedLng = null;
        var selectedAddress = null;
        var selectedCity = null;
        var chooseBtn = document.getElementById('chooseBtn');
        var locationInfo = document.getElementById('locationInfo');
        var loadingDiv = document.getElementById('loading');
        var addressDetailsDiv = document.getElementById('addressDetails');

        // city coordinate ranges
        var cityRanges = {
            'Yangon': { latMin: 16.7, latMax: 17.0, lngMin: 96.0, lngMax: 96.3 },
            'Mandalay': { latMin: 21.8, latMax: 22.2, lngMin: 95.9, lngMax: 96.3 },
            'Naypyidaw': { latMin: 19.7, latMax: 19.8, lngMin: 96.1, lngMax: 96.2 },
            'Bago': { latMin: 17.3, latMax: 17.4, lngMin: 96.4, lngMax: 96.5 },
            'Taunggyi': { latMin: 20.78, latMax: 20.80, lngMin: 97.03, lngMax: 97.04 }
        };

        function getCityFromCoordinates(lat, lng) {
            for (var city in cityRanges) {
                var range = cityRanges[city];
                if (lat >= range.latMin && lat <= range.latMax && 
                    lng >= range.lngMin && lng <= range.lngMax) {
                    return city;
                }
            }
            return '';
        }

        function getShortAddress(fullAddress) {
            if (!fullAddress) return '';
            var parts = fullAddress.split(',');
            if (parts.length >= 3) {
                return parts.slice(0, 3).join(',').trim();
            }
            return fullAddress;
        }
        
//        fetch() ဆိုတာဘာလဲ?
//                        → Browser ရဲ့ built-in function, internet ကနေ data တောင်းဖို့အတွက်
//                
//                        await ဆိုတာဘာလဲ?
//                        → API က response ပြန်မလာခင် ဒီမှာစောင့်ပါ (နောက် code ကို မသွားရသေးဘူး)

        async function getAddress(lat, lng) {
            try {
                const response = await fetch(
                    'https://nominatim.openstreetmap.org/reverse?' +
                    'lat=' + lat + '&lon=' + lng +
                    '&format=json&addressdetails=1',
                    {
                        headers: {
                            'User-Agent': 'FoodDeliveryApp/1.0'
                        }
                    }
                );
                
                if (!response.ok) {
                    throw new Error('Network error');
                }
                
                const data = await response.json();
                console.log('Full address data:', data);
                
               
                var city = getCityFromCoordinates(lat, lng);
                
                // From API get city  
                if (data.address) {
                    var apiCity = data.address.city || data.address.town || data.address.state_district || '';
                    if (apiCity && (apiCity.toLowerCase() === 'yangon' || 
                                    apiCity.toLowerCase() === 'mandalay' ||
                                    apiCity.toLowerCase() === 'naypyidaw')) {
                        city = apiCity;
                    }
                }
                
                // Fallback
                if (!city) {
                    if (lat >= 16.7 && lat <= 17.0 && lng >= 96.0 && lng <= 96.3) city = 'Yangon';
                    else if (lat >= 21.8 && lat <= 22.2 && lng >= 95.9 && lng <= 96.3) city = 'Mandalay';
                    else if (lat >= 19.7 && lat <= 19.8 && lng >= 96.1 && lng <= 96.2) city = 'Naypyidaw';
                }
                
                // Short address 
                var fullAddress = data.display_name || (lat.toFixed(6) + ', ' + lng.toFixed(6));
                var shortAddress = getShortAddress(fullAddress);
                
                console.log('Parsed - Address:', shortAddress, 'City:', city);
                
                return {
                    fullAddress: shortAddress,
                    city: city
                };
                
            } catch (error) {
                console.error('Address error:', error);
                return {
                    fullAddress: lat.toFixed(6) + ', ' + lng.toFixed(6),
                    city: getCityFromCoordinates(lat, lng)
                };
            }
        }

        async function updateLocation(lat, lng) {
            selectedLat = lat;
            selectedLng = lng;
            
            loadingDiv.style.display = 'inline-block';
            locationInfo.innerHTML = '📍 ' + lat.toFixed(6) + ', ' + lng.toFixed(6);
            addressDetailsDiv.style.display = 'none';
            chooseBtn.disabled = true;
            
            var addressData = await getAddress(lat, lng);
            
            loadingDiv.style.display = 'none';
            
            selectedAddress = addressData.fullAddress;
            selectedCity = addressData.city;
            
            locationInfo.innerHTML = '📍 ' + selectedAddress;
            
            // Show and populate address details
            document.getElementById('addressValue').innerText = selectedAddress || '-';
            document.getElementById('cityValue').innerText = selectedCity || '-';
            addressDetailsDiv.style.display = 'block';
            chooseBtn.disabled = false;
        }

        map.on('click', function(e) {
            var lat = e.latlng.lat;
            var lng = e.latlng.lng;
            
            if(marker) {
                map.removeLayer(marker);
            }
            marker = L.marker([lat, lng], {draggable: true}).addTo(map);
            
            updateLocation(lat, lng);
            
            marker.on('dragend', function(e) {
                var pos = marker.getLatLng();
                updateLocation(pos.lat, pos.lng);
            });
        });

        function chooseLocation() {
            if(!selectedLat || !selectedLng) {
                alert('Please select a location first!');
                return;
            }
            
            if(window.app) {
                console.log('Sending to Java:', {
                    lat: selectedLat, 
                    lng: selectedLng, 
                    address: selectedAddress,
                    city: selectedCity
                });
                window.app.setLocation(selectedLat, selectedLng, selectedAddress, selectedCity);
            } else {
                alert('Connection error. Please try again.');
            }
        }
        
        setTimeout(function() {
            locationInfo.innerHTML = '📍 Click anywhere on the map to select your restaurant location';
        }, 1000);
        
        console.log('Map loaded successfully');
    </script>
</body>
</html>
""";
        return template.replace("CENTER_LAT", String.valueOf(centerLat))
                .replace("CENTER_LNG", String.valueOf(centerLng));
    }

    // setLocation method (address and city )
    public void setLocation(double latitude, double longitude, String addr, String city) {
        System.out.println("🔵 setLocation called:");
        System.out.println("   Lat: " + latitude);
        System.out.println("   Lng: " + longitude);
        System.out.println("   Addr: " + addr);
        System.out.println("   City: " + city);  //
        System.out.println("   cityField is null? " + (cityField == null));

        Platform.runLater(() -> {
            selectedLat = latitude;
            selectedLng = longitude;

            if (address != null && addr != null && !addr.isEmpty()) {
                address.setText(addr);
            }

            if (cityField != null) {
                if (city != null && !city.isEmpty()) {
                    cityField.setText(city);
                    System.out.println("✅ City field set to: " + city);
                } else {
                    System.out.println("⚠️ City is empty, not setting cityField");
                }
            }



            resultLabel.setText("✅ Location selected: " + (city.isEmpty() ? addr : city));
            resultLabel.setStyle("-fx-text-fill: #10b981;");
            System.out.println("📍 Location set: " + latitude + ", " + longitude);
            System.out.println("   Address: " + addr);
            System.out.println("   City: " + city);

            if (mapStage != null && mapStage.isShowing()) {
                mapStage.close();
            }
        });
    }

    @FXML
    void onClick(MouseEvent event) {
        String restaurantName = name.getText().trim();
        String phoneNumber = phone.getText().trim();
        String restaurantAddress = address.getText().trim();
        String city = cityField != null ? cityField.getText().trim() : "";
        String pwd = password.getText().trim();
        String photo = selectedImagePath != null ? selectedImagePath : (photoPath != null ? photoPath.getText() : null);

        if (restaurantName.isEmpty()) {
            resultLabel.setText("❌ Restaurant name is required!");
            resultLabel.setStyle("-fx-text-fill: #f56565;");
            return;
        }

        if (phoneNumber.isEmpty()) {
            resultLabel.setText("❌ Phone number is required!");
            resultLabel.setStyle("-fx-text-fill: #f56565;");
            return;
        }

        if (restaurantAddress.isEmpty()) {
            resultLabel.setText("❌ Please select location from map!");
            resultLabel.setStyle("-fx-text-fill: #f56565;");
            return;
        }

        if (!isEditMode && pwd.isEmpty()) {
            resultLabel.setText("❌ Password is required!");
            resultLabel.setStyle("-fx-text-fill: #f56565;");
            return;
        }

        if (selectedLat == 0 && selectedLng == 0) {
            resultLabel.setText("❌ Please select location from map!");
            resultLabel.setStyle("-fx-text-fill: #f56565;");
            return;
        }

        try {
            if (isEditMode && currentRestaurant != null) {
                updateRestaurant(restaurantName, phoneNumber, restaurantAddress, city, photo, pwd);
            } else {
                insertRestaurantWithPendingStatus(restaurantName, phoneNumber, restaurantAddress, city, photo, pwd);
            }
        } catch (Exception e) {
            resultLabel.setText("❌ " + e.getMessage());
            resultLabel.setStyle("-fx-text-fill: #f56565;");
            e.printStackTrace();
        }
    }

    private void insertRestaurantWithPendingStatus(String name, String phone, String address,
                                                   String city, String photo, String password) throws Exception {

        String sql = "INSERT INTO restaurant_list (res_name, phone, password, address, city, rphoto, rlat, rlng, status, is_open) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'pending', 1)";

        System.out.println("📝 Inserting restaurant:");
        System.out.println("   Name: " + name);
        System.out.println("   Address: " + address);
        System.out.println("   City: " + city);
        System.out.println("   Lat: " + selectedLat);
        System.out.println("   Lng: " + selectedLng);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);           // res_name
            ps.setString(2, phone);          // phone
            ps.setString(3, password);       // password
            ps.setString(4, address);        // address
            ps.setString(5, city);           // city
            ps.setString(6, photo);          // rphoto
            ps.setDouble(7, selectedLat);    // rlat
            ps.setDouble(8, selectedLng);    // rlng

            int affected = ps.executeUpdate();
            System.out.println(" Insert affected rows: " + affected);

            if (affected > 0) {
                resultLabel.setText(" Restaurant request submitted! Waiting for admin approval.");
                resultLabel.setStyle("-fx-text-fill: #f59e0b;");
                clearForm();

                if (parentController != null) {
                    parentController.refreshRestaurantList();
                }

                goBackToList();
            }
        } catch (SQLException e) {
            System.err.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private void updateRestaurant(String name, String phone, String address,
                                  String city, String photo, String newPassword) throws Exception {
        String sql;
        if (newPassword != null && !newPassword.isEmpty()) {
            sql = "UPDATE restaurant_list SET res_name = ?, phone = ?, address = ?, city = ?, rphoto = ?, rlat = ?, rlng = ?, password = ? WHERE id = ?";
        } else {
            sql = "UPDATE restaurant_list SET res_name = ?, phone = ?, address = ?, city = ?, rphoto = ?, rlat = ?, rlng = ? WHERE id = ?";
        }

        System.out.println("📝 Updating restaurant ID: " + currentRestaurant.getId());
        System.out.println("   City: " + city);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setString(4, city);
            ps.setString(5, photo);
            ps.setDouble(6, selectedLat);
            ps.setDouble(7, selectedLng);

            if (newPassword != null && !newPassword.isEmpty()) {
                ps.setString(8, newPassword);
                ps.setInt(9, currentRestaurant.getId());
            } else {
                ps.setInt(8, currentRestaurant.getId());
            }

            int affected = ps.executeUpdate();
            System.out.println("✅ Update affected rows: " + affected);

            if (affected > 0) {
                resultLabel.setText("✅ Restaurant updated successfully!");
                resultLabel.setStyle("-fx-text-fill: #10b981;");

                if (parentController != null) {
                    parentController.refreshRestaurantList();
                }

                goBackToList();
            }
        } catch (SQLException e) {
            System.err.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    private void goBackToList() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ResList.fxml"));
            Parent root = loader.load();

            ResListController controller = loader.getController();
            controller.refreshRestaurantList();

            Node source = saveButton.getScene().getRoot();
            AnchorPane dashboard = (AnchorPane) source.getScene().lookup("#dashboard");

            if (dashboard != null) {
                dashboard.getChildren().clear();
                dashboard.getChildren().add(root);

                AnchorPane.setTopAnchor(root, 0.0);
                AnchorPane.setBottomAnchor(root, 0.0);
                AnchorPane.setLeftAnchor(root, 0.0);
                AnchorPane.setRightAnchor(root, 0.0);
            }

        } catch (IOException e) {
            e.printStackTrace();
            resultLabel.setText("❌ Failed to go back: " + e.getMessage());
        }
    }

    private void clearForm() {
        name.clear();
        phone.clear();
        address.clear();
        if (cityField != null) cityField.clear();
        password.clear();
        if (photoPath != null) photoPath.clear();
        selectedLat = 0;
        selectedLng = 0;
        selectedImagePath = null;
    }

    @FXML
    void photoClick(MouseEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Restaurant Photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            selectedImagePath = file.getAbsolutePath();
            if (photoPath != null) {
                photoPath.setText(file.getName());
            }
            resultLabel.setText("✅ Image selected: " + file.getName());
            resultLabel.setStyle("-fx-text-fill: #10b981;");
        }
    }

    @FXML
    void handleCancel(MouseEvent event) {
        goBackToList();
    }

//    public void setParentController(ResListController controller) {
//        this.parentController = controller;
//    }

    public void setRestaurantData(Restaurant restaurant) {
        this.currentRestaurant = restaurant;
        this.isEditMode = true;

        name.setText(restaurant.getName());
        phone.setText(restaurant.getPhone());
        address.setText(restaurant.getAddress());


        if (cityField != null && restaurant.getCity() != null) {
            cityField.setText(restaurant.getCity());
        }

        selectedLat = restaurant.getPlat();
        selectedLng = restaurant.getPLng();

        if (photoPath != null && restaurant.getPhotoPath() != null) {
            photoPath.setText(restaurant.getPhotoPath());
            selectedImagePath = restaurant.getPhotoPath();
        }

        if (titleLabel != null) {
            titleLabel.setText("Edit Restaurant");
        }

        if (saveButton != null) {
            saveButton.setText("Update Restaurant");
        }

        if (passwordOptionalText != null) {
            passwordOptionalText.setVisible(true);
            passwordOptionalText.setManaged(true);
        }

        resultLabel.setText("📍 Edit mode - Update location from map if needed");
        resultLabel.setStyle("-fx-text-fill: #3b82f6;");
    }

//    public void setFormTitle(String title) {
//        if (titleLabel != null) {
//            titleLabel.setText(title);
//        }
//    }

    public void setDashboard(AnchorPane dashboard) {
        this.dashboard = dashboard;
    }
}
