package com.example.fooddeliveryservice;

import javafx.beans.property.SimpleDoubleProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class userOrderHistoryController implements Initializable {

    @FXML
    private TableView<Order> historyTable;
    @FXML
    private TableColumn<Order, String> itemNameColumn;
    @FXML
    private TableColumn<Order, String> restaurantColumn;
    @FXML
    private TableColumn<Order, Integer> quantityColumn;
    @FXML
    private TableColumn<Order, String> addressColumn;
    @FXML
    private TableColumn<Order, String> phoneColumn;
    @FXML
    private TableColumn<Order, Double> subtotalColumn;
    @FXML
    private TableColumn<Order, Double> deliveryFeeColumn;
    @FXML
    private TableColumn<Order, String> statusColumn;

    @FXML
    private TextField searchField;
    @FXML
    private Label totalOrdersLabel;

    private ObservableList<Order> historyList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTableColumns();
        loadOrderHistory();

        // Add search listener for real-time search
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            handleSearch();
        });
    }

    private void setupTableColumns() {
        // Set up cell value factories
        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
        restaurantColumn.setCellValueFactory(new PropertyValueFactory<>("restaurantName"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        deliveryFeeColumn.setCellValueFactory(new PropertyValueFactory<>("deliveryFee"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        // ✅ Subtotal column - show total - delivery fee
        subtotalColumn.setCellValueFactory(cellData -> {
            Order order = cellData.getValue();
            double subtotal = order.getTotalAmount() - order.getDeliveryFee();
            return new SimpleDoubleProperty(subtotal).asObject();
        });

        // Format subtotal column
        subtotalColumn.setCellFactory(col -> new TableCell<Order, Double>() {
            @Override
            protected void updateItem(Double amount, boolean empty) {
                super.updateItem(amount, empty);
                if (empty || amount == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.0f Ks", amount));
                }
            }
        });

        // Format delivery fee column
        deliveryFeeColumn.setCellFactory(col -> new TableCell<Order, Double>() {
            @Override
            protected void updateItem(Double fee, boolean empty) {
                super.updateItem(fee, empty);
                if (empty || fee == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.0f Ks", fee));
                }
            }
        });
    }

//    @FXML
//    private void loadOrderHistory() {
//        historyList.clear();
//
//        String query = "SELECT u.id, u.itemName, u.resName, u.qua, u.address, u.phone, " +
//                "u.total, u.deli_fee, u.order_date, u.status, " +
//                "r.rlat, r.rlng " +
//                "FROM userorder u " +
//                "LEFT JOIN restaurant_list r ON u.resName = r.res_name " +
//                "ORDER BY u.id DESC";
//
//        try (Connection conn = DBConnection.getConnection();
//             Statement stmt = conn.createStatement();
//             ResultSet rs = stmt.executeQuery(query)) {
//
//            int rowCount = 0;
//            while (rs.next()) {
//                rowCount++;
//
//                double totalAmount = rs.getDouble("total");
//                double deliveryFee = rs.getDouble("deli_fee");
//                double subtotal = totalAmount - deliveryFee;
//
//                // Debug: Print values to console
//                System.out.println("Order " + rowCount + ":");
//                System.out.println("  Item: " + rs.getString("itemName"));
//                System.out.println("  Total Amount: " + totalAmount);
//                System.out.println("  Delivery Fee: " + deliveryFee);
//                System.out.println("  Subtotal (Total - Delivery Fee): " + subtotal);
//                System.out.println("---");
//
//                Order order = new Order(
//                        rs.getString("itemName"),
//                        rs.getString("resName"),
//                        rs.getInt("qua"),
//                        rs.getString("address"),
//                        rs.getString("phone"),
//                        totalAmount,      // Total amount (with delivery fee)
//                        deliveryFee,      // Delivery fee
//                        rs.getDouble("rlat"),
//                        rs.getDouble("rlng")
//                );
//
//                // Set additional fields
//                order.setId(rs.getInt("id"));
//                order.setOrderDate(rs.getTimestamp("order_date"));
//                order.setStatus(rs.getString("status"));
//
//                historyList.add(order);
//            }
//
//            historyTable.setItems(historyList);
//            totalOrdersLabel.setText(String.valueOf(historyList.size()));
//
//            System.out.println("✅ Loaded " + historyList.size() + " order history items");
//
//            if (historyList.isEmpty()) {
//                System.out.println("⚠️ No orders found in database");
//                showAlert(Alert.AlertType.INFORMATION, "No Orders", "No order history found.");
//            }
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//            showAlert(Alert.AlertType.ERROR, "Database Error",
//                    "Failed to load order history: " + e.getMessage());
//        }
//    }

    @FXML
    private void loadOrderHistory() {
        historyList.clear();

        // ✅ ၁. လက်ရှိ Login ဝင်ထားတဲ့ User ID ကို UserSession ကနေ ယူပါ
        int currentUserId = UserSession.getInstance().getUserId();

        // ✅ ၂. Login မဝင်ထားရင် သတိပေးပါ
        if (currentUserId == -1) {
            showAlert(Alert.AlertType.WARNING, "Not Logged In",
                    "Please login first to view your order history.");
            return;
        }

        System.out.println("✅ Loading orders for User ID: " + currentUserId);

        // ✅ ၃. WHERE user_id = ? ထည့်ထားတဲ့ Query
        String query = "SELECT u.id, u.itemName, u.resName, u.qua, u.address, u.phone, " +
                "u.total, u.deli_fee, u.order_date, u.status, " +
                "r.rlat, r.rlng " +
                "FROM userorder u " +
                "LEFT JOIN restaurant_list r ON u.resName = r.res_name " +
                "WHERE u.user_id = ? " +           // 👈 အရေးကြီးဆုံး
                "ORDER BY u.id DESC";

        // ✅ ၄. PreparedStatement သုံးပါ (Statement မသုံးရ)
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            // Parameter ကို Set လုပ်ပါ
            pstmt.setInt(1, currentUserId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order(
                            rs.getString("itemName"),
                            rs.getString("resName"),
                            rs.getInt("qua"),
                            rs.getString("address"),
                            rs.getString("phone"),
                            rs.getDouble("total"),
                            rs.getDouble("deli_fee"),
                            rs.getDouble("rlat"),
                            rs.getDouble("rlng")
                    );

                    order.setId(rs.getInt("id"));
                    order.setOrderDate(rs.getTimestamp("order_date"));
                    order.setStatus(rs.getString("status"));

                    historyList.add(order);
                }
            }

            historyTable.setItems(historyList);
            totalOrdersLabel.setText(String.valueOf(historyList.size()));

            System.out.println("✅ Loaded " + historyList.size() + " orders for user ID: " + currentUserId);

            if (historyList.isEmpty()) {
                System.out.println("⚠️ No orders found for this user");
                // showAlert မလုပ်ပါနဲ့ (ပုံမှန်ဖြစ်နိုင်တယ်)
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Failed to load order history: " + e.getMessage());
        }
    }

    @FXML
    private void handleSearch() {
        String keyword = searchField.getText().toLowerCase().trim();

        if (keyword.isEmpty()) {
            historyTable.setItems(historyList);
            totalOrdersLabel.setText(String.valueOf(historyList.size()));
            return;
        }

        ObservableList<Order> filteredList = FXCollections.observableArrayList();
        for (Order order : historyList) {
            if (order.getItemName() != null &&
                    order.getItemName().toLowerCase().contains(keyword)) {
                filteredList.add(order);
            } else if (order.getRestaurantName() != null &&
                    order.getRestaurantName().toLowerCase().contains(keyword)) {
                filteredList.add(order);
            }
        }

        historyTable.setItems(filteredList);
        totalOrdersLabel.setText(String.valueOf(filteredList.size()));

        System.out.println("🔍 Search results: " + filteredList.size() + " orders found for '" + keyword + "'");
    }

    @FXML
    private void refreshOrders() {
        loadOrderHistory();
        searchField.clear();
        showAlert(Alert.AlertType.INFORMATION, "Refreshed", "Order history has been refreshed.");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}