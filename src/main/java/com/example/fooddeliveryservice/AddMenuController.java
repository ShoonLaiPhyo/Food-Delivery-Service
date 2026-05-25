package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.FileChooser;

import java.io.File;
import java.sql.*;

public class AddMenuController {

    @FXML
    private Label restaurantNameLabel;
    @FXML
    private TextField dishNameField;

    @FXML
    private TextField priceField;

    @FXML
    private ToggleGroup dishTypeGroup;
    @FXML
    private Label resultLabel;
    @FXML
    private Label imageNameLabel;
    @FXML
    private RadioButton vegRadio;


    private String selectedImagePath = null;
    private Restaurant currentRestaurant;

    public void setRestaurant(Restaurant restaurant) {
        this.currentRestaurant = restaurant;
        if (restaurant != null && restaurantNameLabel != null) {
            restaurantNameLabel.setText("Restaurant: " + restaurant.getName());
        }
    }

    @FXML
    void choosefile(MouseEvent event) {
        System.out.println("📁 Browse button clicked");

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Food Image");

        // Set extension filters
        FileChooser.ExtensionFilter imageFilter = new FileChooser.ExtensionFilter(
                "Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"
        );
        fileChooser.getExtensionFilters().add(imageFilter);

        // Set initial directory (optional)
        String userHome = System.getProperty("user.home");
        fileChooser.setInitialDirectory(new File(userHome + "/Pictures"));

        // Show open dialog
        File file = fileChooser.showOpenDialog(null);

        if (file != null) {
            selectedImagePath = file.getAbsolutePath();
            imageNameLabel.setText("✅ Selected: " + file.getName());
            imageNameLabel.setStyle("-fx-text-fill: green;");
            resultLabel.setText("📸 Image ready: " + file.getName());
            System.out.println("✅ Image selected: " + file.getAbsolutePath());
        } else {
            System.out.println("⚠️ No file selected");
        }
    }

    @FXML
    void submit(MouseEvent event) {
        try {
            // Validate restaurant
            if (currentRestaurant == null) {
                resultLabel.setText("❌ No restaurant logged in");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            // Validate fields
            String dishName = dishNameField.getText().trim();
            String priceText = priceField.getText().trim();

            if (dishName.isEmpty()) {
                resultLabel.setText("⚠️ Please enter dish name");
                return;
            }

            if (priceText.isEmpty()) {
                resultLabel.setText("⚠️ Please enter price");
                return;
            }

            // Validate price
            double price;
            try {
                price = Double.parseDouble(priceText);
                if (price <= 0) {
                    resultLabel.setText("⚠️ Price must be greater than 0");
                    return;
                }
            } catch (NumberFormatException e) {
                resultLabel.setText("⚠️ Please enter valid price (numbers only)");
                return;
            }

            // Validate image
            if (selectedImagePath == null) {
                resultLabel.setText("⚠️ Please choose an image");
                return;
            }

            // Validate dish type
            RadioButton selectedRadio = (RadioButton) dishTypeGroup.getSelectedToggle();
            if (selectedRadio == null) {
                resultLabel.setText("⚠️ Please select Dish Type (Veg/Non-Veg)");
                return;
            }
            String dishType = selectedRadio.getText();

            // Insert into database
            boolean success = insertMenu(
                    currentRestaurant.getId(),
                    dishName,
                    price,
                    dishType,
                    selectedImagePath
            );

            if (success) {
                resultLabel.setText("✅ Menu Added Successfully!");
                resultLabel.setStyle("-fx-text-fill: green;");
                clearForm();
            } else {
                resultLabel.setText("❌ Failed to add menu");
                resultLabel.setStyle("-fx-text-fill: red;");
            }

        } catch (Exception e) {
            resultLabel.setText("❌ Error: " + e.getMessage());
            resultLabel.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        }
    }

    private boolean insertMenu(int restaurantId, String dname,
                               double dprice, String dtype, String dphoto) {

        String sql = "INSERT INTO addmenu (restaurant_id, dname,  dprice, dtype, dphoto) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, restaurantId);
            ps.setString(2, dname);
            ps.setDouble(3, dprice);
            ps.setString(4, dtype);
            ps.setString(5, dphoto);

            int rowsInserted = ps.executeUpdate();
            System.out.println("✅ Rows inserted: " + rowsInserted + " for restaurant ID: " + restaurantId);
            return rowsInserted > 0;

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    @FXML
    private void clearForm() {
        dishNameField.clear();
        priceField.clear();
        imageNameLabel.setText("No file selected");
        imageNameLabel.setStyle("-fx-text-fill: #7f8c8d;");
        selectedImagePath = null;

        // Reset radio buttons
        if (vegRadio != null) {
            vegRadio.setSelected(true);
        }
    }
}