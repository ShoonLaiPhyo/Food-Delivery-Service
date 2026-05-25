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
import javafx.scene.text.Text;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Optional;

public class DeliveryPersonAddController {

    @FXML private Label titleLabel;
    @FXML private Button saveButton;
    @FXML private Button cancelButton;

    @FXML private TextField nameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField addressField;
    @FXML private PasswordField passwordField;
    @FXML private ComboBox<String> availabilityCombo;
    @FXML private TextField photoField;
    @FXML private Label resultLabel;
    @FXML private Text passwordOptionalText;

    // ✅ City field အသစ်
    @FXML private TextField cityField;

    // Location fields
    private double selectedLat;
    private double selectedLng;
    private Stage mapStage;
    private String detectedCity = "";


    // Edit Mode
    private DeliveryPerson deliveryPersonToEdit;
    private boolean isEditMode = false;
    private int deliveryPersonId = -1;


    private String selectedPhotoPath = "";

    // Parent controller reference
    private DeliveryListController parentController;


    private static final String PHOTO_DIR = "/src/main/resources/images/";


    private AgentProfileController agentProfileController;

    public void setAgentProfileController(AgentProfileController controller) {
        this.agentProfileController = controller;
    }

    // Add this method to check if bridge is working
    public void logMessage(String message) {
        System.out.println("📱 From JavaScript: " + message);
        Platform.runLater(() -> {
            resultLabel.setText("Map: " + message);
        });
    }


    private void updateSuccess() {
        if (agentProfileController != null) {
            agentProfileController.refreshAfterEdit();
        }
        // Close the edit window
        Stage stage = (Stage) saveButton.getScene().getWindow();
        stage.close();
    }

