package com.example.fooddeliveryservice;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import java.net.URL;
import java.sql.*;
import java.util.Optional;
import java.util.ResourceBundle;

public class OrderSummaryController implements Initializable {

    @FXML private GridPane ordersGrid;
    @FXML private ScrollPane scrollPane;
    @FXML private Button cancelBtn;
    @FXML private Button confirmBtn;
    @FXML private Label restaurantNameLabel;
    @FXML private Label orderCountLabel;
//    @FXML private Button refreshBtn;

    private ObservableList<OrderSummaryItem> orderItems = FXCollections.observableArrayList();
    private ObservableList<OrderSummaryItem> selectedItems = FXCollections.observableArrayList();
    private Runnable onConfirm;

    private int restaurantId;
    private String restaurantName;
    private double restaurantLat;
    private double restaurantLng;
    private String restaurantPhone;
    private String restaurantAddress;
    private boolean isDataLoaded = false;

    private final String[] cardColors = {
            "linear-gradient(135deg, #667eea 0%, #764ba2 100%)",
            "linear-gradient(135deg, #f093fb 0%, #f5576c 100%)",
            "linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)",
            "linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)",
            "linear-gradient(135deg, #fa709a 0%, #fee140 100%)",
            "linear-gradient(135deg, #30cfd0 0%, #330867 100%)"
    };

    private final String[] foodIcons = {
            "🍕", "🍔", "🍟", "🥗", "🍜", "🍛", "🥘", "🍣", "🥪", "🌮", "🍝", "🥩", "🍗", "🥙", "🌯"
    };

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("🔄 OrderSummaryController initializing...");

        ordersGrid.setHgap(20);
        ordersGrid.setVgap(20);
        ordersGrid.setPadding(new Insets(20));

        ColumnConstraints col1 = new ColumnConstraints();
        col1.setPercentWidth(33.33);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setPercentWidth(33.33);
        ColumnConstraints col3 = new ColumnConstraints();
        col3.setPercentWidth(33.34);
        ordersGrid.getColumnConstraints().addAll(col1, col2, col3);

        orderItems.addListener((javafx.collections.ListChangeListener<OrderSummaryItem>) c -> {
            refreshGrid();
            updateOrderCount();
        });

