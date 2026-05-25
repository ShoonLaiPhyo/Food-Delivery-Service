package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.ResourceBundle;

public class ResManagement implements Initializable {

    private int currentRestaurantId;

    @FXML
    private AnchorPane dashboard;

    @FXML
    private Text restaurantNameText;
    @FXML
    private Text restaurantIdText;
    @FXML
    private Text restaurantAddressText;
    @FXML
    private Text restaurantPhoneText;

    @FXML
    private Button shopStatusButton;
    @FXML
    private Button complaintsButton;
    @FXML
    private Text statusText;
    @FXML
    private Text statusIcon;
    @FXML
    private HBox statusBadge;


    private Restaurant currentRestaurant;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Get logged in restaurant
        currentRestaurant = ResLoginController.getCurrentRestaurant();

        if (currentRestaurant != null) {
            // Load latest status from database first
            loadLatestRestaurantStatus();

            displayRestaurantInfo();
            updateShopStatusUI();
            System.out.println("✅ ResManagement initialized for: " + currentRestaurant.getName() +
                    " | Status: " + (currentRestaurant.isOpen() ? "OPEN" : "CLOSED"));
        } else {
            System.out.println("❌ No restaurant logged in!");
            showAlert("Error", "No restaurant logged in. Please login again.");

            // Redirect to login
            try {
                Parent root = FXMLLoader.load(getClass().getResource("ResLogin.fxml"));
                Stage stage = (Stage) dashboard.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * Load latest restaurant status from database
     */
    private void loadLatestRestaurantStatus() {
        String query = "SELECT is_open FROM restaurant_list WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, currentRestaurant.getId());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                boolean isOpen = rs.getBoolean("is_open");
                currentRestaurant.setOpen(isOpen);
                System.out.println("📊 Loaded status from DB: " + (isOpen ? "OPEN" : "CLOSED"));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void displayRestaurantInfo() {
        if (currentRestaurant != null) {
            if (restaurantNameText != null) {
                restaurantNameText.setText(currentRestaurant.getName());
            }
            if (restaurantIdText != null) {
                restaurantIdText.setText(String.valueOf(currentRestaurant.getId()));
            }
            if (restaurantAddressText != null) {
                restaurantAddressText.setText(currentRestaurant.getAddress());
            }
            if (restaurantPhoneText != null) {
                restaurantPhoneText.setText(currentRestaurant.getPhone());
            }
        }
    }

    /**
     * Update shop status UI based on current restaurant status
     */
    private void updateShopStatusUI() {
        if (currentRestaurant != null) {
            boolean isOpen = currentRestaurant.isOpen();

            // Update button text and style
            if (shopStatusButton != null) {
                if (isOpen) {
                    shopStatusButton.setText("🔴 Close Shop");
                    shopStatusButton.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, #e74c3c, #c0392b); -fx-background-radius: 25; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(231,76,60,0.4), 10, 0, 0, 5);");
                } else {
                    shopStatusButton.setText("🟢 Open Shop");
                    shopStatusButton.setStyle("-fx-background-color: linear-gradient(from 0% 0% to 100% 100%, #27ae60, #2ecc71); -fx-background-radius: 25; -fx-cursor: hand; -fx-effect: dropshadow(gaussian, rgba(46,204,113,0.4), 10, 0, 0, 5);");
                }
            }

            // Update status badge
            if (statusBadge != null) {
                if (isOpen) {
                    statusBadge.setStyle("-fx-background-color: #4CAF50; -fx-background-radius: 20; -fx-padding: 5 15;");
                    if (statusIcon != null) statusIcon.setText("🟢");
                    if (statusText != null) statusText.setText("Open");
                } else {
                    statusBadge.setStyle("-fx-background-color: #FF5252; -fx-background-radius: 20; -fx-padding: 5 15;");
                    if (statusIcon != null) statusIcon.setText("🔴");
                    if (statusText != null) statusText.setText("Closed");
                }
            }

            System.out.println("🔄 UI Updated - Shop is now: " + (isOpen ? "OPEN" : "CLOSED"));
        }
    }

    /**
     * Toggle shop status (Open/Close)
     */
    @FXML
    private void toggleShopStatus() {
        if (currentRestaurant == null) return;

        boolean newStatus = !currentRestaurant.isOpen();
        String action = newStatus ? "open" : "close";
        String message = newStatus ?
                "Are you sure you want to OPEN your shop?" :
                "Are you sure you want to CLOSE your shop? Customers will not be able to order.";

        // Confirm with user
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Shop Status Change");
        confirmAlert.setHeaderText(newStatus ? "Open Shop?" : "Close Shop?");
        confirmAlert.setContentText(message);

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            // Update in database
            if (updateShopStatusInDatabase(newStatus)) {
                // Update local object
                currentRestaurant.setOpen(newStatus);

                // Update UI
                updateShopStatusUI();

                // Show success message
                Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                successAlert.setTitle("Success");
                successAlert.setHeaderText(null);
                successAlert.setContentText(newStatus ?
                        "Your shop is now OPEN! Customers can place orders." :
                        "Your shop is now CLOSED. Customers cannot place orders.");
                successAlert.showAndWait();

                System.out.println("✅ Shop status changed to: " + (newStatus ? "OPEN" : "CLOSED"));
            } else {
                showAlert("Error", "Failed to update shop status. Please try again.");
            }
        }
    }

    /**
     * Update shop status in database
     */
    private boolean updateShopStatusInDatabase(boolean isOpen) {
        String query = "UPDATE restaurant_list SET is_open = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setBoolean(1, isOpen);
            pstmt.setInt(2, currentRestaurant.getId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * ✅ NEW: View Complaints from customers
     */
    @FXML
    private void viewComplaints() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ComplaintsView.fxml"));
            Parent root = loader.load();

            ComplaintsViewController controller = loader.getController();
            if (currentRestaurant != null) {
                controller.setRestaurant(currentRestaurant);
            }

            loadIntoDashboard(root);
            System.out.println("✅ Navigated to Complaints View");

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot load Complaints page: " + e.getMessage());
        }
    }

    @FXML
    void logOut(MouseEvent event) throws IOException {
        // Clear current restaurant
        ResLoginController.setCurrentRestaurant(null);

        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.close();

        // Create new stage
        Stage newStage = new Stage();
        Parent root = FXMLLoader.load(getClass().getResource("/com/example/fooddeliveryservice/home.fxml"));

        Scene scene = new Scene(root);
        newStage.setScene(scene);
        newStage.setTitle("Food Delivery Service - Home");
        newStage.setMaximized(true);
        newStage.show();
    }

    @FXML
    void addmenu(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AddMenu.fxml"));
            Parent root = loader.load();

            AddMenuController controller = loader.getController();
            if (currentRestaurant != null) {
                controller.setRestaurant(currentRestaurant);
            }

            loadIntoDashboard(root);
            System.out.println("✅ Navigated to Add Menu");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot load Add Menu page");
        }
    }

    @FXML
    void updatemenu(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("edit-menu.fxml"));
            Parent root = loader.load();

            EditMenuController controller = loader.getController();
            if (currentRestaurant != null) {
                controller.setRestaurant(currentRestaurant);
            }

            loadIntoDashboard(root);
            System.out.println("✅ Navigated to Edit Menu");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot load Edit Menu page");
        }
    }

    @FXML
    void order(MouseEvent mouseEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("order_summary.fxml"));
            Parent root = loader.load();

            OrderSummaryController controller = loader.getController();

            if (currentRestaurant != null) {
                controller.setRestaurantInfo(
                        currentRestaurant.getId(),
                        currentRestaurant.getName(),
                        currentRestaurant.getPlat(),
                        currentRestaurant.getPLng(),
                        currentRestaurant.getPhone(),
                        currentRestaurant.getAddress()
                );
            }

            loadIntoDashboard(root);
            System.out.println("✅ Navigated to Order Summary");

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot load Order Summary page: " + e.getMessage());
        }
    }

    @FXML
    void transaction(MouseEvent mouseEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("transcation.fxml"));
            Parent root = loader.load();
            loadIntoDashboard(root);
            System.out.println("✅ Navigated to Transaction");
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot load Transaction page");
        }
    }



    private void loadIntoDashboard(Parent root) {
        if (dashboard != null) {
            dashboard.getChildren().clear();
            dashboard.getChildren().add(root);

            AnchorPane.setTopAnchor(root, 0.0);
            AnchorPane.setBottomAnchor(root, 0.0);
            AnchorPane.setLeftAnchor(root, 0.0);
            AnchorPane.setRightAnchor(root, 0.0);

            dashboard.setMaxWidth(Double.MAX_VALUE);
            dashboard.setMaxHeight(Double.MAX_VALUE);
        }
    }

    /**
     * View Order History for this restaurant
     */
    @FXML
    private void viewOrderHistory() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/order_history_restaurant.fxml"));
            Parent root = loader.load();

            OrderHistoryForRestaurantController controller = loader.getController();

            if (currentRestaurant != null) {
                controller.setRestaurantName(currentRestaurant.getName());
                controller.loadOrderHistory();
            }

            loadIntoDashboard(root);
            System.out.println("✅ Navigated to Order History");

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot load Order History page: " + e.getMessage());
        }
    }


    @FXML
    private void viewAgentEarnings() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AgentEarningsView.fxml"));
            Parent root = loader.load();

            AgentEarningsController controller = loader.getController();
            if (currentRestaurant != null) {
                controller.setRestaurant(currentRestaurant);
            }

            loadIntoDashboard(root);
            System.out.println("✅ Navigated to Agent Earnings View");

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot load Agent Earnings page: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setRestaurant(Restaurant currentRestaurant) {
        this.currentRestaurant=currentRestaurant;
    }
}