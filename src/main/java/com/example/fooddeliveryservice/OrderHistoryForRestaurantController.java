//
//package com.example.fooddeliveryservice;
//
//import javafx.collections.FXCollections;
//import javafx.collections.ObservableList;
//import javafx.fxml.FXML;
//import javafx.fxml.Initializable;
//import javafx.scene.control.*;
//import javafx.scene.control.cell.PropertyValueFactory;
//import javafx.scene.paint.Color;
//import javafx.stage.Stage;
//import javafx.geometry.Pos;
//
//import java.net.URL;
//import java.sql.*;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.Optional;
//import java.util.ResourceBundle;
//
//public class OrderHistoryForRestaurantController implements Initializable {
//
//    @FXML private TableView<Order> ordersTable;
//    @FXML private TableColumn<Order, Integer> idColumn;
//    @FXML private TableColumn<Order, String> itemNameColumn;
//    @FXML private TableColumn<Order, Integer> quantityColumn;
//    @FXML private TableColumn<Order, String> addressColumn;
//    @FXML private TableColumn<Order, String> phoneColumn;
//    @FXML private TableColumn<Order, Double> totalColumn;
//    @FXML private TableColumn<Order, String> statusColumn;
//    @FXML private TableColumn<Order, Timestamp> orderDateColumn;
//
//    @FXML private ComboBox<String> statusFilterCombo;
//    @FXML private Label totalOrdersLabel;
//    @FXML private Label restaurantNameLabel;
//    @FXML private Button deleteOldOrdersButton;
//
//    private ObservableList<Order> orderList = FXCollections.observableArrayList();
//    private String restaurantName;
//
//    @Override
//    public void initialize(URL url, ResourceBundle resourceBundle) {
//        setupTableColumns();
//        setupStatusFilter();
//        setupDeleteButton();
//
//        ordersTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
//    }
//
//    public void setRestaurantName(String name) {
//        this.restaurantName = name;
//        if (restaurantNameLabel != null) {
//            restaurantNameLabel.setText("🏪 " + name);
//        }
//    }
//
//    private void setupTableColumns() {
//        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
//        idColumn.setStyle("-fx-alignment: CENTER;");
//
//        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));
//
//        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
//        quantityColumn.setStyle("-fx-alignment: CENTER;");
//
//        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
//
//        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
//        phoneColumn.setStyle("-fx-alignment: CENTER;");
//
//        totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
//        totalColumn.setStyle("-fx-alignment: CENTER-RIGHT;");
//        totalColumn.setCellFactory(col -> new TableCell<Order, Double>() {
//            @Override
//            protected void updateItem(Double total, boolean empty) {
//                super.updateItem(total, empty);
//                if (empty || total == null) {
//                    setText(null);
//                } else {
//                    setText(String.format("%,.0f Ks", total));
//                }
//            }
//        });
//
//        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
//        statusColumn.setStyle("-fx-alignment: CENTER;");
//        statusColumn.setCellFactory(col -> new TableCell<Order, String>() {
//            @Override
//            protected void updateItem(String status, boolean empty) {
//                super.updateItem(status, empty);
//                if (empty || status == null) {
//                    setText(null);
//                    setStyle("");
//                } else {
//                    String displayStatus = status.toUpperCase();
//                    setText(displayStatus);
//                    setStyle("-fx-font-weight: bold; -fx-alignment: CENTER;");
//
//                    if ("WAITING".equals(displayStatus)) {
//                        setTextFill(Color.web("#f39c12"));
//                    } else if ("CONFIRMED".equals(displayStatus)) {
//                        setTextFill(Color.web("#27ae60"));
//                    } else if ("REJECTED".equals(displayStatus)) {
//                        setTextFill(Color.web("#e74c3c"));
//                    }
//                }
//            }
//        });
//
//        orderDateColumn.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
//        orderDateColumn.setStyle("-fx-alignment: CENTER;");
//        orderDateColumn.setCellFactory(col -> new TableCell<Order, Timestamp>() {
//            @Override
//            protected void updateItem(Timestamp date, boolean empty) {
//                super.updateItem(date, empty);
//                if (empty || date == null) {
//                    setText(null);
//                } else {
//                    LocalDateTime localDate = date.toLocalDateTime();
//                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");
//                    setText(localDate.format(formatter));
//                }
//            }
//        });
//    }
//
//    private void setupStatusFilter() {
//        statusFilterCombo.setItems(FXCollections.observableArrayList("All", "WAITING", "CONFIRMED", "REJECTED"));
//        statusFilterCombo.setValue("All");
//        statusFilterCombo.setOnAction(e -> filterOrders());
//    }
//
//    private void setupDeleteButton() {
//        if (deleteOldOrdersButton != null) {
//            deleteOldOrdersButton.setOnAction(e -> deleteOrdersOlderThan7Days());
//            deleteOldOrdersButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5; -fx-padding: 8 15;");
//        }
//    }
//
//    private void deleteOrdersOlderThan7Days() {
//
//        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
//        Timestamp cutoffDate = Timestamp.valueOf(sevenDaysAgo);
//
//
//
//        String selectQuery = "SELECT id, itemName, phone, order_date FROM userorder " +
//                "WHERE resName = ? AND order_date < ?";
//
//        ObservableList<Order> ordersToDelete = FXCollections.observableArrayList();
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(selectQuery)) {
//
//            pstmt.setString(1, restaurantName);
//            pstmt.setTimestamp(2, cutoffDate);
//            ResultSet rs = pstmt.executeQuery();
//
//            while (rs.next()) {
//                Order order = new Order();
//                order.setId(rs.getInt("id"));
//                order.setItemName(rs.getString("itemName"));
//                order.setPhone(rs.getString("phone"));
//                order.setOrderDate(rs.getTimestamp("order_date"));
//                ordersToDelete.add(order);
//            }
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//            showAlert("Error", "Failed to find old orders: " + e.getMessage());
//            return;
//        }
//
//
//        if (ordersToDelete.isEmpty()) {
//            showAlert("Information", "No orders older than 7 days found.");
//            return;
//        }
//
//
//        StringBuilder message = new StringBuilder();
//        message.append("The following orders are older than 7 days:\n\n");
//
//        for (Order order : ordersToDelete) {
//            LocalDateTime date = order.getOrderDate().toLocalDateTime();
//            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
//            message.append("• Order #").append(order.getId())
//                    .append(" - ").append(order.getItemName())
//                    .append(" - ").append(date.format(formatter))
//                    .append("\n");
//        }
//
//        message.append("\n⚠️ Total: ").append(ordersToDelete.size()).append(" orders will be deleted.");
//        message.append("\n⚠️ This action cannot be undone!");
//
//        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
//        confirmAlert.setTitle("Delete Old Orders");
//        confirmAlert.setHeaderText("Delete orders older than 7 days?");
//        confirmAlert.setContentText(message.toString());
//        confirmAlert.getDialogPane().setMinWidth(500);
//
//        Optional<ButtonType> result = confirmAlert.showAndWait();
//
//        if (result.isPresent() && result.get() == ButtonType.OK) {
//            deleteOldOrdersFromDatabase(ordersToDelete);
//        }
//    }
//
//
//    private void deleteOldOrdersFromDatabase(ObservableList<Order> ordersToDelete) {
//        String deleteQuery = "DELETE FROM userorder WHERE id = ?";
//        int deletedCount = 0;
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(deleteQuery)) {
//
//            conn.setAutoCommit(false);  // Transaction စတယ်
//
//            for (Order order : ordersToDelete) {
//                pstmt.setInt(1, order.getId());
//                pstmt.addBatch();
//            }
//
//            int[] results = pstmt.executeBatch();
//            conn.commit();
//
//            for (int result : results) {
//                if (result > 0) deletedCount++;
//            }
//
//            showAlert("Success", deletedCount + " orders (older than 7 days) have been deleted.");
//            loadOrderHistory();  // Refresh table
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//            showAlert("Error", "Failed to delete orders: " + e.getMessage());
//        }
//    }
//
//    public void loadOrderHistory() {
//        orderList.clear();
//
//        String query = "SELECT id, itemName, resName, qua, address, phone, total, deli_fee, status, order_date " +
//                "FROM userorder WHERE resName = ? ORDER BY order_date DESC";
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//
//            pstmt.setString(1, restaurantName);
//            ResultSet rs = pstmt.executeQuery();
//
//            while (rs.next()) {
//                Order order = new Order();
//                order.setId(rs.getInt("id"));
//                order.setItemName(rs.getString("itemName"));
//                order.setRestaurantName(rs.getString("resName"));
//                order.setQuantity(rs.getInt("qua"));
//                order.setAddress(rs.getString("address"));
//                order.setPhone(rs.getString("phone"));
//                order.setTotalAmount(rs.getDouble("total"));
//                order.setDeliveryFee(rs.getDouble("deli_fee"));
//                order.setStatus(rs.getString("status"));
//                order.setOrderDate(rs.getTimestamp("order_date"));
//
//                orderList.add(order);
//            }
//
//            ordersTable.setItems(orderList);
//
//            // ဟောင်းနေတဲ့ Order အရေအတွက်ကိုပြမယ်
//            int oldOrdersCount = countOldOrders();
//            if (oldOrdersCount > 0) {
//                totalOrdersLabel.setText("Total: " + orderList.size() + " orders (" + oldOrdersCount + " orders older than 7 days)");
//                deleteOldOrdersButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5; -fx-padding: 8 15; -fx-effect: dropshadow(gaussian, rgba(231,76,60,0.4), 5, 0, 0, 2);");
//            } else {
//                totalOrdersLabel.setText("Total: " + orderList.size() + " orders");
//                deleteOldOrdersButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-background-radius: 5; -fx-padding: 8 15;");
//            }
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//            showAlert("Error", "Failed to load orders: " + e.getMessage());
//        }
//    }
//
//    /**
//     * ၇ ရက်ကျော်တဲ့ Order အရေအတွက်ကိုရှာမယ်
//     */
//    private int countOldOrders() {
//        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
//        Timestamp cutoffDate = Timestamp.valueOf(sevenDaysAgo);
//
//        String query = "SELECT COUNT(*) FROM userorder WHERE resName = ? AND order_date < ?";
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//
//            pstmt.setString(1, restaurantName);
//            pstmt.setTimestamp(2, cutoffDate);
//            ResultSet rs = pstmt.executeQuery();
//
//            if (rs.next()) {
//                return rs.getInt(1);
//            }
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return 0;
//    }
//
//    private void filterOrders() {
//        String selected = statusFilterCombo.getValue();
//        if ("All".equals(selected)) {
//            ordersTable.setItems(orderList);
//            return;
//        }
//
//        ObservableList<Order> filtered = FXCollections.observableArrayList();
//        for (Order order : orderList) {
//            if (selected.equalsIgnoreCase(order.getStatus())) {
//                filtered.add(order);
//            }
//        }
//        ordersTable.setItems(filtered);
//    }
//
//    @FXML
//    private void refreshOrders() {
//        loadOrderHistory();
//    }
//
//    @FXML
//    private void closeWindow() {
//        Stage stage = (Stage) ordersTable.getScene().getWindow();
//        stage.close();
//    }
//
//    private void showAlert(String title, String message) {
//        Alert alert = new Alert(Alert.AlertType.INFORMATION);
//        alert.setTitle(title);
//        alert.setHeaderText(null);
//        alert.setContentText(message);
//        alert.showAndWait();
//    }
//}

package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.geometry.Pos;

import java.net.URL;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.ResourceBundle;

public class OrderHistoryForRestaurantController implements Initializable {

    @FXML private TableView<Order> ordersTable;
    @FXML private TableColumn<Order, Integer> idColumn;
    @FXML private TableColumn<Order, String> itemNameColumn;
    @FXML private TableColumn<Order, Integer> quantityColumn;
    @FXML private TableColumn<Order, String> addressColumn;
    @FXML private TableColumn<Order, String> phoneColumn;
    @FXML private TableColumn<Order, Double> totalColumn;
    @FXML private TableColumn<Order, String> statusColumn;
    @FXML private TableColumn<Order, String> rejectReasonColumn;
    @FXML private TableColumn<Order, Timestamp> orderDateColumn;

    @FXML private ComboBox<String> statusFilterCombo;
    @FXML private Label totalOrdersLabel;
    @FXML private Label restaurantNameLabel;
    @FXML private Button deleteOldOrdersButton;

    private ObservableList<Order> orderList = FXCollections.observableArrayList();
    private String restaurantName;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTableColumns();
        setupStatusFilter();
        setupDeleteButton();

        ordersTable.getSelectionModel().setSelectionMode(SelectionMode.MULTIPLE);
    }

    public void setRestaurantName(String name) {
        this.restaurantName = name;
        if (restaurantNameLabel != null) {
            restaurantNameLabel.setText("🏪 " + name);
        }
    }

    private void setupTableColumns() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setStyle("-fx-alignment: CENTER;");

        itemNameColumn.setCellValueFactory(new PropertyValueFactory<>("itemName"));

        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityColumn.setStyle("-fx-alignment: CENTER;");

        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));

        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        phoneColumn.setStyle("-fx-alignment: CENTER;");

        totalColumn.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        totalColumn.setStyle("-fx-alignment: CENTER-RIGHT;");
        totalColumn.setCellFactory(col -> new TableCell<Order, Double>() {
            @Override
            protected void updateItem(Double total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) {
                    setText(null);
                } else {
                    setText(String.format("%,.0f Ks", total));
                }
            }
        });

        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setStyle("-fx-alignment: CENTER;");
        statusColumn.setCellFactory(col -> new TableCell<Order, String>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setText(null);
                    setStyle("");
                } else {
                    String displayStatus = status.toUpperCase();
                    setText(displayStatus);
                    setStyle("-fx-font-weight: bold; -fx-alignment: CENTER;");

                    if ("WAITING".equals(displayStatus)) {
                        setTextFill(Color.web("#f39c12"));
                    } else if ("CONFIRMED".equals(displayStatus)) {
                        setTextFill(Color.web("#27ae60"));
                    } else if ("REJECTED".equals(displayStatus)) {
                        setTextFill(Color.web("#e74c3c"));
                    }
                }
            }
        });

        // ✅ NEW: Reject Reason Column Setup
        rejectReasonColumn.setCellValueFactory(new PropertyValueFactory<>("rejectReason"));
        rejectReasonColumn.setStyle("-fx-alignment: CENTER-LEFT;");
        rejectReasonColumn.setCellFactory(col -> new TableCell<Order, String>() {
            @Override
            protected void updateItem(String reason, boolean empty) {
                super.updateItem(reason, empty);
                if (empty || reason == null || reason.isEmpty()) {
                    setText("");
                    setStyle("");
                } else {
                    setText(reason);
                    setStyle("-fx-text-fill: #e74c3c; -fx-font-style: italic; -fx-font-size: 11px;");

                    Tooltip tooltip = new Tooltip(reason);
                    tooltip.setWrapText(true);
                    tooltip.setMaxWidth(300);
                    setTooltip(tooltip);
                }
            }
        });

        orderDateColumn.setCellValueFactory(new PropertyValueFactory<>("orderDate"));
        orderDateColumn.setStyle("-fx-alignment: CENTER;");
        orderDateColumn.setCellFactory(col -> new TableCell<Order, Timestamp>() {
            @Override
            protected void updateItem(Timestamp date, boolean empty) {
                super.updateItem(date, empty);
                if (empty || date == null) {
                    setText(null);
                } else {
                    LocalDateTime localDate = date.toLocalDateTime();
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy hh:mm a");
                    setText(localDate.format(formatter));
                }
            }
        });
    }

    private void setupStatusFilter() {
        statusFilterCombo.setItems(FXCollections.observableArrayList("All", "WAITING", "CONFIRMED", "REJECTED"));
        statusFilterCombo.setValue("All");
        statusFilterCombo.setOnAction(e -> filterOrders());
    }

    private void setupDeleteButton() {
        if (deleteOldOrdersButton != null) {
            deleteOldOrdersButton.setOnAction(e -> deleteOrdersOlderThan7Days());
            deleteOldOrdersButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5; -fx-padding: 8 15;");
        }
    }

    private void deleteOrdersOlderThan7Days() {

        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(1);
        Timestamp cutoffDate = Timestamp.valueOf(sevenDaysAgo);

        String selectQuery = "SELECT id, itemName, phone, order_date FROM userorder " +
                "WHERE resName = ? AND order_date < ?";

        ObservableList<Order> ordersToDelete = FXCollections.observableArrayList();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(selectQuery)) {

            pstmt.setString(1, restaurantName);
            pstmt.setTimestamp(2, cutoffDate);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setItemName(rs.getString("itemName"));
                order.setPhone(rs.getString("phone"));
                order.setOrderDate(rs.getTimestamp("order_date"));
                ordersToDelete.add(order);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to find old orders: " + e.getMessage());
            return;
        }

        if (ordersToDelete.isEmpty()) {
            showAlert("Information", "No orders older than 7 days found.");
            return;
        }

        StringBuilder message = new StringBuilder();
        message.append("The following orders are older than 7 days:\n\n");

        for (Order order : ordersToDelete) {
            LocalDateTime date = order.getOrderDate().toLocalDateTime();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            message.append("• Order #").append(order.getId())
                    .append(" - ").append(order.getItemName())
                    .append(" - ").append(date.format(formatter))
                    .append("\n");
        }

        message.append("\n⚠️ Total: ").append(ordersToDelete.size()).append(" orders will be deleted.");
        message.append("\n⚠️ This action cannot be undone!");

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Delete Old Orders");
        confirmAlert.setHeaderText("Delete orders older than 7 days?");
        confirmAlert.setContentText(message.toString());
        confirmAlert.getDialogPane().setMinWidth(500);

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            deleteOldOrdersFromDatabase(ordersToDelete);
        }
    }

    private void deleteOldOrdersFromDatabase(ObservableList<Order> ordersToDelete) {
        String deleteQuery = "DELETE FROM userorder WHERE id = ?";
        int deletedCount = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(deleteQuery)) {

            conn.setAutoCommit(false);

            for (Order order : ordersToDelete) {
                pstmt.setInt(1, order.getId());
                pstmt.addBatch();
            }

            int[] results = pstmt.executeBatch();
            conn.commit();

            for (int result : results) {
                if (result > 0) deletedCount++;
            }

            showAlert("Success", deletedCount + " orders (older than 7 days) have been deleted.");
            loadOrderHistory();

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to delete orders: " + e.getMessage());
        }
    }

    public void loadOrderHistory() {
        orderList.clear();

        // ✅ မေးမြန်းချက်မှာ reject_reason ကိုထည့်ပါ
        String query = "SELECT id, itemName, resName, qua, address, phone, total, deli_fee, status, order_date, reject_reason " +
                "FROM userorder WHERE resName = ? ORDER BY order_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, restaurantName);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setItemName(rs.getString("itemName"));
                order.setRestaurantName(rs.getString("resName"));
                order.setQuantity(rs.getInt("qua"));
                order.setAddress(rs.getString("address"));
                order.setPhone(rs.getString("phone"));
                order.setTotalAmount(rs.getDouble("total"));
                order.setDeliveryFee(rs.getDouble("deli_fee"));
                order.setStatus(rs.getString("status"));
                order.setOrderDate(rs.getTimestamp("order_date"));
                order.setRejectReason(rs.getString("reject_reason"));

                orderList.add(order);
            }

            ordersTable.setItems(orderList);

            int oldOrdersCount = countOldOrders();
            if (oldOrdersCount > 0) {
                totalOrdersLabel.setText("Total: " + orderList.size() + " orders (" + oldOrdersCount + " orders older than 7 days)");
                deleteOldOrdersButton.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand; -fx-background-radius: 5; -fx-padding: 8 15; -fx-effect: dropshadow(gaussian, rgba(231,76,60,0.4), 5, 0, 0, 2);");
            } else {
                totalOrdersLabel.setText("Total: " + orderList.size() + " orders");
                deleteOldOrdersButton.setStyle("-fx-background-color: #95a5a6; -fx-text-fill: white; -fx-background-radius: 5; -fx-padding: 8 15;");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load orders: " + e.getMessage());
        }
    }

    private int countOldOrders() {
        LocalDateTime sevenDaysAgo = LocalDateTime.now().minusDays(7);
        Timestamp cutoffDate = Timestamp.valueOf(sevenDaysAgo);

        String query = "SELECT COUNT(*) FROM userorder WHERE resName = ? AND order_date < ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, restaurantName);
            pstmt.setTimestamp(2, cutoffDate);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private void filterOrders() {
        String selected = statusFilterCombo.getValue();
        if ("All".equals(selected)) {
            ordersTable.setItems(orderList);
            return;
        }

        ObservableList<Order> filtered = FXCollections.observableArrayList();
        for (Order order : orderList) {
            if (selected.equalsIgnoreCase(order.getStatus())) {
                filtered.add(order);
            }
        }
        ordersTable.setItems(filtered);
    }

    @FXML
    private void refreshOrders() {
        loadOrderHistory();
    }

    @FXML
    private void closeWindow() {
        Stage stage = (Stage) ordersTable.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}