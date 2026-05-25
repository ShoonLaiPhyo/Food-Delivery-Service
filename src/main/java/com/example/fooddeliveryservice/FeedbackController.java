package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.text.Text;
import javafx.scene.input.MouseEvent;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class FeedbackController {

    @FXML
    private Text star1, star2, star3, star4, star5;

    @FXML
    private TextArea feedbackTextArea;

    @FXML
    private Text ratingLabel, charCounter, statusMessage;
    @FXML
    private Text reviewTypeLabel, reviewPromptLabel;

    @FXML
    private Button submitBtn, resetBtn;

    private int currentRating = 0;
    private Text[] stars;
    private final int MAX_CHARS = 500;

    // Order details passed from confirmation page
    private int orderId;
    private int restaurantId;
    private String restaurantName;
    private double orderTotal;
    private String orderStatus;
    private String reviewType;

    @FXML
    public void initialize() {
        stars = new Text[]{star1, star2, star3, star4, star5};

        // Character counter listener
        feedbackTextArea.textProperty().addListener((obs, oldVal, newVal) -> {
            int length = newVal.length();
            if (length > MAX_CHARS) {
                feedbackTextArea.setText(oldVal);
                length = oldVal.length();
                showTemporaryMessage("Character limit is " + MAX_CHARS + " characters maximum.");
            }
            charCounter.setText(length + " / " + MAX_CHARS + " characters");

            // Change color when approaching limit
            if (length > MAX_CHARS * 0.9) {
                charCounter.setStyle("-fx-fill: #eab308;");
            } else if (length > MAX_CHARS * 0.75) {
                charCounter.setStyle("-fx-fill: #f97316;");
            } else {
                charCounter.setStyle("-fx-fill: #94a3b8;");
            }
        });

        updateStars(0);
    }

    /**
     * Set order details from confirmation page with review type
     */
    public void setOrderDetailsForFeedback(int orderId, String restaurantName, double orderTotal,
                                           String orderStatus, String reviewType, String promptMessage,
                                           int restaurantId) {
        this.orderId = orderId;
        this.restaurantId = restaurantId;
        this.restaurantName = restaurantName;
        this.orderTotal = orderTotal;
        this.orderStatus = orderStatus;
        this.reviewType = reviewType;

        // Update UI with review type
        if (reviewTypeLabel != null) {
            reviewTypeLabel.setText(reviewType);
            if (reviewType.contains("Food")) {
                reviewTypeLabel.setStyle("-fx-fill: #e67e22; -fx-font-weight: bold;");
            } else {
                reviewTypeLabel.setStyle("-fx-fill: #27ae60; -fx-font-weight: bold;");
            }
        }

        if (reviewPromptLabel != null) {
            reviewPromptLabel.setText(promptMessage);
        }

        System.out.println("Review form opened for Order #" + orderId + " - Type: " + reviewType);
    }

    @FXML
    private void handleStarClick(MouseEvent event) {
        Text clickedStar = (Text) event.getSource();
        int rating = 0;

        if (clickedStar == star1) rating = 1;
        else if (clickedStar == star2) rating = 2;
        else if (clickedStar == star3) rating = 3;
        else if (clickedStar == star4) rating = 4;
        else if (clickedStar == star5) rating = 5;

        currentRating = rating;
        updateStars(rating);

        String[] ratingMessages = {
                "",
                "😔 Very Poor - We will work to improve",
                "😕 Poor",
                "😐 Average",
                "😊 Good",
                "🤩 Excellent! Thank you very much"
        };

        ratingLabel.setText(ratingMessages[rating] + " ⭐".repeat(rating));
        ratingLabel.setStyle("-fx-fill: #f97316; -fx-font-weight: bold;");
    }

    @FXML
    private void handleStarHover(MouseEvent event) {
        Text hoveredStar = (Text) event.getSource();
        int hoverRating = 0;

        if (hoveredStar == star1) hoverRating = 1;
        else if (hoveredStar == star2) hoverRating = 2;
        else if (hoveredStar == star3) hoverRating = 3;
        else if (hoveredStar == star4) hoverRating = 4;
        else if (hoveredStar == star5) hoverRating = 5;

        // Show preview on hover
        for (int i = 0; i < stars.length; i++) {
            if (i < hoverRating) {
                stars[i].setText("★");
                stars[i].setStyle("-fx-fill: #fbbf24; -fx-font-size: 48px; -fx-cursor: hand;");
            } else {
                stars[i].setText("☆");
                stars[i].setStyle("-fx-fill: #cbd5e1; -fx-font-size: 48px; -fx-cursor: hand;");
            }
        }
    }

    @FXML
    private void handleStarExit(MouseEvent event) {
        updateStars(currentRating);
    }

    private void updateStars(int rating) {
        for (int i = 0; i < stars.length; i++) {
            if (i < rating) {
                stars[i].setText("★");
                stars[i].setStyle("-fx-fill: #fbbf24; -fx-font-size: 48px; -fx-cursor: hand;");
            } else {
                stars[i].setText("☆");
                stars[i].setStyle("-fx-fill: #cbd5e1; -fx-font-size: 48px; -fx-cursor: hand;");
            }
        }
    }

    @FXML
    private void handleSubmit() {
        // Validation
        if (currentRating == 0) {
            showTemporaryMessage("⚠️ Please select a rating by clicking on the stars.");
            return;
        }

        String reviewText = feedbackTextArea.getText().trim();
        if (reviewText.isEmpty()) {
            showTemporaryMessage("⚠️ Please write your review before submitting.");
            return;
        }

        // Get logged in user info from UserSession
        UserSession userSession = UserSession.getInstance();
        if (!userSession.isLoggedIn()) {
            showTemporaryMessage("❌ Please login to submit review.");
            return;
        }

        int customerId = userSession.getUserId();
        String customerName = userSession.getUserName();

        // Save to database
        if (saveReviewToDatabase(customerId, customerName, reviewText)) {
            System.out.println("=== Review Submitted ===");
            System.out.println("Order ID: " + orderId);
            System.out.println("Restaurant ID: " + restaurantId);
            System.out.println("Restaurant: " + restaurantName);
            System.out.println("Customer: " + customerName + " (ID: " + customerId + ")");
            System.out.println("Review Type: " + reviewType);
            System.out.println("Rating: " + currentRating + " stars");
            System.out.println("Review: " + reviewText);
            System.out.println("Time: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a")));
            System.out.println("=========================");

            showTemporaryMessage( reviewType + " submitted successfully!\nThank you for your valuable feedback!");

            // Close the review form after 1.5 seconds
            PauseTransition pause = new PauseTransition(Duration.seconds(1.5));
            pause.setOnFinished(event -> {
                Stage stage = (Stage) submitBtn.getScene().getWindow();
                stage.close();
            });
            pause.play();
        } else {
            showTemporaryMessage("❌ Failed to save review. Please try again.");
        }
    }

    /**
     * Save review to database
     */
    private boolean saveReviewToDatabase(int customerId, String customerName, String reviewText) {
        String query = "INSERT INTO customer_reviews (order_id, restaurant_id, customer_id, customer_name, review_type, rating, review_text) VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, orderId);
            pstmt.setInt(2, restaurantId);
            pstmt.setInt(3, customerId);
            pstmt.setString(4, customerName);
            pstmt.setString(5, reviewType);
            pstmt.setInt(6, currentRating);
            pstmt.setString(7, reviewText);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @FXML
    private void handleReset() {
        currentRating = 0;
        updateStars(0);
        feedbackTextArea.clear();
        ratingLabel.setText("(Click on the stars to rate)");
        ratingLabel.setStyle("-fx-fill: #64748b;");
        charCounter.setText("0 / " + MAX_CHARS + " characters");
        charCounter.setStyle("-fx-fill: #94a3b8;");
        showTemporaryMessage("🔄 Form has been reset.");
    }

    private void showTemporaryMessage(String message) {
        statusMessage.setText(message);
        statusMessage.setVisible(true);

        // Auto-hide after 3 seconds
        PauseTransition pause = new PauseTransition(Duration.seconds(3));
        pause.setOnFinished(event -> statusMessage.setVisible(false));
        pause.play();
    }
}