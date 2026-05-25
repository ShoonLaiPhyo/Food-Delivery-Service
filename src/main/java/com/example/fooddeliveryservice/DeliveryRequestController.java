package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;
import javafx.scene.Node;
import java.io.*;
import java.net.URL;
import java.sql.*;
import javafx.scene.Parent;
import java.util.Optional;
import java.util.ResourceBundle;

public class DeliveryRequestController implements Initializable {

    @FXML
    private TableView<DeliveryPerson> deliveryTable;

    @FXML
    private TableColumn<DeliveryPerson, Integer> deliPerIdColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> nameColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> phoneColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> profilePhotoColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> emailColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> addressColumn;

    @FXML
    private TableColumn<DeliveryPerson, Void> actionColumn;

    @FXML
    private Label pendingCountLabel;

    private ObservableList<DeliveryPerson> masterData = FXCollections.observableArrayList();
    private FilteredList<DeliveryPerson> filteredData;
    private boolean isAddressWrapped = false;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        filteredData = new FilteredList<>(masterData, p -> true);
        setupTableColumns();
        loadDataFromDatabase();
        setupAddressColumn();
        setupActionColumn();

    }

    private void setupTableColumns() {
        deliPerIdColumn.setCellValueFactory(new PropertyValueFactory<>("deliPerId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));

        profilePhotoColumn.setCellValueFactory(new PropertyValueFactory<>("profilePhoto"));
        profilePhotoColumn.setCellFactory(col -> new TableCell<DeliveryPerson, String>() {
            private final ImageView imageView = new ImageView();

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item.isEmpty()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                try {
                    Image image = null;
                    if (item.startsWith("/")) {
                        image = new Image(getClass().getResourceAsStream(item));
                    } else {
                        File file = new File(item);
                        if (file.exists()) {
                            image = new Image(file.toURI().toString());
                        }
                    }
                    if (image != null && !image.isError()) {
                        imageView.setImage(image);
                        imageView.setFitWidth(40);
                        imageView.setFitHeight(40);
                        imageView.setPreserveRatio(true);
                        javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(20, 20, 20);
                        imageView.setClip(clip);
                        setGraphic(imageView);
                        setText(null);
                    } else {
                        setGraphic(null);
                        setText(null);
                    }
                } catch (Exception e) {
                    setGraphic(null);
                    setText(null);
                }
            }
        });
    }

    @FXML
    private void testConfirmOrder() {

        int testTransactionId = 1;
        int testAgentId = 1;
        double testDeliveryFee = 1000;

        boolean result = confirmOrderAndAddEarnings(testTransactionId, testAgentId, testDeliveryFee);

        if (result) {
            showAlert("Success", "Order confirmed and earnings added!");
        } else {
            showAlert("Failed", "Check console for errors");
        }
    }

    private void setupAddressColumn() {
        addressColumn.setCellFactory(col -> new TableCell<DeliveryPerson, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    setWrapText(isAddressWrapped);
                    if (isAddressWrapped) {
                        setMaxWidth(300);
                        setPrefHeight(60);
                        setStyle("-fx-padding: 5px; -fx-alignment: top-left; -fx-background-color: #f9f9f9;");
                        Tooltip tooltip = new Tooltip(item);
                        tooltip.setWrapText(true);
                        tooltip.setMaxWidth(400);
                        setTooltip(tooltip);
                    } else {
                        setPrefHeight(24);
                        setStyle("-fx-padding: 2px; -fx-alignment: center-left;");
                        if (item.length() > 40) {
                            setText(item.substring(0, 37) + "...");
                            Tooltip tooltip = new Tooltip(item);
                            tooltip.setWrapText(true);
                            tooltip.setMaxWidth(400);
                            setTooltip(tooltip);
                        } else {
                            setTooltip(null);
                        }
                    }
                }
            }
        });
    }

    private void setupActionColumn() {
        actionColumn.setCellFactory(col -> new TableCell<DeliveryPerson, Void>() {
            private final Button confirmBtn = new Button("Confirm");
            private final Button deleteBtn = new Button("Delete");
            private final HBox buttons = new HBox(10, confirmBtn, deleteBtn);

            {
                confirmBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 5;");
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-weight: bold; -fx-cursor: hand; -fx-background-radius: 5;");
                buttons.setAlignment(Pos.CENTER);
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    DeliveryPerson deliveryPerson = getTableView().getItems().get(getIndex());
                    confirmBtn.setOnAction(event -> handleConfirm(deliveryPerson));
                    deleteBtn.setOnAction(event -> handleDeleteFromAction(deliveryPerson));
                    setGraphic(buttons);
                }
            }
        });
    }


    private void handleConfirm(DeliveryPerson deliveryPerson) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Delivery Person");
        alert.setHeaderText("Confirm Delivery Person Registration");
        alert.setContentText("Are you sure you want to confirm " + deliveryPerson.getName() + "?\n\nThis will approve the delivery person for work.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean confirmed = DeliveryPersonDAO.confirmDeliveryPerson(deliveryPerson.getId());
            if (confirmed) {
                showAlert("Success", deliveryPerson.getName() + " has been confirmed successfully!");
                loadDataFromDatabase();
            } else {
                showAlert("Error", "Failed to confirm delivery person.");
            }
        }
    }

    private void handleDeleteFromAction(DeliveryPerson deliveryPerson) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Delivery Person");
        alert.setHeaderText("Delete Delivery Person");
        alert.setContentText("Are you sure you want to delete " + deliveryPerson.getName() + "?\n\nThis action cannot be undone!");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            boolean deleted = DeliveryPersonDAO.deleteDeliveryPerson(deliveryPerson.getId());
            if (deleted) {
                masterData.remove(deliveryPerson);
                updatePendingCount();
                showAlert("Success", "Delivery person deleted successfully.");
            } else {
                showAlert("Error", "Failed to delete delivery person.");
            }
        }
    }

    public boolean confirmOrderAndAddEarnings(int transactionId, int agentId, double deliveryFee) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            System.out.println("🔍 Attempting to confirm/deliver order - Transaction ID: " + transactionId + ", Agent ID: " + agentId);

            // 1. Check if order exists and is assigned to this agent
            String checkSql = "SELECT t.status, uo.deli_fee, uo.resName FROM transactions t " +
                    "JOIN userorder uo ON t.userorder_id = uo.id " +
                    "WHERE t.id = ? AND t.agent_id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkSql);
            checkStmt.setInt(1, transactionId);
            checkStmt.setInt(2, agentId);
            ResultSet rs = checkStmt.executeQuery();

            if (!rs.next()) {
                System.out.println("❌ Transaction not found or not assigned to this agent");
                conn.rollback();
                return false;
            }

            String currentStatus = rs.getString("status");
            double actualDeliveryFee = rs.getDouble("deli_fee");
            String restaurantName = rs.getString("resName");

            System.out.println("   Current status: " + currentStatus);
            System.out.println("   Delivery fee: " + actualDeliveryFee);
            System.out.println("   Restaurant: " + restaurantName);

            // Allow both 'Assigned' and 'Confirmed' to be updated to 'Delivered'
            if ("Delivered".equals(currentStatus)) {
                System.out.println("⚠️ Order already delivered");
                conn.rollback();
                return false;
            }

            // 2. Update transaction status to 'Delivered' (not Confirmed)
            String updateTransSql = "UPDATE transactions SET status = 'Delivered', completed_at = NOW() WHERE id = ? AND agent_id = ?";
            PreparedStatement transStmt = conn.prepareStatement(updateTransSql);
            transStmt.setInt(1, transactionId);
            transStmt.setInt(2, agentId);
            int transUpdated = transStmt.executeUpdate();

            if (transUpdated == 0) {
                System.out.println("❌ Failed to update transaction status");
                conn.rollback();
                return false;
            }
            System.out.println("✅ Transaction status updated to 'Delivered'");

            // 3. Update delivery_person earnings (NOW add to earnings)
            String updateEarningsSql =
                    "UPDATE delivery_person SET " +
                            "total_earnings = COALESCE(total_earnings, 0) + ?, " +
                            "daily_earnings = COALESCE(daily_earnings, 0) + ?, " +
                            "todays_delivery_count = COALESCE(todays_delivery_count, 0) + 1, " +
                            "last_earning_date = CURDATE() " +
                            "WHERE deliperId = ?";

            PreparedStatement earnStmt = conn.prepareStatement(updateEarningsSql);
            earnStmt.setDouble(1, actualDeliveryFee);
            earnStmt.setDouble(2, actualDeliveryFee);
            earnStmt.setInt(3, agentId);
            int earnUpdated = earnStmt.executeUpdate();

            if (earnUpdated == 0) {
                System.out.println("❌ Agent not found or update failed");
                conn.rollback();
                return false;
            }
            System.out.println("💰 Agent earnings updated: +" + actualDeliveryFee + " Ks");

            // 4. Record in settlement history
            String insertHistorySql =
                    "INSERT INTO agent_settlement_history " +
                            "(created_at, agent_id, daily_deliveries, daily_earnings, restaurant_name, settled_order_ids) " +
                            "VALUES (NOW(), ?, 1, ?, ?, ?)";

            PreparedStatement histStmt = conn.prepareStatement(insertHistorySql);
            histStmt.setInt(1, agentId);
            histStmt.setDouble(2, actualDeliveryFee);
            histStmt.setString(3, restaurantName);
            histStmt.setString(4, String.valueOf(transactionId));
            int historyInserted = histStmt.executeUpdate();

            System.out.println("📝 Settlement history recorded: " + (historyInserted > 0 ? "Yes" : "No"));

            conn.commit();
            System.out.println("🎉 Order delivery completed successfully!");
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.out.println("🔄 Transaction rolled back due to error");
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            System.out.println("❌ Error confirming order: " + e.getMessage());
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

    private void loadDataFromDatabase() {
        try {
            masterData.clear();
            masterData.addAll(DeliveryPersonDAO.getAllPendingDeliveryPersons());
            filteredData = new FilteredList<>(masterData, p -> true);
            deliveryTable.setItems(filteredData);
            updatePendingCount();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to load data: " + e.getMessage());
        }
    }

    private void updatePendingCount() {
        if (pendingCountLabel != null) {
            pendingCountLabel.setText("Pending: " + masterData.size());
        }
    }

    @FXML
    private void handleDelete() {
        DeliveryPerson selected = deliveryTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Delete");
            alert.setHeaderText("Delete Delivery Person");
            alert.setContentText("Are you sure you want to delete " + selected.getName() + "?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                boolean deleted = DeliveryPersonDAO.deleteDeliveryPerson(selected.getId());
                if (deleted) {
                    masterData.remove(selected);
                    updatePendingCount();
                    showAlert("Success", "Delivery person deleted successfully.");
                } else {
                    showAlert("Error", "Failed to delete delivery person.");
                }
            }
        }
    }

    @FXML
    private void handleRefresh() {
        loadDataFromDatabase();
        showAlert("Success", "Data refreshed successfully.");
    }

    @FXML private TableView<AssignedOrder> ordersTable;
    @FXML private TableColumn<AssignedOrder, Integer> colTransactionId;
    @FXML private TableColumn<AssignedOrder, String> colRestaurant;
    @FXML private TableColumn<AssignedOrder, String> colItemName;
    @FXML private TableColumn<AssignedOrder, Integer> colQuantity;
    @FXML private TableColumn<AssignedOrder, String> colAddress;
    @FXML private TableColumn<AssignedOrder, String> colPhone;
    @FXML private TableColumn<AssignedOrder, Double> colDeliveryFee;
    @FXML private TableColumn<AssignedOrder, String> colStatus;

    private ObservableList<AssignedOrder> orderList = FXCollections.observableArrayList();
    private int currentAgentId;
    private String currentAgentName;


    @FXML
    private void confirmSelectedOrders() {
        ObservableList<AssignedOrder> selectedOrders = ordersTable.getSelectionModel().getSelectedItems();

        if (selectedOrders.isEmpty()) {
            showAlert("No Selection", "Please select at least one order to confirm.");
            return;
        }

        int confirmedCount = 0;
        double totalEarnings = 0;

        for (AssignedOrder order : selectedOrders) {
            boolean success = confirmOrderAndAddEarnings(
                    order.getTransactionId(),
                    currentAgentId,
                    order.getDeliveryFee()
            );

            if (success) {
                confirmedCount++;
                totalEarnings += order.getDeliveryFee();
            }
        }

        if (confirmedCount > 0) {
            showAlert("Success",
                    "✅ " + confirmedCount + " orders confirmed!\n" +
                            "💰 Total earnings: " + String.format("%,.0f", totalEarnings) + " Ks"
            );
            loadAssignedOrders();  // Refresh table
        } else {
            showAlert("Failed", "No orders were confirmed. Check console for errors.");
        }
    }

    private void loadAssignedOrders() {
        String sql =
                "SELECT t.id as transaction_id, t.status, uo.itemName, uo.resName, " +
                        "uo.qua, uo.address, uo.phone, uo.deli_fee " +
                        "FROM transactions t " +
                        "JOIN userorder uo ON t.userorder_id = uo.id " +
                        "WHERE t.agent_id = ? AND t.status = 'Assigned' " +
                        "ORDER BY t.id DESC";

        orderList.clear();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentAgentId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                AssignedOrder order = new AssignedOrder();
                order.setTransactionId(rs.getInt("transaction_id"));
                order.setRestaurantName(rs.getString("resName"));
                order.setItemName(rs.getString("itemName"));
                order.setQuantity(rs.getInt("qua"));
                order.setAddress(rs.getString("address"));
                order.setPhone(rs.getString("phone"));
                order.setDeliveryFee(rs.getDouble("deli_fee"));
                order.setStatus(rs.getString("status"));
                orderList.add(order);
            }

            ordersTable.setItems(orderList);
            System.out.println("✅ Loaded " + orderList.size() + " assigned orders");

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load orders: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }


    public class AssignedOrder {
        private int transactionId;
        private String restaurantName;
        private String itemName;
        private int quantity;
        private String address;
        private String phone;
        private double deliveryFee;
        private String status;

        // Constructors
        public AssignedOrder() {}

        public AssignedOrder(int transactionId, String restaurantName, String itemName,
                             int quantity, String address, String phone,
                             double deliveryFee, String status) {
            this.transactionId = transactionId;
            this.restaurantName = restaurantName;
            this.itemName = itemName;
            this.quantity = quantity;
            this.address = address;
            this.phone = phone;
            this.deliveryFee = deliveryFee;
            this.status = status;
        }

        // Getters
        public int getTransactionId() { return transactionId; }
        public String getRestaurantName() { return restaurantName; }
        public String getItemName() { return itemName; }
        public int getQuantity() { return quantity; }
        public String getAddress() { return address; }
        public String getPhone() { return phone; }
        public double getDeliveryFee() { return deliveryFee; }
        public String getStatus() { return status; }

        // Setters
        public void setTransactionId(int transactionId) { this.transactionId = transactionId; }
        public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
        public void setItemName(String itemName) { this.itemName = itemName; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public void setAddress(String address) { this.address = address; }
        public void setPhone(String phone) { this.phone = phone; }
        public void setDeliveryFee(double deliveryFee) { this.deliveryFee = deliveryFee; }
        public void setStatus(String status) { this.status = status; }
    }
}