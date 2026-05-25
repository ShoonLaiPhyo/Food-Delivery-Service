package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class DeliveryComplaintsController implements Initializable {

    @FXML
    private FlowPane reviewsFlowPane;

    @FXML
    private Label resultCountLabel;

    @FXML
    private Button refreshButton;

    @FXML
    private TextField searchField;

    @FXML
    private Button searchButton;

    @FXML
    private Button backButton;

    private DeliveryPerson currentAgent;
    private List<Review> reviewList = new ArrayList<>();
    private List<Review> filteredList = new ArrayList<>();

    private AnchorPane dashboard;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("📋 DeliveryComplaintsController initializing...");

        reviewsFlowPane.setAlignment(Pos.TOP_CENTER);
        reviewsFlowPane.setHgap(20);
        reviewsFlowPane.setVgap(20);

        currentAgent = DeliveryPerson.getCurrentAgent();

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

        // ✅ Setup back button
        if (backButton != null) {
            backButton.setOnAction(e -> goBackToDashboard());
        }

        loadReviews();
    }

    public void setDashboard(AnchorPane dashboard) {
        this.dashboard = dashboard;
    }


    public void setCurrentAgent(DeliveryPerson agent) {
        this.currentAgent = agent;
        System.out.println("✅ Agent set in DeliveryComplaintsController: " + (agent != null ? agent.getName() : "null"));
    }


    private void goBackToDashboard() {
        System.out.println("🔙 Going back to dashboard...");

        if (dashboard != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("deliDashboard.fxml"));
                Parent dashboardRoot = loader.load();

                dashboard.getChildren().clear();
                dashboard.getChildren().add(dashboardRoot);

                AnchorPane.setTopAnchor(dashboardRoot, 0.0);
                AnchorPane.setBottomAnchor(dashboardRoot, 0.0);
                AnchorPane.setLeftAnchor(dashboardRoot, 0.0);
                AnchorPane.setRightAnchor(dashboardRoot, 0.0);

            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Error", "Failed to load dashboard: " + e.getMessage());
            }
        } else {
            // Fallback - close window if no dashboard reference
            Stage stage = (Stage) backButton.getScene().getWindow();
            if (stage != null) {
                stage.close();
            }
        }
    }

    /**
     * Load Delivery Reviews written by CUSTOMERS for THIS AGENT
     */
    private void loadReviews() {
        if (currentAgent == null) {
            System.out.println("❌ No current agent!");
            return;
        }

        reviewList.clear();


        String query = "SELECT cr.id, cr.order_id, cr.customer_name, cr.review_type, " +
                "cr.rating, cr.review_text, cr.created_at, " +
                "o.total, o.status as order_status, r.res_name " +
                "FROM customer_reviews cr " +
                "LEFT JOIN userorder o ON cr.order_id = o.id " +
                "LEFT JOIN restaurant_list r ON cr.restaurant_id = r.id " +
                "WHERE cr.review_type = 'Delivery Review' " +
                "AND cr.order_id IN (" +
                "    SELECT userorder_id FROM transactions WHERE agent_id = ? AND status = 'Delivered'" +
                ") " +
                "ORDER BY cr.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, currentAgent.getDeliPerId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Review review = new Review();
                review.setId(rs.getInt("id"));
                review.setOrderId(rs.getInt("order_id"));
                review.setCustomerName(rs.getString("customer_name"));
                review.setReviewType(rs.getString("review_type"));
                review.setRating(rs.getInt("rating"));
                review.setReviewText(rs.getString("review_text"));

                Timestamp createdAt = rs.getTimestamp("created_at");
                if (createdAt != null) {
                    review.setCreatedAt(createdAt.toLocalDateTime());
                }

                review.setOrderTotal(rs.getDouble("total"));
                review.setOrderStatus(rs.getString("order_status"));
                review.setRestaurantName(rs.getString("res_name"));

                reviewList.add(review);
            }

            System.out.println("✅ Loaded " + reviewList.size() + " Delivery Reviews for agent: " + currentAgent.getName());
            System.out.println("   Agent ID: " + currentAgent.getDeliPerId());

            filteredList.clear();
            filteredList.addAll(reviewList);
            displayReviews(filteredList);

        } catch (SQLException e) {
            System.out.println("❌ Error loading reviews: " + e.getMessage());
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
            if ((review.getRestaurantName() != null && review.getRestaurantName().toLowerCase().contains(keyword)) ||
                    (review.getReviewText() != null && review.getReviewText().toLowerCase().contains(keyword)) ||
                    (review.getCustomerName() != null && review.getCustomerName().toLowerCase().contains(keyword))) {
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

        // Header with restaurant name and rating
        HBox header = new HBox(12);
        header.setAlignment(Pos.CENTER_LEFT);

        // Customer avatar
        StackPane avatar = new StackPane();
        Circle avatarCircle = new Circle(25);
        avatarCircle.setFill(Color.web("#FF6B6B"));
        avatar.setPrefSize(50, 50);

        String firstLetter = review.getCustomerName().substring(0, 1).toUpperCase();
        Text avatarText = new Text(firstLetter);
        avatarText.setFill(Color.WHITE);
        avatarText.setFont(Font.font("System", FontWeight.BOLD, 20));
        avatar.getChildren().addAll(avatarCircle, avatarText);

        // Customer name and restaurant
        VBox infoBox = new VBox(4);
        Text nameText = new Text(review.getCustomerName());
        nameText.setFont(Font.font("System", FontWeight.BOLD, 16));

        Text restaurantText = new Text("🏪 " + (review.getRestaurantName() != null ? review.getRestaurantName() : "Unknown"));
        restaurantText.setFont(Font.font("System", 12));
        restaurantText.setFill(Color.web("#6c757d"));

        HBox typeAndRating = new HBox(10);
        typeAndRating.setAlignment(Pos.CENTER_LEFT);

        // Review type badge
        Label typeLabel = new Label("🚚 Delivery Review");
        typeLabel.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 4 12;");
        typeLabel.setFont(Font.font("System", FontWeight.BOLD, 11));

        // Rating stars
        HBox starsBox = createStars(review.getRating());

        typeAndRating.getChildren().addAll(typeLabel, starsBox);
        infoBox.getChildren().addAll(nameText, restaurantText, typeAndRating);

        header.getChildren().addAll(avatar, infoBox);

        // Review text
        TextArea reviewText = new TextArea(review.getReviewText() != null ? review.getReviewText() : "No review text");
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

        Label amountLabel = new Label(String.format("%,.0f Ks", review.getOrderTotal()));
        amountLabel.setStyle("-fx-text-fill: #28a745; -fx-font-weight: bold; -fx-font-size: 12px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Timestamp
        Text timeText = new Text(formatDateTime(review.getCreatedAt()));
        timeText.setStyle("-fx-fill: #adb5bd; -fx-font-size: 10px;");

        orderInfo.getChildren().addAll(orderLabel, amountLabel, spacer, timeText);

        // Divider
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
            if (i <= rating) {
                star.setStyle("-fx-fill: #FFD700; -fx-font-size: 14px;");
            } else {
                star.setStyle("-fx-fill: #e9ecef; -fx-font-size: 14px;");
            }
            starsBox.getChildren().add(star);
        }

        return starsBox;
    }

    private String formatDateTime(LocalDateTime dateTime) {
        if (dateTime == null) return "Unknown date";
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        return dateTime.format(formatter);
    }

    private void showNoReviewsMessage() {
        VBox messageBox = new VBox(20);
        messageBox.setAlignment(Pos.CENTER);
        messageBox.setPrefWidth(500);
        messageBox.setPrefHeight(300);

        Text messageText = new Text("🚚 No Delivery Reviews Yet");
        messageText.setFont(Font.font("System", FontWeight.BOLD, 24));
        messageText.setFill(Color.web("#6c757d"));

        Text subText = new Text("Customer delivery reviews will appear here");
        subText.setFont(Font.font("System", 14));
        subText.setFill(Color.web("#adb5bd"));

        messageBox.getChildren().addAll(messageText, subText);
        reviewsFlowPane.getChildren().add(messageBox);
    }

    private void updateResultCount(int count) {
        if (resultCountLabel != null) {
            resultCountLabel.setText("🚚 " + count + " delivery review" + (count != 1 ? "s" : "") + " found");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    // Inner class for Review
    private static class Review {
        private int id;
        private int orderId;
        private String customerName;
        private String reviewType;
        private int rating;
        private String reviewText;
        private LocalDateTime createdAt;
        private double orderTotal;
        private String orderStatus;
        private String restaurantName;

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

        public String getRestaurantName() { return restaurantName; }
        public void setRestaurantName(String restaurantName) { this.restaurantName = restaurantName; }
    }
}