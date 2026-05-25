package com.example.fooddeliveryservice;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.*;

public class DeliOrderController implements Initializable {

    @FXML
    private ScrollPane scrollPane;
    @FXML
    private VBox mainContainer;
    @FXML
    private VBox restaurantCard;
    @FXML
    private GridPane ordersGrid;
    @FXML
    private Button selectAllBtn;
    @FXML
    private Button deselectAllBtn;
    @FXML
    private Button confirmAssignBtn;

    private ObservableList<TransactionItem> transactionOrders = FXCollections.observableArrayList();

    private int restaurantId;
    private String restaurantName;
    private double restaurantLat;
    private double restaurantLng;
    private String restaurantAddress;
    private DeliveryPerson currentAgent;
//    private double agentDistance;

    private final String[] foodIcons = {"🍕", "🍔", "🍟", "🥗", "🍜", "🍛", "🥘", "🍣"};

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        currentAgent = DeliveryPerson.getCurrentAgent();

        if (currentAgent == null) {
            showNoOrderMessage("No agent logged in");
            return;
        }

        // Setup button actions
        selectAllBtn.setOnAction(e -> selectAllOrders(true));
        deselectAllBtn.setOnAction(e -> selectAllOrders(false));
        confirmAssignBtn.setOnAction(e -> handleConfirmSelectedOrders());

