package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PendingRestaurantsController {

    @FXML
    private ListView<Restaurant> pendingListView;
    @FXML
    private ListView<Restaurant> approvedListView;
    @FXML
    private ListView<Restaurant> rejectedListView;
    @FXML
    private Label pendingCount;
    @FXML
    private Label approvedCount;
    @FXML
    private Label rejectedCount;
    @FXML
    private Label statusLabel;
    @FXML
    private TabPane tabPane;

    private ObservableList<Restaurant> pendingList = FXCollections.observableArrayList();
    private ObservableList<Restaurant> approvedList = FXCollections.observableArrayList();
    private ObservableList<Restaurant> rejectedList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        // Set custom cell factory for pending list to show detailed info
        pendingListView.setCellFactory(lv -> new RestaurantRequestCell());

        // Simple cell factory for approved and rejected lists
        approvedListView.setCellFactory(lv -> new ListCell<Restaurant>() {
            @Override
            protected void updateItem(Restaurant item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText("🍽️ " + item.getName() + " | 📞 " + item.getPhone() + " | 📍 " + item.getAddress());
                }
            }
        });

        rejectedListView.setCellFactory(lv -> new ListCell<Restaurant>() {
            @Override
            protected void updateItem(Restaurant item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText("🍽️ " + item.getName() + " | 📞 " + item.getPhone() + " | 📍 " + item.getAddress());
                }
            }
        });

        loadAllRequests();
    }

    @FXML
    private void refreshRequests() {
        loadAllRequests();
        statusLabel.setText("✅ Refreshed!");
        statusLabel.setStyle("-fx-text-fill: #10b981;");

        // Reset status after 2 seconds
        new Thread(() -> {
            try {
                Thread.sleep(2000);
                javafx.application.Platform.runLater(() -> {
                    statusLabel.setText("Select a pending request to approve or reject");
                    statusLabel.setStyle("-fx-text-fill: #3b82f6;");
                });
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void loadAllRequests() {
        loadPendingRequests();
        loadApprovedRequests();
        loadRejectedRequests();
        updateCounts();
    }

    private void loadPendingRequests() {
        pendingList.clear();
        String sql = "SELECT * FROM restaurant_list WHERE status = 'pending' ORDER BY submitted_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Restaurant r = new Restaurant();
                r.setId(rs.getInt("id"));
                r.setName(rs.getString("res_name"));
                r.setPhone(rs.getString("phone"));
                r.setAddress(rs.getString("address"));
                r.setPhotoPath(rs.getString("rphoto"));
                r.setPlat(rs.getDouble("rlat"));
                r.setPLng(rs.getDouble("rlng"));
                r.setStatus(rs.getString("status"));
                pendingList.add(r);
            }
            pendingListView.setItems(pendingList);

        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("❌ Error loading pending requests: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #ef4444;");
        }
    }

    private void loadApprovedRequests() {
        approvedList.clear();
        String sql = "SELECT * FROM restaurant_list WHERE status = 'approved' ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Restaurant r = new Restaurant();
                r.setId(rs.getInt("id"));
                r.setName(rs.getString("res_name"));
                r.setPhone(rs.getString("phone"));
                r.setAddress(rs.getString("address"));
                r.setPhotoPath(rs.getString("rphoto"));
                r.setPlat(rs.getDouble("rlat"));
                r.setPLng(rs.getDouble("rlng"));
                r.setStatus(rs.getString("status"));
                approvedList.add(r);
            }
            approvedListView.setItems(approvedList);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void loadRejectedRequests() {
        rejectedList.clear();
        String sql = "SELECT * FROM restaurant_list WHERE status = 'rejected' ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Restaurant r = new Restaurant();
                r.setId(rs.getInt("id"));
                r.setName(rs.getString("res_name"));
                r.setPhone(rs.getString("phone"));
                r.setAddress(rs.getString("address"));
                r.setPhotoPath(rs.getString("rphoto"));
                r.setPlat(rs.getDouble("rlat"));
                r.setPLng(rs.getDouble("rlng"));
                r.setStatus(rs.getString("status"));
                rejectedList.add(r);
            }
            rejectedListView.setItems(rejectedList);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateCounts() {
        pendingCount.setText(String.valueOf(pendingList.size()));
        approvedCount.setText(String.valueOf(approvedList.size()));
        rejectedCount.setText(String.valueOf(rejectedList.size()));
    }

    @FXML
    private void approveSelected() {
        Restaurant selected = pendingListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("⚠️ Please select a restaurant request to approve!");
            statusLabel.setStyle("-fx-text-fill: #f59e0b;");
            return;
        }

        // Confirmation dialog
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Approval");
        alert.setHeaderText("Approve Restaurant Request");
        alert.setContentText("Are you sure you want to approve '" + selected.getName() + "'?\n\nThis restaurant will appear in the main restaurant list.");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            updateRestaurantStatus(selected.getId(), "approved");
            statusLabel.setText("✅ Approved: " + selected.getName());
            statusLabel.setStyle("-fx-text-fill: #10b981;");
            loadAllRequests();
        }
    }

    @FXML
    private void rejectSelected() {
        Restaurant selected = pendingListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("⚠️ Please select a restaurant request to reject!");
            statusLabel.setStyle("-fx-text-fill: #f59e0b;");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Rejection");
        alert.setHeaderText("Reject Restaurant Request");
        alert.setContentText("Are you sure you want to reject '" + selected.getName() + "'?");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            updateRestaurantStatus(selected.getId(), "rejected");
            statusLabel.setText("❌ Rejected: " + selected.getName());
            statusLabel.setStyle("-fx-text-fill: #ef4444;");
            loadAllRequests();
        }
    }

    @FXML
    private void deleteSelected() {
        Restaurant selected = pendingListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("⚠️ Please select a restaurant request to delete!");
            statusLabel.setStyle("-fx-text-fill: #f59e0b;");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirm Deletion");
        alert.setHeaderText("Delete Restaurant Request");
        alert.setContentText("Are you sure you want to permanently delete '" + selected.getName() + "'?\n\nThis action cannot be undone!");

        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            deleteRestaurant(selected.getId());
            statusLabel.setText("🗑️ Deleted: " + selected.getName());
            statusLabel.setStyle("-fx-text-fill: #6b7280;");
            loadAllRequests();
        }
    }

    private void updateRestaurantStatus(int restaurantId, String status) {
        String sql = "UPDATE restaurant_list SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, restaurantId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("❌ Database error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #ef4444;");
        }
    }

    private void deleteRestaurant(int restaurantId) {
        String sql = "DELETE FROM restaurant_list WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, restaurantId);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            statusLabel.setText("❌ Database error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: #ef4444;");
        }
    }

    // Custom cell for pending requests with detailed view
    class RestaurantRequestCell extends ListCell<Restaurant> {
        @Override
        protected void updateItem(Restaurant item, boolean empty) {
            super.updateItem(item, empty);
            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                VBox vbox = new VBox(5);
                vbox.setStyle("-fx-padding: 10; -fx-background-color: #f8fafc; -fx-border-color: #e2e8f0; -fx-border-radius: 5; -fx-background-radius: 5;");

                Label nameLabel = new Label("🍽️ " + item.getName());
                nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

                Label phoneLabel = new Label("📞 " + item.getPhone());
                phoneLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");

                Label addressLabel = new Label("📍 " + item.getAddress());
                addressLabel.setStyle("-fx-font-size: 13px; -fx-text-fill: #475569;");
                addressLabel.setWrapText(true);

                HBox actionBox = new HBox(10);
                Button approveBtn = new Button("✅ Approve");
                Button rejectBtn = new Button("❌ Reject");

                approveBtn.setStyle("-fx-background-color: #10b981; -fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 5 10;");
                rejectBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-size: 12px; -fx-padding: 5 10;");

                approveBtn.setOnAction(e -> {
                    updateRestaurantStatus(item.getId(), "approved");
                    loadAllRequests();
                });

                rejectBtn.setOnAction(e -> {
                    updateRestaurantStatus(item.getId(), "rejected");
                    loadAllRequests();
                });

                actionBox.getChildren().addAll(approveBtn, rejectBtn);
                vbox.getChildren().addAll(nameLabel, phoneLabel, addressLabel, actionBox);

                setGraphic(vbox);
                setText(null);
            }
        }
    }
}