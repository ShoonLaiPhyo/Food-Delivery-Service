package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.shape.Circle;

import java.net.URL;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.Date;
import java.util.Timer;
import java.util.TimerTask;

public class ComplaintsViewController implements Initializable {

    @FXML private FlowPane reviewsFlowPane;
    @FXML private Label resultCountLabel;
    @FXML private Button refreshButton;
    @FXML private TextField searchField;
    @FXML private Button searchButton;

    // ✅ Auto cleanup timer
    private Timer autoCleanupTimer;
    private static final int RETENTION_DAYS = 30;

    private Restaurant currentRestaurant;
    private List<Review> reviewList = new ArrayList<>();
    private List<Review> filteredList = new ArrayList<>();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        reviewsFlowPane.setAlignment(Pos.TOP_CENTER);
        reviewsFlowPane.setHgap(20);
        reviewsFlowPane.setVgap(20);

        // Setup search
        if (searchButton != null) {
            searchButton.setOnAction(e -> searchReviews());
        }

        if (searchField != null) {
            searchField.textProperty().addListener((obs, oldVal, newVal) -> {
                if (newVal.isEmpty()) {
                    searchReviews();
                }
            });
        }

        // Setup refresh button
        if (refreshButton != null) {
            refreshButton.setOnAction(e -> loadReviews());
        }