    @FXML
    public void initialize() {
        // Setup availability combo box
        availabilityCombo.getItems().addAll("Available", "Not Available");
        availabilityCombo.setValue("Available");

        // Create photo directory if not exists
        File dir = new File(PHOTO_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // Hide optional text initially
        if (passwordOptionalText != null) {
            passwordOptionalText.setVisible(false);
            passwordOptionalText.setManaged(false);
        }
    }

    public void setParentController(DeliveryListController controller) {
        this.parentController = controller;
    }

    public void setDeliveryPersonData(DeliveryPerson deliveryPerson) {
        this.deliveryPersonToEdit = deliveryPerson;
        this.isEditMode = true;
        this.deliveryPersonId = deliveryPerson.getDeliPerId();

        // Fill fields
        nameField.setText(deliveryPerson.getName());
        phoneField.setText(deliveryPerson.getPhone());
        emailField.setText(deliveryPerson.getEmail());
        addressField.setText(deliveryPerson.getAddress());
        availabilityCombo.setValue(deliveryPerson.getIsAva() == 1 ? "Available" : "Not Available");


        if (cityField != null && deliveryPerson.getCity() != null) {
            cityField.setText(deliveryPerson.getCity());
            detectedCity = deliveryPerson.getCity();
        }


        if (deliveryPerson.getProfilePhoto() != null && !deliveryPerson.getProfilePhoto().isEmpty()) {
            selectedPhotoPath = deliveryPerson.getProfilePhoto();
            photoField.setText(new File(selectedPhotoPath).getName());
        }

        // Change UI for edit mode
        titleLabel.setText("Edit Delivery Person: " + deliveryPerson.getName());
        saveButton.setText("Update Delivery Person");

        if (passwordOptionalText != null) {
            passwordOptionalText.setVisible(true);
            passwordOptionalText.setManaged(true);
        }
        passwordField.setPromptText("Enter new password (leave blank to keep current)");

        resultLabel.setText("✏️ Editing: " + deliveryPerson.getName());
    }

    public void setFormTitle(String title) {
        if (titleLabel != null) {
            titleLabel.setText(title);
        }
    }

    // JavaScript bridge test method - Add this method
    public void test() {
        System.out.println("✅ Java bridge test method called successfully from JavaScript!");
        Platform.runLater(() -> {
            resultLabel.setText("Map bridge connected!");
        });
    }

//    @FXML
//    void mapClick(MouseEvent event) {
//        mapStage = new Stage();
//        WebView webView = new WebView();
//        WebEngine engine = webView.getEngine();
//
//        // Enable JavaScript
//        engine.setJavaScriptEnabled(true);
//
//        engine.getLoadWorker().stateProperty().addListener((obs, old, newState) -> {
//            if (newState == Worker.State.SUCCEEDED) {
//                System.out.println("✅ WebView loaded successfully");
//                JSObject window = (JSObject) engine.executeScript("window");
//                window.setMember("app", this);
//                System.out.println("✅ Java bridge (window.app) set successfully");
//
//                // Verify bridge
//                Platform.runLater(() -> {
//                    try {
//                        engine.executeScript("console.log('Bridge verification: ' + (window.app ? 'exists' : 'not exists'));");
//                    } catch (Exception e) {
//                        System.err.println("Error verifying bridge: " + e.getMessage());
//                    }
//                });
//            } else if (newState == Worker.State.FAILED) {
//                System.err.println("❌ WebView failed to load");
//            }
//        });
//
//        String html = getOpenStreetMapHtml();
//        engine.loadContent(html);
//
//        mapStage.setScene(new Scene(webView, 900, 650));
//        mapStage.setTitle("Choose Location - OpenStreetMap");
//        mapStage.show();
//    }

    @FXML
    void mapClick(MouseEvent event) {
        mapStage = new Stage();
        WebView webView = new WebView();
        WebEngine engine = webView.getEngine();

        // Enable JavaScript and other settings
        engine.setJavaScriptEnabled(true);

        // Add this - important for JavaFX WebView
        webView.setContextMenuEnabled(false);

        // Add this to handle popups
        engine.setCreatePopupHandler(
                (config) -> {
                    System.out.println("Popup blocked");
                    return null;
                }
        );

        engine.getLoadWorker().stateProperty().addListener((obs, old, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                System.out.println("✅ WebView loaded successfully");

                // Add a small delay to ensure page is fully ready
                Platform.runLater(() -> {
                    try {
                        JSObject window = (JSObject) engine.executeScript("window");
                        window.setMember("app", this);
                        System.out.println("✅ Java bridge set successfully");

                        // Verify bridge from Java side
                        Object testResult = engine.executeScript("typeof window.app !== 'undefined'");
                        System.out.println("Bridge exists in JS: " + testResult);

                        // Call test method
                        engine.executeScript("if(window.app && window.app.test) window.app.test();");
                    } catch (Exception e) {
                        System.err.println("Error setting bridge: " + e.getMessage());
                        e.printStackTrace();
                    }
                });
            } else if (newState == Worker.State.FAILED) {
                System.err.println("❌ WebView failed to load");
                Throwable exception = engine.getLoadWorker().getException();
                if (exception != null) {
                    exception.printStackTrace();
                }
            }
        });

        String html = getOpenStreetMapHtml();
        engine.loadContent(html);

        mapStage.setScene(new Scene(webView, 900, 650));
        mapStage.setTitle("Choose Location - OpenStreetMap");
        mapStage.setOnCloseRequest(e -> {
            System.out.println("Map window closing");
            mapStage = null;
        });
        mapStage.show();
    }

