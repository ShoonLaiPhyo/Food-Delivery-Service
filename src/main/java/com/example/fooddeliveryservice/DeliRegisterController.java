package com.example.fooddeliveryservice;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DeliRegisterController {

    @FXML private TextField deliID;
    @FXML private TextField deliName;
    @FXML private TextField dEmail;
    @FXML private TextField dPhone;
    @FXML private TextField cityField;
    @FXML private PasswordField dPassword;
    @FXML private TextField address;
    @FXML private Label resultLabel;
    @FXML private Button getLocationBtn;
    @FXML private Button uploadPhotoBtn;
    @FXML private ImageView profilePhotoView;
    @FXML private Button goBackBtn;

    private double selectedLat;
    private double selectedLng;
    private boolean isLocationFetched = false;
    private String selectedPhotoPath = null;
    private String detectedCity = "";

    private static final String PHOTO_DIR = "src/main/resources/images/";

    @FXML
    public void initialize() {
        System.out.println("✅ DeliRegisterController initialized");

        // Profile photo circular clip setup
        if (profilePhotoView != null) {
            Circle clip = new Circle(50, 50, 50);
            profilePhotoView.setClip(clip);
            profilePhotoView.setFitWidth(100);
            profilePhotoView.setFitHeight(100);
            profilePhotoView.setPreserveRatio(true);
        }
    }

    @FXML
    private void uploadPhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Profile Photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp")
        );

        File selectedFile = fileChooser.showOpenDialog(null);

        if (selectedFile != null) {
            try {
                File dir = new File(PHOTO_DIR);
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                String extension = "";
                String fileName = selectedFile.getName();
                int dotIndex = fileName.lastIndexOf(".");
                if (dotIndex > 0) {
                    extension = fileName.substring(dotIndex);
                }

                String uniqueFileName = System.currentTimeMillis() + "_" + deliID.getText().trim() + extension;
                Path destPath = Paths.get(PHOTO_DIR + uniqueFileName);

                Files.copy(selectedFile.toPath(), destPath, StandardCopyOption.REPLACE_EXISTING);

                selectedPhotoPath = destPath.toString();

                Image image = new Image(selectedFile.toURI().toString());
                profilePhotoView.setImage(image);

                resultLabel.setStyle("-fx-text-fill: #27ae60;");
                resultLabel.setText("✅ Photo uploaded successfully!");

                new Thread(() -> {
                    try {
                        Thread.sleep(2000);
                        Platform.runLater(() -> {
                            if (resultLabel.getText().contains("Photo uploaded")) {
                                resultLabel.setText("");
                            }
                        });
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }).start();

            } catch (Exception e) {
                resultLabel.setStyle("-fx-text-fill: #e74c3c;");
                resultLabel.setText("❌ Failed to upload photo: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void getLocationFromAddress() {
        String addr = address.getText().trim();

        if (addr.isEmpty()) {
            resultLabel.setStyle("-fx-text-fill: #e74c3c;");
            resultLabel.setText("❌ Please enter address first!");
            return;
        }

        resultLabel.setStyle("-fx-text-fill: #f39c12;");
        resultLabel.setText("⏳ Fetching location coordinates...");

        new Thread(() -> {
            try {
                String formattedAddress = formatAddressForMyanmar(addr);
                String encodedAddress = URLEncoder.encode(formattedAddress, "UTF-8");

                String urlString = "https://nominatim.openstreetmap.org/search?q=" + encodedAddress +
                        "&format=json&limit=5&countrycodes=mm&accept-language=en";

                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "FoodDeliveryApp/1.0");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int responseCode = conn.getResponseCode();

                if (responseCode == 200) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                    StringBuilder response = new StringBuilder();
                    String line;

                    while ((line = reader.readLine()) != null) {
                        response.append(line);
                    }
                    reader.close();

                    String jsonResponse = response.toString();
                    double[] latLng = extractLatLngFromJson(jsonResponse);
                    String city = extractCityFromJson(jsonResponse);

                    if (latLng != null) {
                        final double lat = latLng[0];
                        final double lng = latLng[1];
                        final String extractedCity = city;

                        Platform.runLater(() -> {
                            selectedLat = lat;
                            selectedLng = lng;
                            isLocationFetched = true;
                            detectedCity = extractedCity;

                            if (cityField != null && extractedCity != null && !extractedCity.isEmpty()) {
                                cityField.setText(extractedCity);
                            }

                            resultLabel.setStyle("-fx-text-fill: #27ae60;");
                            resultLabel.setText(String.format("✅ Location found! City: %s (%.6f, %.6f)",
                                    extractedCity.isEmpty() ? "Unknown" : extractedCity, lat, lng));

                            new Thread(() -> {
                                try {
                                    Thread.sleep(3000);
                                    Platform.runLater(() -> {
                                        if (resultLabel.getText().contains("Location found")) {
                                            resultLabel.setText("");
                                        }
                                    });
                                } catch (InterruptedException e) {
                                    e.printStackTrace();
                                }
                            }).start();
                        });
                    } else {
                        Platform.runLater(() -> {
                            resultLabel.setStyle("-fx-text-fill: #e74c3c;");
                            resultLabel.setText("❌ Address not found! Try: 62nd Street, Chanayethazan, Mandalay");
                            isLocationFetched = false;
                        });
                    }
                } else {
                    Platform.runLater(() -> {
                        resultLabel.setStyle("-fx-text-fill: #e74c3c;");
                        resultLabel.setText("❌ Network error! Check internet connection.");
                        isLocationFetched = false;
                    });
                }

                conn.disconnect();

            } catch (Exception e) {
                e.printStackTrace();
                Platform.runLater(() -> {
                    resultLabel.setStyle("-fx-text-fill: #e74c3c;");
                    resultLabel.setText("❌ Error: " + e.getMessage());
                    isLocationFetched = false;
                });
            }
        }).start();
    }

    private String extractCityFromJson(String json) {
        try {
            if (json == null || json.trim().isEmpty() || json.trim().equals("[]")) {
                return "";
            }

            String city = "";

            // Try to find 'city' in JSON
            int cityIndex = json.indexOf("\"city\"");
            if (cityIndex != -1) {
                int cityStart = json.indexOf(":", cityIndex) + 1;
                int cityEnd = json.indexOf(",", cityStart);
                if (cityEnd == -1) cityEnd = json.indexOf("}", cityStart);
                city = json.substring(cityStart, cityEnd).trim();
                city = city.replace("\"", "").trim();
            }

            // If not found, look in display_name
            if (city.isEmpty()) {
                int displayIndex = json.indexOf("\"display_name\"");
                if (displayIndex != -1) {
                    int displayStart = json.indexOf(":", displayIndex) + 1;
                    int displayEnd = json.indexOf(",", displayStart);
                    if (displayEnd == -1) displayEnd = json.indexOf("}", displayStart);
                    String displayName = json.substring(displayStart, displayEnd).trim();
                    displayName = displayName.replace("\"", "");

                    String[] parts = displayName.split(",");
                    for (int i = parts.length - 1; i >= 0; i--) {
                        String part = parts[i].trim();
                        if (part.equalsIgnoreCase("Yangon") || part.equalsIgnoreCase("Mandalay") ||
                                part.equalsIgnoreCase("Naypyidaw") || part.equalsIgnoreCase("Bago") ||
                                part.equalsIgnoreCase("Taunggyi")) {
                            city = part;
                            break;
                        }
                    }
                }
            }

            // Fallback - check address text
            if (city.isEmpty()) {
                String addr = address.getText().toLowerCase();
                if (addr.contains("yangon")) city = "Yangon";
                else if (addr.contains("mandalay")) city = "Mandalay";
                else if (addr.contains("naypyidaw")) city = "Naypyidaw";
                else if (addr.contains("bago")) city = "Bago";
            }

            return city;

        } catch (Exception e) {
            e.printStackTrace();
            return "";
        }
    }

    private String formatAddressForMyanmar(String address) {
        String formatted = address.trim();

        if (!formatted.toLowerCase().contains("myanmar") &&
                !formatted.toLowerCase().contains("burma")) {

            if (formatted.toLowerCase().contains("mandalay")) {
                formatted = formatted + ", Myanmar";
            } else if (formatted.toLowerCase().contains("yangon") ||
                    formatted.toLowerCase().contains("rangoon")) {
                formatted = formatted + ", Myanmar";
            } else {
                String[] parts = formatted.split(" ");
                if (parts.length >= 2) {
                    String lastWord = parts[parts.length - 1];
                    if (lastWord.equalsIgnoreCase("Mandalay") ||
                            lastWord.equalsIgnoreCase("Yangon") ||
                            lastWord.equalsIgnoreCase("Naypyidaw")) {
                        formatted = formatted.replace(lastWord, lastWord + ", Myanmar");
                    } else {
                        formatted = formatted + ", Myanmar";
                    }
                } else {
                    formatted = formatted + ", Myanmar";
                }
            }
        }

        return formatted;
    }

    private double[] extractLatLngFromJson(String json) {
        try {
            if (json == null || json.trim().isEmpty() || json.trim().equals("[]")) {
                return null;
            }

            int latIndex = json.indexOf("\"lat\"");
            if (latIndex == -1) return null;

            int latStart = json.indexOf(":", latIndex) + 1;
            int latEnd = json.indexOf(",", latStart);

            String latStr = json.substring(latStart, latEnd).trim();
            latStr = latStr.replace("\"", "").trim();

            int lonIndex = json.indexOf("\"lon\"");
            if (lonIndex == -1) return null;

            int lonStart = json.indexOf(":", lonIndex) + 1;
            int lonEnd = json.indexOf("}", lonStart);
            int commaCheck = json.indexOf(",", lonStart);
            if (commaCheck > lonStart && commaCheck < lonEnd) {
                lonEnd = commaCheck;
            }

            String lonStr = json.substring(lonStart, lonEnd).trim();
            lonStr = lonStr.replace("\"", "").trim();

            double lat = Double.parseDouble(latStr);
            double lng = Double.parseDouble(lonStr);

            return new double[]{lat, lng};

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @FXML
    private void submit() {
        // Validation
        if (deliID.getText().isEmpty() || deliName.getText().isEmpty() ||
                dEmail.getText().isEmpty() || dPhone.getText().isEmpty() ||
                dPassword.getText().isEmpty() || address.getText().isEmpty()) {

            resultLabel.setStyle("-fx-text-fill: #e74c3c;");
            resultLabel.setText("❌ Please fill all fields");
            return;
        }

        try {
            Integer.parseInt(deliID.getText().trim());
        } catch (NumberFormatException e) {
            resultLabel.setStyle("-fx-text-fill: #e74c3c;");
            resultLabel.setText("❌ Delivery ID must be a number!");
            return;
        }

        if (!dEmail.getText().matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
            resultLabel.setStyle("-fx-text-fill: #e74c3c;");
            resultLabel.setText("❌ Invalid email format");
            return;
        }

        if (!dPhone.getText().matches("^[0-9]{9,11}$")) {
            resultLabel.setStyle("-fx-text-fill: #e74c3c;");
            resultLabel.setText("❌ Phone number must be 9-11 digits");
            return;
        }

        if (dPassword.getText().length() < 4) {
            resultLabel.setStyle("-fx-text-fill: #e74c3c;");
            resultLabel.setText("❌ Password must be at least 4 characters");
            return;
        }

        if (!isLocationFetched || selectedLat == 0 || selectedLng == 0) {
            resultLabel.setStyle("-fx-text-fill: #e74c3c;");
            resultLabel.setText("❌ Please click 'Get Location' button first!");
            return;
        }

        // Get city
        String city = "";
        if (cityField != null && !cityField.getText().trim().isEmpty()) {
            city = cityField.getText().trim();
        } else if (!detectedCity.isEmpty()) {
            city = detectedCity;
        }

        try (Connection conn = DBConnection.getConnection()) {

            String sql = "INSERT INTO delivery_person (deliPerId, name, phone, email, password, address, city, lat, lng, profile, status, is_ava) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'pending', 0)";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, Integer.parseInt(deliID.getText().trim()));
                ps.setString(2, deliName.getText().trim());
                ps.setString(3, dPhone.getText().trim());
                ps.setString(4, dEmail.getText().trim().toLowerCase());
                ps.setString(5, dPassword.getText());
                ps.setString(6, address.getText().trim());
                ps.setString(7, city);
                ps.setDouble(8, selectedLat);
                ps.setDouble(9, selectedLng);
                ps.setString(10, selectedPhotoPath != null ? selectedPhotoPath : "");

                int rowsAffected = ps.executeUpdate();

                if (rowsAffected > 0) {
                    resultLabel.setStyle("-fx-text-fill: #27ae60;");
                    resultLabel.setText("✅ Registration submitted! Waiting for admin confirmation.");
                    clearForm();
                }
            }

        } catch (SQLException e) {
            resultLabel.setStyle("-fx-text-fill: #e74c3c;");
            if (e.getErrorCode() == 1062) {
                resultLabel.setText("❌ Duplicate ID or Email!");
            } else {
                resultLabel.setText("❌ Database error: " + e.getMessage());
            }
            e.printStackTrace();
        }
    }

    private void clearForm() {
        deliID.clear();
        deliName.clear();
        dEmail.clear();
        dPhone.clear();
        dPassword.clear();
        address.clear();
        if (cityField != null) cityField.clear();
        selectedLat = 0;
        selectedLng = 0;
        isLocationFetched = false;
        detectedCity = "";
        selectedPhotoPath = null;
        profilePhotoView.setImage(null);
        resultLabel.setText("");
    }

    @FXML
    private void cancel() {
        Stage stage = (Stage) deliID.getScene().getWindow();
        stage.close();
    }

    @FXML
    private void goBack() {
        Stage stage = (Stage) goBackBtn.getScene().getWindow();
        stage.close();
    }
}