        loadOrdersFromDatabase();
    }

    private void selectAllOrders(boolean select) {
        for (TransactionItem item : transactionOrders) {
            item.setSelected(select);
        }
        displayOrders();
    }

        public void setCurrentAgent(DeliveryPerson agent) {
        this.currentAgent = agent;
        System.out.println("👤 Agent set in controller: " + agent.getName());

        // Load orders from database
        loadOrdersFromDatabase();
    }

    private void loadOrdersFromDatabase() {
        String sql = "SELECT t.id AS transaction_id, t.userorder_id, t.restaurant_id, " +
                "uo.itemName, uo.resName, uo.qua AS quantity, uo.total AS total_amount, " +
                "uo.deli_fee, uo.address, uo.phone, r.rlat, r.rlng, r.address AS restaurant_address " +
                "FROM transactions t " +
                "JOIN userorder uo ON t.userorder_id = uo.id " +
                "JOIN restaurant_list r ON t.restaurant_id = r.id " +
                "WHERE t.agent_id = ? AND t.status = 'Assigned'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentAgent.getDeliPerId());
            ResultSet rs = pstmt.executeQuery();

            transactionOrders.clear();

            while (rs.next()) {
                int transactionId = rs.getInt("transaction_id");
                int userorderId = rs.getInt("userorder_id");
                int restaurantId = rs.getInt("restaurant_id");
                String itemName = rs.getString("itemName");
                String resName = rs.getString("resName");
                int quantity = rs.getInt("quantity");
                double totalAmount = rs.getDouble("total_amount");
                double deliFee = rs.getDouble("deli_fee");
                String address = rs.getString("address");
                String phone = rs.getString("phone");
                double rlat = rs.getDouble("rlat");
                double rlng = rs.getDouble("rlng");
                String resAddress = rs.getString("restaurant_address");

                double subtotal = totalAmount - deliFee;

                if (this.restaurantId == 0) {
                    this.restaurantId = restaurantId;
                    this.restaurantName = resName;
                    this.restaurantLat = rlat;
                    this.restaurantLng = rlng;
                    this.restaurantAddress = resAddress;
                   // this.agentDistance = calculateDistanceToRestaurant();
                }

                TransactionItem item = new TransactionItem(transactionId, userorderId, restaurantId,
                        itemName, resName, quantity, subtotal, deliFee, address, phone, "Assigned",
                        rlat, rlng, currentAgent.getDeliPerId());

                transactionOrders.add(item);
            }

            if (transactionOrders.isEmpty()) {
                showNoOrderMessage("No assigned orders found.");
            } else {
                updateRestaurantCard();
                displayOrders();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showNoOrderMessage("Database error: " + e.getMessage());
        }
    }

    private void updateRestaurantCard() {
        restaurantCard.getChildren().clear();

        HBox restaurantRow = new HBox(12);
        restaurantRow.setAlignment(Pos.CENTER_LEFT);

        Label resIcon = new Label("🏪");
        resIcon.setFont(Font.font("System", 28));

        VBox resInfo = new VBox(4);
        Label resNameLabel = new Label(restaurantName);
        resNameLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        Label resAddressLabel = new Label(restaurantAddress);
        resAddressLabel.setFont(Font.font("System", 11));
        resAddressLabel.setWrapText(true);
        resInfo.getChildren().addAll(resNameLabel, resAddressLabel);

//        Label distanceLabel = new Label(String.format("📏 Distance: %.2f km", agentDistance));
//       distanceLabel.setStyle("-fx-text-fill: #FF6B6B; -fx-font-size: 12; -fx-font-weight: bold;");

        restaurantRow.getChildren().addAll(resIcon, resInfo);
        restaurantCard.getChildren().addAll(restaurantRow);
    }

    private void displayOrders() {
        ordersGrid.getChildren().clear();

        int row = 0, col = 0;
        for (int i = 0; i < transactionOrders.size(); i++) {
            VBox card = createOrderCard(transactionOrders.get(i), i);
            ordersGrid.add(card, col, row);
            col++;
            if (col >= 2) {
                col = 0;
                row++;
            }
        }
    }


    private VBox createOrderCard(TransactionItem item, int index) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 16; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 8, 0, 0, 2);");
        card.setPadding(new Insets(15));


        HBox topRow = new HBox(10);
        topRow.setAlignment(Pos.CENTER_LEFT);
        CheckBox checkBox = new CheckBox();


        checkBox.setSelected(item.isSelected());


        checkBox.selectedProperty().addListener((obs, oldVal, newVal) -> {
            item.setSelected(newVal);
            System.out.println("Checkbox toggled for order: " + (index + 1) + " -> " + newVal);
        });

        Label title = new Label("ORDER #" + (index + 1));
        title.setStyle("-fx-font-weight: bold; -fx-text-fill: #3498DB;");
        topRow.getChildren().addAll(checkBox, title);


        Label itemName = new Label(foodIcons[index % foodIcons.length] + " " + item.getItemName() + "  x" + item.getQuantity());
        itemName.setWrapText(true);
        itemName.setStyle("-fx-font-weight: bold; -fx-font-size: 14;");


        Label address = new Label("📍 " + item.getAddress());
        address.setWrapText(true);
        address.setStyle("-fx-font-size: 11; -fx-text-fill: #666;");


        Label phone = new Label("📞 " + item.getPhone());
        phone.setStyle("-fx-font-size: 11; -fx-text-fill: #27AE60;");


        double total = item.getSubtotal() + item.getDeliFee();
        Label price = new Label(String.format("💰 TOTAL: %,.0f MMK", total));
        price.setStyle("-fx-font-weight: bold; -fx-text-fill: #E74C3C; -fx-font-size: 14;");

        card.getChildren().addAll(topRow, itemName, address, phone, price);
        return card;
    }

    private void handleConfirmSelectedOrders() {
        List<TransactionItem> selected = new ArrayList<>();

        System.out.println("=== Checking selected orders ===");
        System.out.println("Total orders: " + transactionOrders.size());

        for (TransactionItem item : transactionOrders) {
            System.out.println("Order: " + item.getItemName() + " - isSelected: " + item.isSelected());
            if (item.isSelected()) {
                selected.add(item);
            }
        }

        System.out.println("Selected count: " + selected.size());

        if (selected.isEmpty()) {
            showAlert("No Selection", "Please select at least one order.");
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirm Delivery");
        confirm.setContentText("Mark " + selected.size() + " order(s) as DELIVERED?");

        if (confirm.showAndWait().get() == ButtonType.OK) {
            markAsDelivered(selected);
        }
    }

    private void markAsDelivered(List<TransactionItem> selected) {
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            String sql = "UPDATE transactions SET status = 'Delivered', assigned_at = NOW() WHERE id = ?";

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                for (TransactionItem item : selected) {
                    pstmt.setInt(1, item.getTransactionId());
                    pstmt.addBatch();
                }
                int[] results = pstmt.executeBatch();
                conn.commit();

                transactionOrders.removeAll(selected);

                updateAgentAvailability(0);

                if (transactionOrders.isEmpty()) {
                    showNoOrderMessage("All orders delivered!");
                } else {
                    displayOrders();
                    showAlert("Success", selected.size() + " order(s) delivered!\nAgent is now NOT AVAILABLE");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Database error: " + e.getMessage());
        }
    }

    private void updateAgentAvailability(int availability) {
        System.out.println("🔍 Updating agent availability to: " + (availability == 1 ? "Available" : "Not Available"));
        System.out.println("🔍 Agent ID: " + currentAgent.getDeliPerId());

        String sql = "UPDATE delivery_person SET is_ava = ? WHERE deliperId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, availability);
            pstmt.setInt(2, currentAgent.getDeliPerId());
            int result = pstmt.executeUpdate();

            System.out.println("✅ Rows affected: " + result);

            if (result > 0) {
                System.out.println("✅ Agent availability updated successfully!");
            } else {
                System.out.println("❌ No agent found with ID: " + currentAgent.getDeliPerId());
            }

        } catch (SQLException e) {
            System.err.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private void showNoOrderMessage(String message) {
        Platform.runLater(() -> {
            mainContainer.getChildren().clear();
            Label label = new Label(message);
            label.setStyle("-fx-font-size: 16; -fx-text-fill: #999;");
            mainContainer.getChildren().add(label);
        });
    }

    private void showAlert(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @FXML
    private Button backButton;
    @FXML
    private void goBack() {
        System.out.println("Navigating back to dashboard");
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("deliDashboard.fxml"));
            Parent dashboardView = loader.load();
            if (backButton != null && backButton.getScene() != null) {
                backButton.getScene().setRoot(dashboardView);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