        ordersGrid.sceneProperty().addListener((observable, oldScene, newScene) -> {
            if (newScene != null && !isDataLoaded) {
                updateWindowTitle();
                loadOrdersForCurrentRestaurant();
                isDataLoaded = true;
            }
        });
    }

    private VBox createOrderCard(OrderSummaryItem item, int index) {
        VBox card = new VBox(0);
        String gradientColor = cardColors[index % cardColors.length];
        String icon = foodIcons[index % foodIcons.length];

        card.setStyle("-fx-background-color: white; " +
                "-fx-background-radius: 20; " +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 15, 0, 0, 5);");
        card.setMaxWidth(Double.MAX_VALUE);

        VBox topSection = new VBox(10);
        topSection.setStyle("-fx-background-color: " + gradientColor + "; " +
                "-fx-background-radius: 20 20 0 0;");
        topSection.setPadding(new Insets(15, 15, 15, 15));

        HBox nameRow = new HBox(12);
        nameRow.setAlignment(Pos.CENTER_LEFT);

        Label iconLabel = new Label(icon);
        iconLabel.setFont(Font.font("System", 32));

        String itemNameText = item.getItemName();
        if (itemNameText == null || itemNameText.isEmpty()) {
            itemNameText = "Unknown Item";
        }

        Label itemName = new Label(itemNameText);
        itemName.setFont(Font.font("System", FontWeight.BOLD, 16));
        itemName.setStyle("-fx-text-fill: #2C3E50; -fx-background-color: rgba(255,255,255,0.85); " +
                "-fx-background-radius: 20; -fx-padding: 5 12;");
        itemName.setWrapText(true);
        itemName.setMaxWidth(200);

        nameRow.getChildren().addAll(iconLabel, itemName);

        HBox statusRow = new HBox();
        statusRow.setAlignment(Pos.CENTER_RIGHT);

        Label statusBadge = new Label();
        if ("COD".equals(item.getPaymentMethod())) {
            statusBadge.setText("✅ Not Paid");
            statusBadge.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; " +
                    "-fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 20;");
        } else {
            statusBadge.setText("⏳ Paid");
            statusBadge.setStyle("-fx-background-color: #f39c12; -fx-text-fill: white; " +
                    "-fx-font-size: 11; -fx-font-weight: bold; -fx-padding: 4 12; -fx-background-radius: 20;");
        }
        statusRow.getChildren().add(statusBadge);

        HBox topHeader = new HBox(10);
        topHeader.getChildren().addAll(nameRow, statusRow);
        HBox.setHgrow(nameRow, Priority.ALWAYS);
        topSection.getChildren().addAll(topHeader);

        VBox content = new VBox(12);
        content.setPadding(new Insets(15));

        // Date Row
        HBox dateBox = new HBox(8);
        dateBox.setAlignment(Pos.CENTER_LEFT);
        dateBox.setStyle("-fx-background-color: #F0F3F8; -fx-background-radius: 10; -fx-padding: 8 12;");

        Label calendarIcon = new Label("📅");
        calendarIcon.setStyle("-fx-font-size: 14;");
        Label dateValue = new Label(item.getOrderDate());
        dateValue.setStyle("-fx-text-fill: #2C3E50; -fx-font-size: 12; -fx-font-weight: bold;");

        dateBox.getChildren().addAll(calendarIcon, dateValue);
        content.getChildren().add(dateBox);

        // Payment Method / Reference No Row
        HBox refBox = new HBox(8);
        refBox.setAlignment(Pos.CENTER_LEFT);
        refBox.setPadding(new Insets(8, 12, 8, 12));

        if ("COD".equals(item.getPaymentMethod())) {
            refBox.setStyle("-fx-background-color: #fff3e0; -fx-background-radius: 10;");
            Label icons = new Label("💵");
            Label label = new Label("Payment:");
            label.setStyle("-fx-text-fill: #7F8C8D; -fx-font-size: 11; -fx-font-weight: bold;");
            Label value = new Label("Cash on Delivery");
            value.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 11; -fx-font-weight: bold;");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            refBox.getChildren().addAll(icons, label, spacer, value);
            content.getChildren().add(refBox);
        } else if (item.getPaymentReferenceNo() != null && !item.getPaymentReferenceNo().isEmpty()) {
            refBox.setStyle("-fx-background-color: #e8f8f5; -fx-background-radius: 10;");
            Label icons = new Label("📌");
            Label label = new Label("Ref No:");
            label.setStyle("-fx-text-fill: #7F8C8D; -fx-font-size: 11; -fx-font-weight: bold;");
            Label value = new Label(item.getPaymentReferenceNo());
            value.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 11; -fx-font-weight: bold;");
            Region spacer = new Region();
            HBox.setHgrow(spacer, Priority.ALWAYS);
            refBox.getChildren().addAll(icons, label, spacer, value);
            content.getChildren().add(refBox);
        }

        // Quantity Row
        HBox qtyBox = new HBox(10);
        qtyBox.setAlignment(Pos.CENTER_LEFT);
        qtyBox.setStyle("-fx-background-color: #F8F9FA; -fx-background-radius: 12; -fx-padding: 8 12;");

        Label qtyIcon = new Label("🔢");
        qtyIcon.setStyle("-fx-font-size: 16;");
        Label qtyLabel = new Label("Quantity");
        qtyLabel.setStyle("-fx-text-fill: #7F8C8D; -fx-font-size: 12; -fx-font-weight: bold;");
        Label qtyValue = new Label("x " + item.getQuantity());
        qtyValue.setFont(Font.font("System", FontWeight.BOLD, 18));
        qtyValue.setStyle("-fx-text-fill: #FF6B6B;");
        Region spacer1 = new Region();
        HBox.setHgrow(spacer1, Priority.ALWAYS);
        qtyBox.getChildren().addAll(qtyIcon, qtyLabel, spacer1, qtyValue);

        // Total Price Row
        HBox priceBox = new HBox(10);
        priceBox.setAlignment(Pos.CENTER_LEFT);
        priceBox.setStyle("-fx-background-color: #F8F9FA; -fx-background-radius: 12; -fx-padding: 8 12;");

        Label priceIcon = new Label("💰");
        priceIcon.setStyle("-fx-font-size: 16;");
        Label priceLabel = new Label("Total");
        priceLabel.setStyle("-fx-text-fill: #7F8C8D; -fx-font-size: 12; -fx-font-weight: bold;");
        Label priceValue = new Label(String.format("%,.0f MMK", item.getSubtotal()));
        priceValue.setFont(Font.font("System", FontWeight.BOLD, 16));
        priceValue.setStyle("-fx-text-fill: #27AE60;");
        Region spacer2 = new Region();
        HBox.setHgrow(spacer2, Priority.ALWAYS);
        priceBox.getChildren().addAll(priceIcon, priceLabel, spacer2, priceValue);

        // Address Row
        HBox addressBox = new HBox(8);
        addressBox.setAlignment(Pos.CENTER_LEFT);
        Label addressIcon = new Label("📍");
        addressIcon.setStyle("-fx-font-size: 12;");
        String addressText = item.getAddress() != null ? item.getAddress() : "No address";
        Label addressValue = new Label(addressText);
        addressValue.setStyle("-fx-text-fill: #5D6D7E; -fx-font-size: 11;");
        addressValue.setWrapText(true);
        addressBox.getChildren().addAll(addressIcon, addressValue);

        // Phone Row
        HBox phoneBox = new HBox(8);
        phoneBox.setAlignment(Pos.CENTER_LEFT);
        Label phoneIcon = new Label("📞");
        phoneIcon.setStyle("-fx-font-size: 12;");
        String phoneText = item.getPhone() != null ? item.getPhone() : "No phone";
        Label phoneValue = new Label(phoneText);
        phoneValue.setStyle("-fx-text-fill: #3498DB; -fx-font-size: 11;");
        phoneBox.getChildren().addAll(phoneIcon, phoneValue);

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #ECF0F1;");

        HBox actionBox = new HBox(12);
        actionBox.setAlignment(Pos.CENTER);
        actionBox.setPadding(new Insets(5, 0, 0, 0));

        // ✅ Only show buttons if not paid
        if (!"paid".equals(item.getPaymentStatus())) {
            CheckBox selectCheck = new CheckBox();
            selectCheck.setStyle("-fx-font-size: 12;");
            Label selectText = new Label("Select");
            selectText.setStyle("-fx-text-fill: #7F8C8D; -fx-font-size: 12;");
            HBox selectBox = new HBox(5, selectCheck, selectText);

            Button confirmButton = new Button("✓ Confirm");
            confirmButton.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-size: 12; -fx-font-weight: bold; -fx-padding: 6 16; -fx-background-radius: 25; -fx-cursor: hand;");
            confirmButton.setOnAction(e -> confirmSingleOrder(item));

            // 🆕 REJECT BUTTON
            Button rejectButton = new Button("✗ Reject");
            rejectButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-font-size: 12; -fx-font-weight: bold; -fx-padding: 6 16; -fx-background-radius: 25; -fx-cursor: hand;");
            rejectButton.setOnAction(e -> rejectSingleOrder(item));

            actionBox.getChildren().addAll(selectBox, confirmButton, rejectButton);

            selectCheck.selectedProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal) {
                    if (!selectedItems.contains(item)) selectedItems.add(item);
                    card.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(gaussian, rgba(255,107,107,0.4), 20, 0, 0, 8); -fx-border-color: #FF6B6B; -fx-border-width: 2; -fx-border-radius: 20;");
                } else {
                    selectedItems.remove(item);
                    card.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 15, 0, 0, 5); -fx-border-color: transparent;");
                }
            });
            selectCheck.setSelected(selectedItems.contains(item));
        } else {
            HBox paidBox = new HBox(8);
            paidBox.setAlignment(Pos.CENTER);
            Label paidIcon = new Label("✅");
            Label paidLabel = new Label("Payment: " + (item.getPaymentMethod() != null ? item.getPaymentMethod() : "Online Payment"));
            paidLabel.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 12; -fx-font-weight: bold;");
            paidBox.getChildren().addAll(paidIcon, paidLabel);
            actionBox.getChildren().add(paidBox);
        }

        content.getChildren().addAll(qtyBox, priceBox, addressBox, phoneBox, separator, actionBox);
        card.getChildren().addAll(topSection, content);
        return card;
    }

    private void refreshGrid() {
        ordersGrid.getChildren().clear();
        int row = 0;
        int col = 0;
        int index = 0;
        for (OrderSummaryItem item : orderItems) {
            VBox card = createOrderCard(item, index);
            ordersGrid.add(card, col, row);
            col++;
            if (col >= 3) {
                col = 0;
                row++;
            }
            index++;
        }
    }

    // ✅ CONFIRM SINGLE ORDER
    private void confirmSingleOrder(OrderSummaryItem item) {
        ObservableList<OrderSummaryItem> singleList = FXCollections.observableArrayList(item);
        if (confirmOrders(singleList)) {
            orderItems.remove(item);
            selectedItems.remove(item);
            showAlert(Alert.AlertType.INFORMATION, "Success", "Order confirmed successfully!");
            if (onConfirm != null) onConfirm.run();
        }
    }


    private void rejectSingleOrder(OrderSummaryItem item) {
        // Create custom dialog for reject reason
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Reject Order");
        dialog.setHeaderText("Reject Order: " + item.getItemName());

        // Set the button types
        ButtonType rejectButtonType = new ButtonType("Reject", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(rejectButtonType, ButtonType.CANCEL);

        // Create content
        VBox content = new VBox(10);
        content.setPadding(new Insets(20));
        content.setSpacing(15);

        Label instructionLabel = new Label("Please provide a reason for rejecting this order:");
        instructionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        TextArea reasonTextArea = new TextArea();
        reasonTextArea.setPromptText("e.g., Item out of stock, Delivery unavailable, Customer requested, etc.");
        reasonTextArea.setPrefRowCount(4);
        reasonTextArea.setWrapText(true);
        reasonTextArea.setStyle("-fx-font-size: 12px;");

        Label exampleLabel = new Label("💡 Example: The restaurant is currently out of stock for this item.");
        exampleLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

        content.getChildren().addAll(instructionLabel, reasonTextArea, exampleLabel);
        dialog.getDialogPane().setContent(content);

        // Convert the result to the reason string
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == rejectButtonType) {
                String reason = reasonTextArea.getText();
                return (reason != null && !reason.trim().isEmpty()) ? reason.trim() : "No reason provided";
            }
            return null;
        });

        // Show dialog and process result
        Optional<String> result = dialog.showAndWait();

        if (result.isPresent()) {
            String rejectReason = result.get();
            boolean success = rejectOrder(item, rejectReason);
            if (success) {
                orderItems.remove(item);
                selectedItems.remove(item);
                refreshGrid();
                updateOrderCount();
                showAlert(Alert.AlertType.INFORMATION, "Success", "Order rejected successfully!");
                if (onConfirm != null) onConfirm.run();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to reject order.");
            }
        }
    }

    // 🆕 REJECT SELECTED ORDERS - Batch reject with reason
    private void rejectSelectedOrders() {
        if (selectedItems.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select at least one order to reject");
            return;
        }

        // Create dialog for reject reason
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Reject Orders");
        dialog.setHeaderText("Reject " + selectedItems.size() + " order(s)?");

        ButtonType rejectButtonType = new ButtonType("Reject All", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(rejectButtonType, ButtonType.CANCEL);

        VBox content = new VBox(10);
        content.setPadding(new Insets(20));
        content.setSpacing(15);

        Label instructionLabel = new Label("Please provide a reason for rejecting these orders:");
        instructionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 13px;");

        TextArea reasonTextArea = new TextArea();
        reasonTextArea.setPromptText("e.g., Restaurant closed, Delivery issues, etc.");
        reasonTextArea.setPrefRowCount(4);
        reasonTextArea.setWrapText(true);

        Label warningLabel = new Label("⚠️ This reason will be applied to all selected orders.");
        warningLabel.setStyle("-fx-text-fill: #e74c3c; -fx-font-size: 11px;");

        content.getChildren().addAll(instructionLabel, reasonTextArea, warningLabel);
        dialog.getDialogPane().setContent(content);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == rejectButtonType) {
                String reason = reasonTextArea.getText();
                return (reason != null && !reason.trim().isEmpty()) ? reason.trim() : "No reason provided";
            }
            return null;
        });

        Optional<String> result = dialog.showAndWait();

        if (result.isPresent()) {
            String rejectReason = result.get();
            int rejectedCount = 0;
            for (OrderSummaryItem item : FXCollections.observableArrayList(selectedItems)) {
                if (rejectOrder(item, rejectReason)) {
                    orderItems.remove(item);
                    rejectedCount++;
                }
            }
            selectedItems.clear();
            refreshGrid();
            updateOrderCount();
            showAlert(Alert.AlertType.INFORMATION, "Success", rejectedCount + " order(s) rejected!");
            if (onConfirm != null) onConfirm.run();
        }
    }

    private boolean rejectOrder(OrderSummaryItem item, String rejectReason) {
        String updateSql = "UPDATE userorder SET payment_status = 'rejected', status = 'rejected', reject_reason = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(updateSql)) {

            pstmt.setString(1, rejectReason);
            pstmt.setInt(2, item.getOrderId());
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✅ Order " + item.getOrderId() + " rejected successfully. Reason: " + rejectReason);
                return true;
            } else {
                System.out.println("❌ Failed to reject order " + item.getOrderId());
                return false;
            }

        } catch (SQLException e) {
            System.err.println("❌ SQL Error rejecting order: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public void setRestaurantInfo(int id, String name, double lat, double lng, String phone, String address) {
        this.restaurantId = id;
        this.restaurantName = name;
        this.restaurantLat = lat;
        this.restaurantLng = lng;
        this.restaurantPhone = phone;
        this.restaurantAddress = address;

        System.out.println("✅ setRestaurantInfo called - ID: " + id + ", Name: " + name);

        if (restaurantNameLabel != null) {
            restaurantNameLabel.setText(restaurantName);
        }

        if (ordersGrid.getScene() != null && !isDataLoaded) {
            loadOrdersForCurrentRestaurant();
            isDataLoaded = true;
        }
    }


    private void loadOrdersForCurrentRestaurant() {
        if (restaurantName == null || restaurantName.isEmpty()) {
            return;
        }

        System.out.println("========== LOADING ORDERS ==========");
        System.out.println("Restaurant: '" + restaurantName + "'");


        String query = "SELECT id, itemName, resName, qua, address, phone, " +
                "total, deli_fee, status, payment_status, payment_method, payment_reference_no, " +
                "order_date " +
                "FROM userorder " +
                "WHERE resName = ? AND (payment_status = 'pending' OR payment_status = 'verified' OR payment_status = 'not paid') " +
                "ORDER BY id DESC";


        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, restaurantName);
            ResultSet rs = pstmt.executeQuery();

            orderItems.clear();
            selectedItems.clear();

            while (rs.next()) {
                int orderId = rs.getInt("id");
                String itemName = rs.getString("itemName");
                int quantity = rs.getInt("qua");
                double total = rs.getDouble("total");
                String address = rs.getString("address");
                String phone = rs.getString("phone");

                String resName = rs.getString("resName");

                double deliFee = rs.getDouble("deli_fee");
                String paymentStatus = rs.getString("payment_status");
                String paymentMethod = rs.getString("payment_method");
                String paymentReferenceNo = rs.getString("payment_reference_no");

                String orderDate = "Unknown date";
                try {
                    Timestamp ts = rs.getTimestamp("order_date");
                    if (ts != null) {
                        String full = ts.toString();
                        if (full.contains(".")) {
                            orderDate = full.substring(0, full.indexOf("."));
                        } else {
                            orderDate = full;
                        }
                    }
                } catch (SQLException e) {
                    orderDate = "Unknown date";
                }

                System.out.println("Found order - ID: " + orderId +
                        ", Item: '" + itemName +
                        "', Status: " + paymentStatus +
                        ", Payment: " + paymentMethod +
                        ", Ref No: " + (paymentReferenceNo != null ? paymentReferenceNo : "null"));

                OrderSummaryItem item = new OrderSummaryItem(
                        itemName != null ? itemName : "Unknown Item",
                        resName,
                        quantity,
                        total,
                        address,
                        phone,
                        paymentReferenceNo,
                        paymentMethod,
                        restaurantLat,
                        restaurantLng,
                        deliFee
                );
                item.setOrderId(orderId);
                item.setPaymentStatus(paymentStatus != null ? paymentStatus : "pending");
                item.setPaymentMethod(paymentMethod);
                item.setOrderDate(orderDate);

                orderItems.add(item);
            }

            System.out.println("Total pending/verified orders loaded: " + orderItems.size());


        } catch (SQLException e) {
            e.printStackTrace();
            System.err.println("Error loading orders: " + e.getMessage());
        }
    }


        private boolean confirmOrders(ObservableList<OrderSummaryItem> ordersToConfirm) {

        if (restaurantId == 0) {
            System.err.println("❌ ERROR: restaurantId is 0! Cannot confirm orders.");
            showAlert(Alert.AlertType.ERROR, "Error", "Restaurant ID not set. Please refresh and try again.");
            return false;
        }

        System.out.println("✅ Confirming orders for restaurant ID: " + restaurantId);


        String insertSql = "INSERT INTO transactions (userorder_id, restaurant_id, payment_method, payment_reference_no, status) " +
                "VALUES (?, ?, ?, ?, 'Confirmed')";

        String updateSql = "UPDATE userorder SET payment_status = 'paid', status = 'confirmed' WHERE id = ?";

        Connection conn = null;
        PreparedStatement insertStmt = null;
        PreparedStatement updateStmt = null;

        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            insertStmt = conn.prepareStatement(insertSql);
            updateStmt = conn.prepareStatement(updateSql);

            for (OrderSummaryItem item : ordersToConfirm) {
                System.out.println("   - Order ID: " + item.getOrderId() +
                        ", Payment Method: " + item.getPaymentMethod() +
                        ", Ref No: " + item.getPaymentReferenceNo());

                insertStmt.setInt(1, item.getOrderId());
                insertStmt.setInt(2, restaurantId);
                insertStmt.setString(3, item.getPaymentMethod());
                insertStmt.setString(4, item.getPaymentReferenceNo());
                insertStmt.addBatch();

                updateStmt.setInt(1, item.getOrderId());
                updateStmt.addBatch();
            }

            int[] insertResults = insertStmt.executeBatch();
            int[] updateResults = updateStmt.executeBatch();
            conn.commit();

            System.out.println("✅ Inserted " + insertResults.length + " transactions");
            System.out.println("✅ Updated " + updateResults.length + " userorders");


            Platform.runLater(() -> {
                orderItems.removeAll(ordersToConfirm);
                refreshGrid();
                updateOrderCount();
            });

            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            System.err.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
            return false;

        } finally {
            try {
                if (insertStmt != null) insertStmt.close();
                if (updateStmt != null) updateStmt.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
    @FXML
    private void handleConfirm() {
        if (selectedItems.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select at least one order");
            return;
        }

        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirm Orders");
        confirmDialog.setHeaderText("Confirm " + selectedItems.size() + " order(s)?");
        confirmDialog.setContentText("This will mark orders as confirmed and move them to transaction history.");

        Optional<ButtonType> result = confirmDialog.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            if (confirmOrders(selectedItems)) {
                int confirmedCount = selectedItems.size();
                orderItems.removeAll(selectedItems);
                selectedItems.clear();
                showAlert(Alert.AlertType.INFORMATION, "Success", confirmedCount + " order(s) confirmed!");
                if (onConfirm != null) onConfirm.run();
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to confirm orders.");
            }
        }
    }

    @FXML
    private void handleReject() {
        rejectSelectedOrders();
    }


    private void updateOrderCount() {
        if (orderCountLabel != null) {
            orderCountLabel.setText(orderItems.size() + " orders");
        }
    }

    private void updateWindowTitle() {
        if (restaurantName != null && ordersGrid.getScene() != null) {
            Stage stage = (Stage) ordersGrid.getScene().getWindow();
            if (stage != null) {
                stage.setTitle("Orders - " + restaurantName);
            }
        }
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public void setOnConfirm(Runnable callback) {
        this.onConfirm = callback;
    }
}