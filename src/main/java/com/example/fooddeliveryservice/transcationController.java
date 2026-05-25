package com.example.fooddeliveryservice;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.geometry.Pos;
import javafx.scene.paint.Color;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class transcationController implements Initializable {

    @FXML
    private TableView<TransactionItem> transactionTable;
    @FXML
    private TableColumn<TransactionItem, String> itemNameColumn;
//    @FXML
//    private TableColumn<TransactionItem, String> restaurantColumn;
    @FXML
    private TableColumn<TransactionItem, Integer> quantityColumn;
    @FXML
    private TableColumn<TransactionItem, String> addressColumn;
    @FXML
    private TableColumn<TransactionItem, String> phoneColumn;
    @FXML
    private TableColumn<TransactionItem, Double> subtotalColumn;
    @FXML
    private TableColumn<TransactionItem, String> paymentmethod;
    @FXML
    private TableColumn<TransactionItem, String> statusColumn;


//    @FXML
//    private TableColumn<TransactionItem, Double> restaurantLatColumn;
//    @FXML
//    private TableColumn<TransactionItem, Double> restaurantLngColumn;
    @FXML
    private TableColumn<TransactionItem, Integer> transactionIdColumn;

    @FXML
    private Label transactionCountLabel;
    @FXML
    private Label selectedCountLabel;
    @FXML
    private Label restaurantFilterLabel;

    private ObservableList<TransactionItem> transactionItems = FXCollections.observableArrayList();
    private String currentRestaurantName;
    private String currentRestaurantCity;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("🚀 transactionController initializing...");
        setupTableColumns();
        setupSelectionListener();

        Restaurant currentRestaurant = ResLoginController.getCurrentRestaurant();
        if (currentRestaurant != null) {
            this.currentRestaurantName = currentRestaurant.getName();
            this.currentRestaurantCity = currentRestaurant.getCity();
            System.out.println("🏪 Transaction controller for restaurant: " + currentRestaurantName);
            System.out.println("📍 Restaurant city: " + currentRestaurantCity);

            if (restaurantFilterLabel != null) {
                restaurantFilterLabel.setText("Showing transactions for: " + currentRestaurantName + " (" + currentRestaurantCity + ")");
            }
        } else {
            System.out.println("⚠️ No restaurant info found in transaction controller");
        }

        loadTransactionsFromDatabase();
        System.out.println("✅ transactionController initialized");
    }

    private void setupTableColumns() {
        transactionIdColumn.setCellValueFactory(new PropertyValueFactory<>("transactionId"));
        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
     //   restaurantColumn.setCellValueFactory(new PropertyValueFactory<>("restaurantName"));
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        subtotalColumn.setCellValueFactory(new PropertyValueFactory<>("subtotal"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
       // paymentmethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

        paymentmethod.setCellValueFactory(new PropertyValueFactory<>("paymentMethod"));

//        if (restaurantLatColumn != null) {
//            restaurantLatColumn.setCellValueFactory(new PropertyValueFactory<>("restaurantLat"));
//        }
//        if (restaurantLngColumn != null) {
//            restaurantLngColumn.setCellValueFactory(new PropertyValueFactory<>("restaurantLng"));
//        }

        // Format subtotal column
        subtotalColumn.setCellFactory(col -> new TableCell<TransactionItem, Double>() {
            @Override
            protected void updateItem(Double subtotal, boolean empty) {
                super.updateItem(subtotal, empty);
                if (empty || subtotal == null) {
                    setText(null);
                } else {
                    setText(String.format("%,d Ks", subtotal.intValue()));
                    setAlignment(Pos.CENTER_RIGHT);
                }
            }
        });

        // Format status column with colors
        statusColumn.setCellFactory(col -> new TableCell<TransactionItem, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                } else {
                    setText(status);
                    setAlignment(Pos.CENTER);
                    if ("Confirmed".equals(status)) {
                        setTextFill(Color.GREEN);
                        setStyle("-fx-font-weight: bold;");
                    } else if ("Assigned".equals(status)) {
                        setTextFill(Color.BLUE);
                        setStyle("-fx-font-weight: bold;");
                    } else if ("Pending".equals(status)) {
                        setTextFill(Color.ORANGE);
                    } else if ("Cancelled".equals(status)) {
                        setTextFill(Color.RED);
                    }
                }
            }
        });

        // ✅ Format payment method column
        paymentmethod.setCellFactory(col -> new TableCell<TransactionItem, String>() {
            @Override
            protected void updateItem(String paymentMethod, boolean empty) {
                super.updateItem(paymentMethod, empty);
                if (empty || paymentMethod == null) {
                    setText(null);
                } else {
                    setText(paymentMethod);
                    setAlignment(Pos.CENTER);
                    if ("COD".equals(paymentMethod)) {
                        setTextFill(Color.ORANGE);
                        setStyle("-fx-font-weight: bold;");
                    } else {
                        setTextFill(Color.GREEN);
                        setStyle("-fx-font-weight: bold;");
                    }
                }
            }
        });

    }



    private void setupSelectionListener() {
        transactionTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
        transactionTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            updateSelectedCount();
        });
    }

    private void updateSelectedCount() {
        int count = transactionTable.getSelectionModel().getSelectedItems().size();
        if (selectedCountLabel != null) {
            selectedCountLabel.setText("Selected: " + count);
        }
    }

    /**
     * Load transactions for current restaurant
     */
    private void loadTransactionsFromDatabase() {
        if (currentRestaurantName == null || currentRestaurantName.isEmpty()) {
            System.out.println("⚠️ No restaurant name set, cannot load transactions");
            return;
        }

        String sql =
                "SELECT " +
                        "   t.id AS transaction_id, " +
                        "   t.userorder_id, " +
                        "   t.restaurant_id, " +
                        "   t.agent_id, " +
                        "   t.status, " +
                        "   t.payment_method,"+
                        "   t.assigned_at, " +
                        "   uo.itemName AS item_name, " +
//                        "   uo.resName AS res_name, " +
                        "   uo.qua AS quantity, " +
                        "   uo.total AS total_amount, " +
                        "   uo.deli_fee AS deli_fee, " +
                        "   uo.address, " +
                        "   uo.phone, " +
                        "   r.rlat AS restaurant_lat, " +
                        "   r.rlng AS restaurant_lng, " +
                        "   r.city AS restaurant_city " +
                        "FROM transactions t " +
                        "JOIN userorder uo ON t.userorder_id = uo.id " +
                        "JOIN restaurant_list r ON t.restaurant_id = r.id " +
                        "WHERE r.res_name = ? " +
                        "AND (t.status = 'Confirmed' OR t.status = 'Assigned') " +
                        "ORDER BY t.id DESC";

        System.out.println("\n🔍 Loading transactions for restaurant: " + currentRestaurantName);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, currentRestaurantName);
            ResultSet rs = pstmt.executeQuery();

            transactionItems.clear();
            int count = 0;

            while (rs.next()) {
                int transactionId = rs.getInt("transaction_id");
                int userorderId = rs.getInt("userorder_id");
                int restaurantId = rs.getInt("restaurant_id");
                int agentId = rs.getInt("agent_id");
                String status = rs.getString("status");
                String paymentMethod = rs.getString("payment_method");
                Timestamp assignedAt = rs.getTimestamp("assigned_at");

                String itemName = rs.getString("item_name");
//                String resName = rs.getString("res_name");
                int quantity = rs.getInt("quantity");
                double totalAmount = rs.getDouble("total_amount");
                double deliFee = rs.getDouble("deli_fee");
                String address = rs.getString("address");
                String phone = rs.getString("phone");
                double restaurantLat = rs.getDouble("restaurant_lat");
                double restaurantLng = rs.getDouble("restaurant_lng");
                String restaurantCity = rs.getString("restaurant_city");


                if (restaurantCity != null && !restaurantCity.isEmpty()) {
                    this.currentRestaurantCity = restaurantCity;
                }

                double subtotal = totalAmount - deliFee;

//                System.out.println("📦 Found: " + itemName + " - " + status + " for " + resName);

                TransactionItem item = new TransactionItem(
                        transactionId, userorderId, restaurantId,
                        itemName, quantity, subtotal, deliFee,
                        address, phone, status,paymentMethod, restaurantLat, restaurantLng, agentId
                );
                item.setPaymentMethod(paymentMethod);

                if (assignedAt != null) {
                    item.setAssignedDate(assignedAt.toLocalDateTime());
                }

                transactionItems.add(item);
                count++;
            }

            transactionTable.setItems(transactionItems);
            if (transactionCountLabel != null) {
                transactionCountLabel.setText("Total: " + count);
            }
            System.out.println("✅ Loaded " + count + " transactions for " + currentRestaurantName);

            transactionTable.refresh();

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
            showErrorAlert("Database Error", "Failed to load transactions", e.getMessage());
        }
    }

    public void refreshTransactionTable() {
        System.out.println("🔄 Refreshing transaction table for " + currentRestaurantName);
        loadTransactionsFromDatabase();
    }

    private int findNearestConfirmedAgentForRestaurant(double resLat, double resLng) {
        if (currentRestaurantCity == null || currentRestaurantCity.isEmpty()) {
            System.out.println("⚠️ Restaurant city is unknown, cannot filter agents by city");
//            return findNearestAgentAnyCity(resLat, resLng);
        }

        System.out.println("🔍 Looking for agents in city: " + currentRestaurantCity);

        String sql = "SELECT id, deliperId, name, lat, lng, city, " +
                "(6371 * acos(cos(radians(?)) * cos(radians(lat)) * " +
                "cos(radians(lng) - radians(?)) + sin(radians(?)) * sin(radians(lat)))) AS distance " +
                "FROM delivery_person " +
                "WHERE status = 'confirmed' AND is_ava = 1 AND city = ? " +
                "ORDER BY distance " +
                "LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, resLat);
            pstmt.setDouble(2, resLng);
            pstmt.setDouble(3, resLat);
            pstmt.setString(4, currentRestaurantCity);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int deliperId = rs.getInt("deliperId");
                String name = rs.getString("name");
                String city = rs.getString("city");
                double distance = rs.getDouble("distance");
                System.out.println("✅ Found nearest confirmed agent in " + city + ":");
                System.out.println("   Name: " + name);
                System.out.println("   deliperId: " + deliperId);
                System.out.println("   Distance: " + String.format("%.2f", distance) + " km");
                return deliperId;
            } else {
                System.out.println("⚠️ No confirmed AND available agents found in " + currentRestaurantCity + "!");
                System.out.println("   Trying to find agents in other cities...");

//                return findNearestAgentAnyCity(resLat, resLng);
            }
        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
        }
        return -1;
    }