    private String getOpenStreetMapHtml() {
        return """
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css" />
    <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
    <style>
        body { margin: 0; padding: 0; font-family: Arial, sans-serif; }
        #map { width: 100%; height: 100vh; }
        .info {
            position: fixed;
            bottom: 100px;
            left: 20px;
            right: 20px;
            background: rgba(255,255,255,0.95);
            padding: 15px;
            border-radius: 10px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.3);
            font-size: 14px;
            z-index: 1000;
            display: none;
            pointer-events: none;
        }
        .loading {
            position: fixed;
            top: 50%;
            left: 50%;
            transform: translate(-50%, -50%);
            background: rgba(0,0,0,0.8);
            color: white;
            padding: 20px 40px;
            border-radius: 10px;
            font-size: 18px;
            z-index: 2000;
            display: none;
        }
        .confirm-btn {
            position: fixed;
            bottom: 20px;
            left: 50%;
            transform: translateX(-50%);
            background: #27ae60;
            color: white;
            padding: 14px 40px;
            border: none;
            border-radius: 30px;
            font-size: 18px;
            font-weight: bold;
            cursor: pointer;
            z-index: 1000;
            box-shadow: 0 4px 15px rgba(0,0,0,0.2);
            transition: all 0.3s;
        }
        .confirm-btn:hover {
            background: #2ecc71;
            transform: translateX(-50%) scale(1.02);
        }
        .confirm-btn:disabled {
            background: #95a5a6;
            cursor: not-allowed;
            transform: translateX(-50%);
        }
        .selected-info {
            position: fixed;
            top: 20px;
            left: 20px;
            right: 20px;
            background: rgba(0,0,0,0.8);
            color: white;
            padding: 12px 20px;
            border-radius: 10px;
            font-size: 14px;
            z-index: 1000;
            text-align: center;
            display: none;
        }
    </style>
</head>
<body>
    <div id="map"></div>
    <div class="selected-info" id="selectedInfo"></div>
    <div class="info" id="locationInfo"></div>
    <div class="loading" id="loading">📍 Getting address...</div>
    <button class="confirm-btn" id="confirmBtn" onclick="confirmLocation()" disabled>
        ✅ Confirm Location
    </button>
    
    <script>
        console.log('Script starting...');
        
        var map = L.map('map').setView([21.9587, 96.0891], 13);
        L.tileLayer('https://tile.openstreetmap.org/{z}/{x}/{y}.png', {
            maxZoom: 19,
            attribution: '© OpenStreetMap'
        }).addTo(map);

        var marker = null;
        var locationInfo = document.getElementById('locationInfo');
        var loading = document.getElementById('loading');
        var confirmBtn = document.getElementById('confirmBtn');
        var selectedInfo = document.getElementById('selectedInfo');
        var clickEnabled = true;
        var currentLat = null;
        var currentLng = null;
        var currentShortAddress = '';
        var currentCity = '';

      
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

        function getShortAddress(data, lat, lng) {
            var parts = [];
            
            // Road name
            if (data.address && data.address.road) {
                parts.push(data.address.road);
            }
            
            // Neighbourhood / Suburb / Quarter
            if (data.address && data.address.neighbourhood) {
                parts.push(data.address.neighbourhood);
            } else if (data.address && data.address.suburb) {
                parts.push(data.address.suburb);
            } else if (data.address && data.address.quarter) {
                parts.push(data.address.quarter);
            }
            
            // Town / City district
            if (data.address && data.address.town) {
                parts.push(data.address.town);
            } else if (data.address && data.address.city_district) {
                parts.push(data.address.city_district);
            }
            
            // Main city (Yangon, Mandalay etc)
            var mainCity = getCityFromCoordinates(lat, lng);
            if (mainCity) {
                parts.push(mainCity);
            } else if (data.address && data.address.city) {
                parts.push(data.address.city);
            } else if (data.address && data.address.state) {
                parts.push(data.address.state);
            }
            
            if (parts.length === 0) {
                return lat.toFixed(6) + ', ' + lng.toFixed(6);
            }
            
            return parts.join(', ');
        }

        function checkJavaBridge() {
            if (window.app && typeof window.app.setLocation === 'function') {
                console.log('✅ Java bridge is ready');
                return true;
            } else {
                console.log('❌ Java bridge not ready yet, waiting...');
                return false;
            }
        }

        map.on('click', function(e) {
            console.log('Map clicked');
            if(!clickEnabled) return;
            clickEnabled = false;
            loading.style.display = 'block';
            if(marker) map.removeLayer(marker);
            marker = L.marker(e.latlng, {draggable: true}).addTo(map);
            var lat = e.latlng.lat;
            var lng = e.latlng.lng;
            
            fetch('https://nominatim.openstreetmap.org/reverse?format=json&lat=' + lat + '&lon=' + lng + '&addressdetails=1')
                .then(response => response.json())
                .then(data => {
                    console.log('API response received');
                    loading.style.display = 'none';
                    
                    
                    var shortAddress = getShortAddress(data, lat, lng);
                    
                   
                    var mainCity = getCityFromCoordinates(lat, lng);
                    
                   
                    if (!mainCity) {
                        if (data.address && data.address.city) mainCity = data.address.city;
                        else if (data.address && data.address.town) mainCity = data.address.town;
                        else if (data.address && data.address.state_district) mainCity = data.address.state_district;
                        else mainCity = '';
                    }
                    
                    
                    if (!mainCity) {
                        if (lat >= 16.7 && lat <= 17.0 && lng >= 96.0 && lng <= 96.3) mainCity = 'Yangon';
                        else if (lat >= 21.8 && lat <= 22.2 && lng >= 95.9 && lng <= 96.3) mainCity = 'Mandalay';
                        else if (lat >= 19.7 && lat <= 19.8 && lng >= 96.1 && lng <= 96.2) mainCity = 'Naypyidaw';
                        else mainCity = '';
                    }
                    
                    currentLat = lat;
                    currentLng = lng;
                    currentShortAddress = shortAddress;
                    currentCity = mainCity;
                    
                    console.log('Short Address:', shortAddress);
                    console.log('Main City:', mainCity);
                    
                    locationInfo.style.display = 'block';
                    locationInfo.innerHTML = '📍 ' + shortAddress;
                    selectedInfo.innerHTML = '🏙️ City: ' + (mainCity || 'Not detected') + ' | ✅ Click Confirm';
                    selectedInfo.style.display = 'block';
                    confirmBtn.disabled = false;
                    clickEnabled = true;
                })
                .catch(error => {
                    console.error('Error:', error);
                    loading.style.display = 'none';
                    locationInfo.style.display = 'block';
                    locationInfo.innerHTML = '⚠️ Error getting address. Click again.';
                    clickEnabled = true;
                });
        });
        
//        function confirmLocation() {
//            console.log('Confirm button clicked');
//            console.log('Data:', {currentLat, currentLng, currentShortAddress, currentCity});
//            
//            if (!currentLat || !currentLng || !currentShortAddress) {
//                alert('Please click on the map first!');
//                return;
//            }
//            
//          
//            if (!window.app) {
//                console.error('window.app is not available!');
//                alert('Connection error. Please restart application.\\nIf problem persists, close and reopen the map window.');
//                return;
//            }
//            
//            if (typeof window.app.setLocation !== 'function') {
//                console.error('window.app.setLocation is not a function!');
//                alert('Java method not found. Please restart application.');
//                return;
//            }
//            
//            console.log('Calling window.app.setLocation...');
//            try {
//                // Java method ကို ခေါ်ပါ
//                window.app.setLocation(currentLat, currentLng, currentShortAddress, currentCity);
//                console.log('setLocation called successfully');
//            } catch(e) {
//                console.error('Error calling setLocation:', e);
//                alert('Error: ' + e.message);
//            }
//        }

                function confirmLocation() {
                    console.log('Confirm button clicked');
                    console.log('Data:', {currentLat, currentLng, currentShortAddress, currentCity});
                
                    if (!currentLat || !currentLng || !currentShortAddress) {
                        alert('Please click on the map first!');
                        return;
                    }
                
                    // Retry mechanism for Java bridge
                    function tryCallJavaBridge(retryCount) {
                        console.log('Trying to call Java bridge (attempt ' + retryCount + ')');
                
                        if (window.app && typeof window.app.setLocation === 'function') {
                            console.log('Java bridge found, calling setLocation...');
                            try {
                                // Call with all 4 parameters
                                window.app.setLocation(currentLat, currentLng, currentShortAddress, currentCity);
                                console.log('setLocation called successfully');
                                return true;
                            } catch(e) {
                                console.error('Error calling setLocation:', e);
                                return false;
                            }
                        } else {
                            console.log('Java bridge not ready, window.app =', window.app);
                            if (retryCount < 5) {
                                setTimeout(function() {
                                    tryCallJavaBridge(retryCount + 1);
                                }, 500);
                            } else {
                                alert('Connection error. Please close map and try again.\\nMake sure to click map first before confirming.');
                            }
                            return false;
                        }
                    }
                
                    tryCallJavaBridge(1);
                }
        
//        function initializeBridge() {
//            console.log('Checking for Java bridge...');
//            if (window.app) {
//                console.log('Java bridge found!');
//                // Test call
//                if (typeof window.app.test === 'function') {
//                    window.app.test();
//                }
//            } else {
//                console.log('Java bridge not found yet, will retry in 1 second...');
//                setTimeout(initializeBridge, 1000);
//            }
//        }
//        
//        // Start checking for bridge after page loads
//        window.addEventListener('load', function() {
//            console.log('Page loaded');
//            setTimeout(initializeBridge, 500);
//        });

// Better bridge initialization
function initializeBridge() {
    console.log('Checking for Java bridge...');
    if (window.app) {
        console.log('Java bridge found!');
        console.log('Methods available:', Object.keys(window.app));
        if (typeof window.app.test === 'function') {
            window.app.test();
        }
    } else {
        console.log('Java bridge not found, retrying...');
        setTimeout(initializeBridge, 500);
    }
}

// Make sure WebView is ready
document.addEventListener('DOMContentLoaded', function() {
    console.log('DOM fully loaded');
    setTimeout(initializeBridge, 200);
});
        
        // Also check immediately
        setTimeout(function() {
            console.log('window.app available:', !!window.app);
            if(window.app) {
                console.log('Bridge ready');
                console.log('window.app.setLocation type:', typeof window.app.setLocation);
            }
        }, 1000);
    </script>
</body>
</html>
""";
    }