        startAutoCleanup();
    }


    private void startAutoCleanup() {
        autoCleanupTimer = new Timer(true);

        deleteOldReviews();

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, 2);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTime().before(new Date())) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        long initialDelay = calendar.getTimeInMillis() - System.currentTimeMillis();
        long period = 24 * 60 * 60 * 1000;

        autoCleanupTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                javafx.application.Platform.runLater(() -> deleteOldReviews());
            }
        }, initialDelay, period);
    }


    private void deleteOldReviews() {
        String deleteSql = "DELETE FROM customer_reviews WHERE created_at < DATE_SUB(NOW(), INTERVAL ? DAY)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {

            pstmt.setInt(1, RETENTION_DAYS);
            int deletedCount = pstmt.executeUpdate();

            if (deletedCount > 0) {
                System.out.println("✅ Auto deleted " + deletedCount + " old reviews (older than " + RETENTION_DAYS + " days)");

                // Current restaurant ရှိရင် reload လုပ်မယ်
                if (currentRestaurant != null) {
                    javafx.application.Platform.runLater(() -> loadReviews());
                }
            } else {
                System.out.println("ℹ️ No old reviews to delete");
            }

        } catch (SQLException e) {
            System.err.println("❌ Auto delete failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void manualCleanup() {
        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Confirm Cleanup");
        confirmAlert.setHeaderText("Delete Old Reviews");
        confirmAlert.setContentText(
                "This will delete all reviews older than " + RETENTION_DAYS + " days.\n\n" +
                        "Are you sure you want to proceed?"
        );

        confirmAlert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                deleteOldReviews();
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Cleanup Complete");
                alert.setHeaderText(null);
                alert.setContentText("Old reviews have been deleted.");
                alert.showAndWait();
            }
        });
    }


    public void setRestaurant(Restaurant restaurant) {
        this.currentRestaurant = restaurant;
        loadReviews();
    }

    private void loadReviews() {
        if (currentRestaurant == null) return;

        reviewList.clear();
        String query = "SELECT cr.id, cr.order_id, cr.customer_name, cr.review_type, " +
                "cr.rating, cr.review_text, cr.created_at, " +
                "o.total, o.status as order_status " +
                "FROM customer_reviews cr " +
                "LEFT JOIN userorder o ON cr.order_id = o.id " +
                "WHERE cr.restaurant_id = ? " +
                "ORDER BY cr.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, currentRestaurant.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Review review = new Review();
                review.setId(rs.getInt("id"));
                review.setOrderId(rs.getInt("order_id"));
                review.setCustomerName(rs.getString("customer_name"));
                review.setReviewType(rs.getString("review_type"));
                review.setRating(rs.getInt("rating"));
                review.setReviewText(rs.getString("review_text"));
                review.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
                review.setOrderTotal(rs.getDouble("total"));
                review.setOrderStatus(rs.getString("order_status"));

                reviewList.add(review);
            }

            filteredList.clear();
            filteredList.addAll(reviewList);
            displayReviews(filteredList);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Could not load reviews: " + e.getMessage());
        }
    }

    private void searchReviews() {
        if (searchField == null || searchField.getText().isEmpty()) {
            filteredList.clear();
            filteredList.addAll(reviewList);
            displayReviews(filteredList);
            return;
        }

        String keyword = searchField.getText().toLowerCase().trim();
        List<Review> searchResults = new ArrayList<>();

        for (Review review : reviewList) {
            if (review.getCustomerName().toLowerCase().contains(keyword) ||
                    review.getReviewText().toLowerCase().contains(keyword)) {
                searchResults.add(review);
            }
        }

        displayReviews(searchResults);
    }

    private void displayReviews(List<Review> reviews) {
        reviewsFlowPane.getChildren().clear();

        if (reviews.isEmpty()) {
            showNoReviewsMessage();
            updateResultCount(0);
            return;
        }

        for (Review review : reviews) {
            VBox card = createReviewCard(review);
            reviewsFlowPane.getChildren().add(card);
        }

        updateResultCount(reviews.size());
    }

    private VBox createReviewCard(Review review) {
        VBox card = new VBox(12);
        card.setPrefWidth(380);
        card.setMinHeight(220);
        card.setStyle(
                "-fx-background-color: white;" +
                        "-fx-background-radius: 20;" +
                        "-fx-padding: 20;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.15), 15, 0, 0, 5);"
        );

        // Header
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        StackPane avatar = new StackPane();
        Circle avatarCircle = new Circle(25);
        avatarCircle.setFill(Color.web("#FF6B6B"));
        avatar.setPrefSize(50, 50);

        String firstLetter = review.getCustomerName().substring(0, 1).toUpperCase();
        Text avatarText = new Text(firstLetter);
        avatarText.setFill(Color.WHITE);
        avatarText.setFont(Font.font("System", FontWeight.BOLD, 20));
        avatar.getChildren().addAll(avatarCircle, avatarText);

        VBox customerInfo = new VBox(4);
        Text nameText = new Text(review.getCustomerName());
        nameText.setFont(Font.font("System", FontWeight.BOLD, 16));

        HBox typeAndRating = new HBox(10);
        typeAndRating.setAlignment(Pos.CENTER_LEFT);

        Label typeLabel = new Label(review.getReviewType());
        if (review.getReviewType().contains("Food")) {
            typeLabel.setStyle("-fx-background-color: #FFA500; -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 4 12;");
        } else {
            typeLabel.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 4 12;");
        }
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 11));

        HBox starsBox = createStars(review.getRating());
        typeAndRating.getChildren().addAll(typeLabel, starsBox);
        customerInfo.getChildren().addAll(nameText, typeAndRating);
        header.getChildren().addAll(avatar, customerInfo);

        // Review text
        TextArea reviewText = new TextArea(review.getReviewText());
        reviewText.setEditable(false);
        reviewText.setWrapText(true);
        reviewText.setPrefRowCount(3);
        reviewText.setStyle(
                "-fx-background-color: #f8f9fa;" +
                        "-fx-background-radius: 12;" +
                        "-fx-border-radius: 12;" +
                        "-fx-border-color: #e9ecef;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10;"
        );

        // Order info
        HBox orderInfo = new HBox(15);
        orderInfo.setAlignment(Pos.CENTER_LEFT);

        Label orderLabel = new Label("Order #" + review.getOrderId());
        orderLabel.setStyle("-fx-text-fill: #6c757d; -fx-font-size: 11px;");

        Label amountLabel = new Label(String.format("$%.2f", review.getOrderTotal()));
        amountLabel.setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold; -fx-font-size: 12px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        Text timeText = new Text(formatDateTime(review.getCreatedAt()));
        timeText.setStyle("-fx-fill: #adb5bd; -fx-font-size: 10px;");

        orderInfo.getChildren().addAll(orderLabel, amountLabel, spacer, timeText);

        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #e9ecef;");

        card.getChildren().addAll(header, reviewText, separator, orderInfo);
        return card;
    }

    private HBox createStars(int rating) {
        HBox starsBox = new HBox(3);
        starsBox.setAlignment(Pos.CENTER_LEFT);
        for (int i = 1; i <= 5; i++) {
            Text star = new Text(i <= rating ? "★" : "☆");
            star.setStyle(i <= rating ? "-fx-fill: #FFD700; -fx-font-size: 14px;" : "-fx-fill: #e9ecef; -fx-font-size: 14px;");
            starsBox.getChildren().add(star);
        }
        return starsBox;
    }

    private String formatDateTime(LocalDateTime dateTime) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        return dateTime.format(formatter);
    }

    private void showNoReviewsMessage() {
        VBox messageBox = new VBox(20);
        messageBox.setAlignment(Pos.CENTER);
        messageBox.setPrefWidth(500);
        messageBox.setPrefHeight(300);

        Text messageText = new Text("📝 No Reviews Yet");
        messageText.setFont(Font.font("System", FontWeight.BOLD, 24));
        messageText.setFill(Color.web("#6c757d"));

        Text subText = new Text("Customer reviews will appear here");
        subText.setFont(Font.font("System", 14));
        subText.setFill(Color.web("#adb5bd"));

        messageBox.getChildren().addAll(messageText, subText);
        reviewsFlowPane.getChildren().add(messageBox);
    }

    private void updateResultCount(int count) {
        if (resultCountLabel != null) {
            resultCountLabel.setText("📊 " + count + " review" + (count != 1 ? "s" : "") + " found");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Cleanup on close
    public void shutdown() {
        if (autoCleanupTimer != null) {
            autoCleanupTimer.cancel();
        }
    }

    // Inner class
    private static class Review {
        private int id, orderId, rating;
        private String customerName, reviewType, reviewText, orderStatus;
        private LocalDateTime createdAt;
        private double orderTotal;

        // Getters and Setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public int getOrderId() { return orderId; }
        public void setOrderId(int orderId) { this.orderId = orderId; }
        public String getCustomerName() { return customerName; }
        public void setCustomerName(String customerName) { this.customerName = customerName; }
        public String getReviewType() { return reviewType; }
        public void setReviewType(String reviewType) { this.reviewType = reviewType; }
        public int getRating() { return rating; }
        public void setRating(int rating) { this.rating = rating; }
        public String getReviewText() { return reviewText; }
        public void setReviewText(String reviewText) { this.reviewText = reviewText; }
        public LocalDateTime getCreatedAt() { return createdAt; }
        public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
        public double getOrderTotal() { return orderTotal; }
        public void setOrderTotal(double orderTotal) { this.orderTotal = orderTotal; }
        public String getOrderStatus() { return orderStatus; }
        public void setOrderStatus(String orderStatus) { this.orderStatus = orderStatus; }
    }
}