//    private int findNearestAgentAnyCity(double resLat, double resLng) {
//        String sql = "SELECT deliperId, name, lat, lng, city, " +
//                "(6371 * acos(cos(radians(?)) * cos(radians(lat)) * " +
//                "cos(radians(lng) - radians(?)) + sin(radians(?)) * sin(radians(lat)))) AS distance " +
//                "FROM delivery_person " +
//                "WHERE status = 'confirmed' AND is_ava = 1 " +
//                "ORDER BY distance " +
//                "LIMIT 1";
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(sql)) {
//
//            pstmt.setDouble(1, resLat);
//            pstmt.setDouble(2, resLng);
//            pstmt.setDouble(3, resLat);
//
//            ResultSet rs = pstmt.executeQuery();
//            if (rs.next()) {
//                int deliperId = rs.getInt("deliperId");
//                String name = rs.getString("name");
//                String city = rs.getString("city");
//                double distance = rs.getDouble("distance");
//                System.out.println("✅ Found nearest confirmed agent (any city):");
//                System.out.println("   Name: " + name + " (City: " + city + ")");
//                System.out.println("   deliperId: " + deliperId);
//                System.out.println("   Distance: " + String.format("%.2f", distance) + " km");
//                return deliperId;
//            } else {
//                System.out.println("❌ No confirmed AND available agents found anywhere!");
//            }
//        } catch (SQLException e) {
//            System.out.println("❌ SQL Error: " + e.getMessage());
//            e.printStackTrace();
//        }
//        return -1;
//    }

    /**
     * Get today's total deliveries for a specific agent
     */
    private int getAgentTodaysDeliveryCount(int agentId) {
        String sql = "SELECT todays_delivery_count FROM delivery_person WHERE deliperId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, agentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("todays_delivery_count");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error getting agent's today delivery count: " + e.getMessage());
            e.printStackTrace();
        }
        return 0;
    }

    /**
     * Get today's total earnings for a specific agent
     */
    private double getAgentTodaysEarnings(int agentId) {
        String sql = "SELECT daily_earnings FROM delivery_person WHERE deliperId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, agentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("daily_earnings");
            }
        } catch (SQLException e) {
            System.out.println("❌ Error getting agent's today earnings: " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }

    @FXML
    public void sendToDelivery(ActionEvent event) {
        ObservableList<TransactionItem> selectedItems = transactionTable.getSelectionModel().getSelectedItems();

        if (selectedItems.isEmpty()) {
            showErrorAlert("No Selection", "Please select transactions to send to delivery", "");
            return;
        }

        // Calculate total delivery fee for selected items
        double totalDeliveryFee = 0;
        for (TransactionItem item : selectedItems) {
            totalDeliveryFee += item.getDeliveryFee();
        }

        int nearestAgentId = findNearestConfirmedAgentForRestaurant(
                selectedItems.get(0).getRestaurantLat(),
                selectedItems.get(0).getRestaurantLng());

        if (nearestAgentId == -1) {
            showErrorAlert("Error", "No confirmed and available agents found",
                    "Please make sure there are confirmed delivery persons in " +
                            (currentRestaurantCity != null ? currentRestaurantCity : "your city") +
                            " who are available.");
            return;
        }

        String agentName = getAgentNameById(nearestAgentId);
        String agentCity = getAgentCityById(nearestAgentId);

        int todaysCount = getAgentTodaysDeliveryCount(nearestAgentId);
        double todaysEarnings = getAgentTodaysEarnings(nearestAgentId);

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Assignment");
        confirmAlert.setHeaderText("Send to Delivery");
        confirmAlert.setContentText(String.format(
                "🏪 Restaurant: %s (%s)\n" +
                        "🛵 Agent: %s (ID: %d) - City: %s\n" +
                        "📦 Orders: %d\n" +
                        "💰 Total delivery fee: %,d Ks\n\n" +
//                        "📊 Agent's Today Stats:\n" +
//                        "   • Deliveries today: %d\n" +
//                        "   • Earnings today: %,d Ks\n" +
//                        "   • After this assignment: %d deliveries, %,d Ks\n\n" +
                        "Send to this agent?",
                currentRestaurantName, currentRestaurantCity,
                agentName, nearestAgentId, agentCity,
                selectedItems.size(), (int)totalDeliveryFee,
                todaysCount, (int)todaysEarnings,
                todaysCount + selectedItems.size(),
                (int)(todaysEarnings + totalDeliveryFee)
        ));

        Optional<ButtonType> result = confirmAlert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean success = assignToSpecificAgent(selectedItems, nearestAgentId);

            if (success) {
                refreshTransactionTable();
                showInfoAlert(
                        "✅ Sent to Delivery",
                        "Orders sent to: " + agentName + " (" + agentCity + ")",
                        String.format(
                                "• %d orders assigned\n" +
                                        "• Delivery fee: %,d Ks\n" +
                                        "• Agent's total today: %,d Ks",
                                selectedItems.size(), (int)totalDeliveryFee,
                                (int)(todaysEarnings + totalDeliveryFee)
                        )
                );
            } else {
                showErrorAlert("Error", "Failed to assign orders", "");
            }
        }
    }

    /**
     * Get agent city by ID
     */
    private String getAgentCityById(int agentId) {
        String sql = "SELECT city FROM delivery_person WHERE deliperId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, agentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("city");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown";
    }


    /**
     * Assign to specific agent (without updating earnings yet)
     * Earnings will be updated when agent confirms the order
     */
    private boolean assignToSpecificAgent(ObservableList<TransactionItem> items, int agentDeliperId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 1. Update transaction status to 'Assigned' (not earning yet)
            String updateTransSql = "UPDATE transactions SET status = 'Assigned', agent_id = ?, assigned_at = NOW() WHERE id = ?";
            PreparedStatement transStmt = conn.prepareStatement(updateTransSql);

            for (TransactionItem item : items) {
                transStmt.setInt(1, agentDeliperId);
                transStmt.setInt(2, item.getTransactionId());
                transStmt.addBatch();
            }

            int[] transResults = transStmt.executeBatch();
            conn.commit();

            System.out.println("✅ Updated " + transResults.length + " transactions to 'Assigned'");
            System.out.println("⏳ Earnings will be added when agent confirms the order");

            return transResults.length > 0;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            System.out.println("❌ Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Get agent name by ID
     */
    private String getAgentNameById(int agentId) {
        String sql = "SELECT name FROM delivery_person WHERE deliperId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, agentId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getString("name");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "Unknown";
    }

    @FXML
    public void selectAll(ActionEvent event) {
        transactionTable.getSelectionModel().selectAll();
    }

    @FXML
    public void refreshTable() {
        refreshTransactionTable();
    }

    private void showInfoAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void showErrorAlert(String title, String header, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.showAndWait();
    }
}