    public void closeMap() {
        System.out.println("🔵 closeMap called");
        Platform.runLater(() -> {
            if (mapStage != null && mapStage.isShowing()) {
                mapStage.close();
                System.out.println("✅ Map closed");
            }
        });
    }

//    public void setLocation(double latitude, double longitude, String addr, String city) {
//        System.out.println("🔵 setLocation called with: lat=" + latitude + ", lng=" + longitude + ", city=" + city);
//        Platform.runLater(() -> {
//            try {
//                selectedLat = latitude;
//                selectedLng = longitude;
//
//                if (addressField != null) {
//                    addressField.setText(addr);
//                    System.out.println("✅ Address field set to: " + addr);
//                } else {
//                    System.out.println("❌ addressField is null!");
//                }
//
//                detectedCity = city;
//
//                if (cityField != null) {
//                    if (city != null && !city.isEmpty()) {
//                        cityField.setText(city);
//                        System.out.println("✅ City field set to: " + city);
//                    } else {
//                        System.out.println("⚠️ City is empty, not setting cityField");
//                    }
//                } else {
//                    System.out.println("❌ cityField is null!");
//                }
//
//                resultLabel.setText("✅ Location selected: " + (city.isEmpty() ? addr : city));
//
//                if (mapStage != null && mapStage.isShowing()) {
//                    mapStage.close();
//                }
//            } catch (Exception e) {
//                System.err.println("❌ Error in setLocation: " + e.getMessage());
//                e.printStackTrace();
//            }
//        });
//    }

    public void setLocation(double latitude, double longitude, String addr, String city) {
        System.out.println("🔵 setLocation called with: lat=" + latitude + ", lng=" + longitude + ", city=" + city);
        System.out.println("🔵 Current thread: " + Thread.currentThread().getName());

        Platform.runLater(() -> {
            try {
                selectedLat = latitude;
                selectedLng = longitude;

                if (addressField != null) {
                    addressField.setText(addr);
                    System.out.println("✅ Address field set to: " + addr);
                }

                detectedCity = city;

                if (cityField != null) {
                    if (city != null && !city.isEmpty()) {
                        cityField.setText(city);
                        System.out.println("✅ City field set to: " + city);
                    }
                }

                resultLabel.setText("✅ Location selected: " + (city.isEmpty() ? addr : city));

                // Close map on JavaFX thread
                if (mapStage != null && mapStage.isShowing()) {
                    mapStage.close();
                    System.out.println("✅ Map closed from setLocation");
                }
            } catch (Exception e) {
                System.err.println("❌ Error in setLocation: " + e.getMessage());
                e.printStackTrace();
            }
        });
    }

    // For backward compatibility
    public void setLocation(double latitude, double longitude, String addr) {
        setLocation(latitude, longitude, addr, "");
    }

    @FXML
    void photoClick(MouseEvent event) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Profile Photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File file = fileChooser.showOpenDialog(null);
        if (file != null) {
            String savedPhotoPath = savePhotoToProject(file);
            selectedPhotoPath = savedPhotoPath;
            photoField.setText(file.getName());
            resultLabel.setText("✅ Photo selected: " + file.getName());
        }
    }

    private String savePhotoToProject(File sourceFile) {
        try {
            String projectPath = System.getProperty("user.dir");
            String imagesDirPath = projectPath + "/src/main/resources/images/";
            File imagesDir = new File(imagesDirPath);
            if (!imagesDir.exists()) {
                imagesDir.mkdirs();
            }

            String fileName = System.currentTimeMillis() + "_" + sourceFile.getName();
            File destFile = new File(imagesDirPath + fileName);

            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            return destFile.getAbsolutePath();

        } catch (IOException e) {
            e.printStackTrace();
            resultLabel.setText("❌ Failed to save photo: " + e.getMessage());
            return sourceFile.getAbsolutePath();
        }
    }

    @FXML
    void handleSave(MouseEvent event) {
        if (nameField.getText().isEmpty() || phoneField.getText().isEmpty() ||
                emailField.getText().isEmpty() || addressField.getText().isEmpty()) {
            resultLabel.setText("❌ Please fill all required fields");
            return;
        }

        if (!isEditMode && passwordField.getText().isEmpty()) {
            resultLabel.setText("❌ Password is required for new delivery person");
            return;
        }

        if (!isEditMode && (selectedLat == 0 || selectedLng == 0)) {
            resultLabel.setText("❌ Please select location from map");
            return;
        }

        int availability = "Available".equals(availabilityCombo.getValue()) ? 1 : 0;

        if (isEditMode) {
            updateDeliveryPerson(event);
        } else {
            saveNewDeliveryPerson(event);
        }
    }

    private void saveNewDeliveryPerson(MouseEvent event) {
        try {
            String city = "";
            if (cityField != null && !cityField.getText().trim().isEmpty()) {
                city = cityField.getText().trim();
                System.out.println("✅ City from cityField: '" + city + "'");
            } else if (!detectedCity.isEmpty()) {
                city = detectedCity;
                System.out.println("✅ City from detectedCity: '" + city + "'");
            } else {
                System.out.println("⚠️ No city found, using empty string");
            }

            // city ကို သေချာ log ထုတ်ပါ
            System.out.println(">>> FINAL CITY VALUE TO SAVE: '" + city + "'");

            DeliveryPerson person = new DeliveryPerson(
                    0,
                    selectedLat,
                    selectedLng,
                    nameField.getText(),
                    phoneField.getText(),
                    emailField.getText(),
                    addressField.getText(),
                    city,  // city
                    passwordField.getText(),
                    selectedPhotoPath,
                    availabilityCombo.getValue().equals("Available") ? 1 : 0
            );


            System.out.println(">>> Person object city: '" + person.getCity() + "'");

            boolean success = DeliveryPersonDAO.addDeliveryPerson(person);


            if (success) {
                resultLabel.setText("✅ Saved Successfully");
                showAlert(Alert.AlertType.INFORMATION, "Success",
                        "Delivery person added successfully!");
                goBack(event);
            } else {
                resultLabel.setText("❌ Failed to save");
                showAlert(Alert.AlertType.ERROR, "Error",
                        "Failed to save delivery person.");
            }

        } catch (Exception e) {
            resultLabel.setText("❌ " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Error: " + e.getMessage());
        }
    }

    private void updateDeliveryPerson(MouseEvent event) {
        try {
            String password = passwordField.getText();
            if (password.isEmpty() && deliveryPersonToEdit != null) {
                password = deliveryPersonToEdit.getPassword();
            }

            String photoPath = selectedPhotoPath;
            if (photoPath.isEmpty() && deliveryPersonToEdit != null) {
                photoPath = deliveryPersonToEdit.getProfilePhoto();
            }

            String city = "";
            if (cityField != null && !cityField.getText().trim().isEmpty()) {
                city = cityField.getText().trim();
            } else if (!detectedCity.isEmpty()) {
                city = detectedCity;
            } else if (deliveryPersonToEdit != null && deliveryPersonToEdit.getCity() != null) {
                city = deliveryPersonToEdit.getCity();
            }

            DeliveryPerson person = new DeliveryPerson(
                    deliveryPersonToEdit.getId(),
                    deliveryPersonToEdit.getDeliPerId(),
                    deliveryPersonToEdit.getLat(),
                    deliveryPersonToEdit.getLng(),
                    nameField.getText(),
                    phoneField.getText(),
                    emailField.getText(),
                    addressField.getText(),
                    city,
                    password,
                    photoPath,
                    availabilityCombo.getValue().equals("Available") ? 1 : 0
            );

            boolean success = DeliveryPersonDAO.updateDeliveryPerson(person);

            if (success) {
                resultLabel.setText("✅ Updated Successfully");
                showAlert(Alert.AlertType.INFORMATION, "Success", "Delivery person updated successfully!");

                // ✅ Refresh the parent table (DeliveryListController)
                if (parentController != null) {
                    parentController.refreshTable();
                }

                if (agentProfileController != null) {
                    agentProfileController.refreshAfterEdit();
                }

                // ✅ Close ONLY this dialog/form
                Stage currentStage = (Stage) saveButton.getScene().getWindow();
                currentStage.close();

            } else {
                resultLabel.setText("❌ Failed to update");
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to update delivery person.");
            }

        } catch (Exception e) {
            resultLabel.setText("❌ " + e.getMessage());
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Error: " + e.getMessage());
        }
    }

    @FXML
    void handleCancel(MouseEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Cancel");
        alert.setHeaderText("Discard changes?");
        alert.setContentText("Are you sure you want to go back? Unsaved changes will be lost.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            // ✅ Close only this modal window
            Stage stage = (Stage) cancelButton.getScene().getWindow();
            stage.close();
        }
    }

    private void goBack(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("delivery_list.fxml"));
            Parent root = loader.load();

            Node source = (Node) event.getSource();
            Stage stage = (Stage) source.getScene().getWindow();

            AnchorPane dashboard = (AnchorPane) source.getScene().lookup("#dashboard");
            if (dashboard != null) {
                dashboard.getChildren().clear();
                dashboard.getChildren().add(root);
                AnchorPane.setTopAnchor(root, 0.0);
                AnchorPane.setBottomAnchor(root, 0.0);
                AnchorPane.setLeftAnchor(root, 0.0);
                AnchorPane.setRightAnchor(root, 0.0);
            } else {
                stage.getScene().setRoot(root);
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Cannot go back: " + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}