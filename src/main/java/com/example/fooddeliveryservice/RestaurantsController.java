
package com.example.fooddeliveryservice;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.sql.*;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

public class RestaurantsController implements Initializable {

    @FXML private FlowPane restaurantsFlowPane;
    @FXML private TextField searchBox;
    @FXML private Text resultCount;
    @FXML private Label userNameLabel;
    @FXML private Label operatingHoursLabel;
    @FXML private Label statusLabel;
    @FXML private Button orderTrackingButton;
    @FXML private Hyperlink orderHistoryLink;
    @FXML private Button refreshButton;
    @FXML private Button logoutButton;
    @FXML private AnchorPane rootPane;
    @FXML private Circle profileCircle;
    @FXML private ImageView profileImageView;
    @FXML private Text profileIconText;

    private List<Restaurant> restaurantList = new ArrayList<>();
    private List<Restaurant> filteredList = new ArrayList<>();
    private Timer statusCheckTimer;
    private String currentUserCity;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("=== RestaurantsController initialize START ===");

        restaurantsFlowPane.setAlignment(Pos.TOP_CENTER);

        // ✅ Immediate profile update (NO Platform.runLater)
        immediateProfileUpdate();

        // Load data
        loadUserCity();
        loadRestaurants();
        displayRestaurants(restaurantList);

        // UI adjustments that need scene to be ready
        Platform.runLater(() -> {
            maximizeWindow();
            updateOperatingHoursDisplay();
            checkRestaurantStatus();
            // ✅ SECOND attempt to load profile after scene is ready
            delayedProfileUpdate();
        });

        startStatusCheckTimer();
        searchBox.textProperty().addListener((observable, oldValue, newValue) -> {
            searchRestaurants(newValue);
        });
        setupRefreshButton();

        System.out.println("=== RestaurantsController initialize END ===");
    }

    /**
     * ✅ Immediate profile update - loads as soon as controller is created
     */
    private void immediateProfileUpdate() {
        System.out.println("immediateProfileUpdate() called");
        if (userNameLabel != null && profileImageView != null && profileIconText != null) {
            if (UserSession.getInstance().isLoggedIn()) {
                User currentUser = UserSession.getInstance().getCurrentUser();
                System.out.println("User: " + currentUser.getUname());
                System.out.println("Profile path: " + currentUser.getProfilePicturePath());
                userNameLabel.setText(currentUser.getUname());
                loadProfileImageDirect(currentUser);
            } else {
                userNameLabel.setText("Guest");
                showDefaultProfileIcon();
            }
        } else {
            System.out.println("WARNING: UI components not ready yet!");
        }
    }

    /**
     * ✅ Delayed profile update - runs after scene is fully loaded
     */
    private void delayedProfileUpdate() {
        System.out.println("delayedProfileUpdate() called - after scene ready");
        if (UserSession.getInstance().isLoggedIn()) {
            User currentUser = UserSession.getInstance().getCurrentUser();
            // Force reload from database to get latest profile
            User refreshedUser = UserDAO.getUserById(currentUser.getUid());
            if (refreshedUser != null) {
                UserSession.getInstance().setCurrentUser(refreshedUser);
                userNameLabel.setText(refreshedUser.getUname());
                loadProfileImageDirect(refreshedUser);
            } else {
                loadProfileImageDirect(currentUser);
            }
        }
    }

    /**
     * ✅ Direct profile image loading with multiple fallback strategies
     */
    private void loadProfileImageDirect(User user) {
        String imagePath = user.getProfilePicturePath();
        System.out.println("loadProfileImageDirect - Path: " + imagePath);

        // Strategy 1: Try direct file path
        if (imagePath != null && !imagePath.isEmpty() && !imagePath.equals("null")) {
            File file = new File(imagePath);
            System.out.println("File exists: " + file.exists() + " | Path: " + file.getAbsolutePath());

            if (file.exists()) {
                try {
                    Image image = new Image(file.toURI().toString(), 40, 40, true, true);
                    // Wait for image to load
                    image.progressProperty().addListener((obs, old, progress) -> {
                        if (progress.doubleValue() == 1.0) {
                            Platform.runLater(() -> {
                                profileImageView.setImage(image);
                                profileImageView.setVisible(true);
                                profileIconText.setVisible(false);
                                System.out.println("✅ Profile image loaded successfully");
                            });
                        }
                    });
                    // If image loads instantly
                    if (image.getProgress() == 1.0 || image.getException() != null) {
                        profileImageView.setImage(image);
                        profileImageView.setVisible(true);
                        profileIconText.setVisible(false);
                        System.out.println("✅ Profile image set instantly");
                    }
                    return;
                } catch (Exception e) {
                    System.out.println("Error loading image: " + e.getMessage());
                    e.printStackTrace();
                }
            } else {
                System.out.println("File not found, trying to find in resources");
                // Strategy 2: Try to find in resources
                String resourcePath = "/com/example/fooddeliveryservice/" + new File(imagePath).getName();
                try {
                    Image resourceImage = new Image(getClass().getResourceAsStream(resourcePath));
                    if (resourceImage != null && !resourceImage.isError()) {
                        profileImageView.setImage(resourceImage);
                        profileImageView.setVisible(true);
                        profileIconText.setVisible(false);
                        System.out.println("✅ Image loaded from resources");
                        return;
                    }
                } catch (Exception ex) {
                    System.out.println("Resource load failed: " + ex.getMessage());
                }
            }
        }

        // Strategy 3: Default profile image from resources
        try {
            InputStream defaultStream = getClass().getResourceAsStream("/com/example/fooddeliveryservice/default-profile.png");
            if (defaultStream != null) {
                Image defaultImage = new Image(defaultStream);
                profileImageView.setImage(defaultImage);
                profileImageView.setVisible(true);
                profileIconText.setVisible(false);
                System.out.println("✅ Default profile image loaded");
                return;
            }
        } catch (Exception e) {
            System.out.println("Could not load default image: " + e.getMessage());
        }

        // Strategy 4: Show text icon
        showDefaultProfileIcon();
    }

    private void showDefaultProfileIcon() {
        Platform.runLater(() -> {
            profileImageView.setImage(null);
            profileImageView.setVisible(false);
            profileIconText.setVisible(true);
            profileIconText.setText("👤");
            System.out.println("📌 Showing default profile icon");
        });
    }

    private void loadUserCity() {
        if (!UserSession.getInstance().isLoggedIn()) {
            currentUserCity = null;
            System.out.println("⚠️ No user logged in, showing all restaurants");
            return;
        }

        User currentUser = UserSession.getInstance().getCurrentUser();
        String query = "SELECT city FROM user_resgister WHERE uid = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, currentUser.getUid());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                currentUserCity = rs.getString("city");
                System.out.println("✅ User city: " + currentUserCity);
            } else {
                currentUserCity = null;
                System.out.println("⚠️ No city found for user");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            currentUserCity = null;
        }
    }

    private void checkRestaurantStatus() {
        boolean isOpen = RestaurantOperatingHours.isRestaurantOpen();

        Platform.runLater(() -> {
            if (statusLabel != null) {
                if (isOpen) {
                    statusLabel.setText("🍽️ " + RestaurantOperatingHours.getStatusText());
                    statusLabel.setStyle("-fx-text-fill: #4CAF50; -fx-font-weight: bold; -fx-font-size: 11px;");
                } else {
                    statusLabel.setText("🔴 " + RestaurantOperatingHours.getStatusText());
                    statusLabel.setStyle("-fx-text-fill: #FF5252; -fx-font-weight: bold; -fx-font-size: 11px;");
                }
            }

            if (operatingHoursLabel != null) {
                operatingHoursLabel.setText(RestaurantOperatingHours.getOperatingHours());
            }
        });
    }

    private void startStatusCheckTimer() {
        if (statusCheckTimer != null) {
            statusCheckTimer.cancel();
        }

        statusCheckTimer = new Timer(true);
        statusCheckTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    checkRestaurantStatus();
                    loadRestaurants();

                    if (searchBox != null && !searchBox.getText().isEmpty()) {
                        searchRestaurants(searchBox.getText());
                    } else {
                        displayRestaurants(restaurantList);
                    }
                });
            }
        }, 0, 60000);
    }

    private void setupRefreshButton() {
        if (refreshButton != null) {
            refreshButton.setOnAction(event -> refreshRestaurants());

            refreshButton.setOnMouseEntered(e -> {
                refreshButton.setStyle("-fx-background-color: rgba(255,255,255,0.4); " +
                        "-fx-border-color: white; -fx-border-radius: 20; " +
                        "-fx-background-radius: 20; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-padding: 8 20; -fx-cursor: hand;");
            });

            refreshButton.setOnMouseExited(e -> {
                refreshButton.setStyle("-fx-background-color: rgba(255,255,255,0.2); " +
                        "-fx-border-color: white; -fx-border-radius: 20; " +
                        "-fx-background-radius: 20; -fx-text-fill: white; " +
                        "-fx-font-weight: bold; -fx-padding: 8 20; -fx-cursor: hand;");
            });
        }
    }

    private void maximizeWindow() {
        try {
            if (restaurantsFlowPane != null && restaurantsFlowPane.getScene() != null) {
                Window window = restaurantsFlowPane.getScene().getWindow();
                if (window instanceof Stage) {
                    ((Stage) window).setMaximized(true);
                }
            }
        } catch (Exception e) {
            System.err.println("Could not maximize window: " + e.getMessage());
        }
    }

    private void updateOperatingHoursDisplay() {
        if (operatingHoursLabel != null) {
            operatingHoursLabel.setText(RestaurantOperatingHours.getOperatingHours());
            operatingHoursLabel.setStyle("-fx-text-fill: #FFD700; -fx-font-size: 10px; -fx-font-weight: bold;");
        }
    }

    @FXML
    private void showUserProfile(MouseEvent event) {
        if (!UserSession.getInstance().isLoggedIn()) {
            showAlert(Alert.AlertType.WARNING, "Not Logged In", "Please login first.");
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("UserProfile.fxml"));
            Parent root = loader.load();
            UserProfileController controller = loader.getController();
            controller.setUserData(UserSession.getInstance().getCurrentUser());
            Stage stage = new Stage();
            stage.setTitle("User Profile");
            stage.setScene(new Scene(root));
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(((Node) event.getSource()).getScene().getWindow());
            stage.showAndWait();

            // ✅ After profile closes, refresh everything
            refreshUserDataAndUI();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Cannot open profile.");
        }
    }

    /**
     * ✅ Refresh user data from database and update UI
     */
    private void refreshUserDataAndUI() {
        if (UserSession.getInstance().isLoggedIn()) {
            User currentUser = UserSession.getInstance().getCurrentUser();
            User refreshedUser = UserDAO.getUserById(currentUser.getUid());
            if (refreshedUser != null) {
                UserSession.getInstance().setCurrentUser(refreshedUser);
                immediateProfileUpdate();
                loadUserCity();
                refreshRestaurants();
            }
        }
    }

    @FXML
    private void showOrderHistory() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("UserOrderHistory.fxml"));
            Parent root = loader.load();
            Stage historyStage = new Stage();
            historyStage.setTitle("Order History");
            historyStage.setScene(new Scene(root, 900, 600));
            historyStage.initModality(Modality.APPLICATION_MODAL);
            historyStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error", "Could not open order history.");
        }
    }

//    @FXML
//    private void showOrderTracking() {
//        try {
//            OrderDAO orderDAO = new OrderDAO();
//            int latestOrderId = orderDAO.getLatestOrderId();
//
//            if (latestOrderId == -1) {
//                showAlert(Alert.AlertType.INFORMATION, "No Orders",
//                        "You haven't placed any orders yet.");
//                return;
//            }
//
//            Order order = orderDAO.getOrderById(latestOrderId);
//            if (order != null) {
//                openOrderConfirmation(order);
//            } else {
//                showAlert(Alert.AlertType.ERROR, "Error", "Could not load order details.");
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load order.");
//        }
//    }

    @FXML
    private void showOrderTracking() {
        try {

            int currentUserId = UserSession.getInstance().getUserId();

            if (currentUserId == -1) {
                showAlert(Alert.AlertType.WARNING, "Not Logged In",
                        "Please login first to track your orders.");
                return;
            }

            OrderDAO orderDAO = new OrderDAO();
            int latestOrderId = orderDAO.getLatestOrderIdByUserId(currentUserId);

            if (latestOrderId == -1) {
                showAlert(Alert.AlertType.INFORMATION, "No Orders",
                        "You haven't placed any orders yet.");
                return;
            }

            Order order = orderDAO.getOrderById(latestOrderId);
            if (order != null) {
                // ✅ Controller ကို မှန်မှန်ခေါ်ပါ
                openOrderConfirmation(order);
            } else {
                showAlert(Alert.AlertType.ERROR, "Error", "Could not load order details.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load order.");
        }
    }

//    private void openOrderConfirmation(Order order) {
//        try {
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/order-confirmation.fxml"));
//            Parent root = loader.load();
//
//            OrderConfirmationController controller = loader.getController();
//
//            // ✅ Stage ကိုသိမ်းပါ
//            Stage stage = new Stage();
//            controller.setStage(stage);
//
//            // ✅ Order ရဲ့အချက်အလက်တွေကို ပေးပို့ပါ
//            controller.setOrderDetailsWithStatus(
//                    order.getId(),
//                    order.getItemName(),
//                    order.getRestaurantName(),
//                    order.getAddress(),
//                    order.getPhone(),
//                    order.getTotalAmount(),
//                    order.getDeliveryFee(),
//                    order.getTotalAmount() + order.getDeliveryFee(),
//                    order.getStatus()
//            );
//
//            stage.setTitle("Order Confirmation - #" + order.getId());
//            stage.setScene(new Scene(root));
//            stage.setMaximized(true);
//            stage.initModality(Modality.APPLICATION_MODAL);
//            stage.show();
//
//        } catch (IOException e) {
//            e.printStackTrace();
//            showAlert(Alert.AlertType.ERROR, "Error", "Cannot open order confirmation.");
//        }
//    }

    private void openOrderConfirmation(Order order) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/order-confirmation.fxml"));
            Parent root = loader.load();
            OrderConfirmationController controller = loader.getController();
            controller.setOrderDetailsWithStatus(
                    order.getId(), order.getItemName(), order.getRestaurantName(),
                    order.getAddress(), order.getPhone(), order.getTotalAmount(),
                    order.getDeliveryFee(), order.getTotalAmount() + order.getDeliveryFee(),
                    order.getStatus()
            );
            Stage stage = new Stage();
            stage.setTitle("Order Confirmation - #" + order.getId());
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadRestaurants() {
        restaurantList.clear();

        boolean isOperatingTime = RestaurantOperatingHours.isRestaurantOpen();

        String query;
        PreparedStatement pstmt = null;

        try (Connection conn = DBConnection.getConnection()) {

            if (currentUserCity != null && !currentUserCity.isEmpty()) {

                //show only this city
                query = "SELECT id, res_name, phone, address, rphoto, rlat, rlng, " +
                        "COALESCE(is_open, TRUE) as is_open, status, city " +
                        "FROM restaurant_list " +
                        "WHERE status = 'approved' AND city = ? " +
                        "ORDER BY res_name";
                pstmt = conn.prepareStatement(query);
                pstmt.setString(1, currentUserCity);
                System.out.println("✅ Filtering restaurants by city: " + currentUserCity);
            } else {
                //don't know city show all city
                query = "SELECT id, res_name, phone, address, rphoto, rlat, rlng, " +
                        "COALESCE(is_open, TRUE) as is_open, status, city " +
                        "FROM restaurant_list " +
                        "WHERE status = 'approved' " +
                        "ORDER BY res_name";
                pstmt = conn.prepareStatement(query);
                System.out.println("⚠️ No user city, showing all approved restaurants");
            }

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                boolean dbOpenStatus = rs.getBoolean("is_open");
                boolean finalStatus = dbOpenStatus && isOperatingTime;

                Restaurant restaurant = new Restaurant(
                        rs.getInt("id"),
                        rs.getString("res_name"),
                        rs.getString("phone"),
                        rs.getString("address"),
                        rs.getString("rphoto"),
                        rs.getDouble("rlat"),
                        rs.getDouble("rlng"),
                        finalStatus
                );
                restaurant.setStatus(rs.getString("status"));
                restaurant.setCity(rs.getString("city"));
                restaurantList.add(restaurant);
            }
            updateResultCount(restaurantList.size());
            System.out.println("✅ Loaded " + restaurantList.size() + " restaurants for city: " + currentUserCity);

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Could not load restaurants.");
        } finally {
            if (pstmt != null) {
                try { pstmt.close(); } catch (SQLException e) {}
            }
        }
    }

    private void displayRestaurants(List<Restaurant> restaurants) {
        restaurantsFlowPane.getChildren().clear();

        if (restaurants.isEmpty()) {
            showNoRestaurantsMessage();
            return;
        }

        HBox currentRow = null;
        int count = 0;

        for (Restaurant restaurant : restaurants) {
            if (count % 4 == 0) {
                currentRow = new HBox(30);
                currentRow.setAlignment(Pos.CENTER);
                restaurantsFlowPane.getChildren().add(currentRow);
            }

            VBox card = createRestaurantCard(restaurant);

            if (!restaurant.isOpen()) {
                card.setOpacity(0.5);
                card.setDisable(true);
                StackPane cardWithOverlay = new StackPane();
                cardWithOverlay.getChildren().add(card);
                Text closedBadge = new Text("🔒 CLOSED");
                closedBadge.setFill(Color.WHITE);
                closedBadge.setFont(Font.font("System", FontWeight.BOLD, 14));
                closedBadge.setStyle("-fx-background-color: rgba(0,0,0,0.7); -fx-padding: 5 10; -fx-background-radius: 20;");
                StackPane.setAlignment(closedBadge, Pos.TOP_RIGHT);
                cardWithOverlay.getChildren().add(closedBadge);
                currentRow.getChildren().add(cardWithOverlay);
            } else {
                currentRow.getChildren().add(card);
            }
            count++;
        }
    }

    private VBox createRestaurantCard(Restaurant restaurant) {
        String[] cardColors = {
                "linear-gradient(135deg, #FF6B6B, #FF8E8E)",
                "linear-gradient(135deg, #4ECDC4, #6FD9D1)",
                "linear-gradient(135deg, #45B7D1, #6EC9E0)",
                "linear-gradient(135deg, #96CEB4, #B2DEC5)",
                "linear-gradient(135deg, #FFEAA7, #FFF2C9)",
                "linear-gradient(135deg, #D4A5A5, #E3BCBC)",
                "linear-gradient(135deg, #9B9B9B, #B8B8B8)",
                "linear-gradient(135deg, #A8D8EA, #C1E3F0)"
        };

        String cardColor = cardColors[restaurant.getId() % cardColors.length];

        VBox card = new VBox(10);
        card.setPrefWidth(240);
        card.setPrefHeight(280);
        card.setStyle("-fx-background-color: " + cardColor + ";" +
                "-fx-background-radius: 20;-fx-padding: 15;" +
                "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);");
        card.setAlignment(Pos.TOP_CENTER);

        card.setOnMouseEntered(e -> {
            if (restaurant.isOpen()) {
                card.setStyle("-fx-background-color: " + cardColor + ";" +
                        "-fx-background-radius: 20;-fx-padding: 15;" +
                        "-fx-effect: dropshadow(gaussian, rgba(255,255,255,0.3), 15, 0, 0, 5);" +
                        "-fx-scale-x: 1.03;-fx-scale-y: 1.03;" +
                        "-fx-border-color: white;-fx-border-width: 2;");
            }
        });

        card.setOnMouseExited(e -> {
            card.setStyle("-fx-background-color: " + cardColor + ";" +
                    "-fx-background-radius: 20;-fx-padding: 15;" +
                    "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 10, 0, 0, 3);" +
                    "-fx-scale-x: 1.0;-fx-scale-y: 1.0;" +
                    "-fx-border-color: transparent;");
        });

        StackPane imageContainer = new StackPane();
        imageContainer.setPrefWidth(140);
        imageContainer.setPrefHeight(140);

        Circle clip = new Circle(65);
        clip.setCenterX(70);
        clip.setCenterY(70);

        ImageView imageView = new ImageView();
        imageView.setFitHeight(140);
        imageView.setFitWidth(140);
        imageView.setClip(clip);

        String imagePath = restaurant.getPhoto();
        if (imagePath != null && !imagePath.isEmpty()) {
            try {
                File file = new File(imagePath);
                if (file.exists()) {
                    imageView.setImage(new Image(file.toURI().toString()));
                } else {
                    setDefaultImage(imageView);
                }
            } catch (Exception e) {
                setDefaultImage(imageView);
            }
        } else {
            setDefaultImage(imageView);
        }

        Circle borderCircle = new Circle(67);
        borderCircle.setFill(null);
        borderCircle.setStroke(Color.WHITE);
        borderCircle.setStrokeWidth(2);
        borderCircle.setCenterX(70);
        borderCircle.setCenterY(70);

        imageContainer.getChildren().addAll(imageView, borderCircle);

        Text nameText = new Text(restaurant.getName());
        nameText.setFill(Color.WHITE);
        nameText.setFont(Font.font("System", FontWeight.BOLD, 16));
        nameText.setWrappingWidth(210);
        nameText.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);

        Text cityBadge = new Text("📍 " + (restaurant.getCity() != null ? restaurant.getCity() : "Unknown"));
        cityBadge.setFill(Color.YELLOW);
        cityBadge.setFont(Font.font("System", FontWeight.NORMAL, 10));

        Rectangle line = new Rectangle(40, 2);
        line.setStyle("-fx-fill: rgba(255,255,255,0.5);");

        Button viewMenuBtn = new Button("View Menu");
        viewMenuBtn.setStyle("-fx-background-color: rgba(255,255,255,0.2);" +
                "-fx-background-radius: 15;-fx-text-fill: white;-fx-font-weight: bold;" +
                "-fx-padding: 6 15;-fx-cursor: hand;");

        viewMenuBtn.setOnMouseEntered(e -> {
            if (restaurant.isOpen()) {
                viewMenuBtn.setStyle("-fx-background-color: white;" +
                        "-fx-background-radius: 15;-fx-text-fill: #2c3e50;" +
                        "-fx-font-weight: bold;-fx-padding: 6 15;-fx-cursor: hand;");
            }
        });

        viewMenuBtn.setOnMouseExited(e -> {
            viewMenuBtn.setStyle("-fx-background-color: rgba(255,255,255,0.2);" +
                    "-fx-background-radius: 15;-fx-text-fill: white;" +
                    "-fx-font-weight: bold;-fx-padding: 6 15;-fx-cursor: hand;");
        });

        viewMenuBtn.setOnAction(e -> {
            if (restaurant.isOpen()) {
                openRestaurantMenu(restaurant);
            } else {
                showAlert(Alert.AlertType.WARNING, "Restaurant Closed",
                        restaurant.getName() + " is currently closed.\n" +
                                RestaurantOperatingHours.getClosingMessage());
            }
        });

        card.getChildren().addAll(imageContainer, nameText, cityBadge, line, viewMenuBtn);

        card.setOnMouseClicked(e -> {
            if (restaurant.isOpen()) {
                openRestaurantMenu(restaurant);
            } else {
                showAlert(Alert.AlertType.WARNING, "Restaurant Closed",
                        restaurant.getName() + " is currently closed.\n" +
                                RestaurantOperatingHours.getClosingMessage());
            }
        });

        return card;
    }

    private void setDefaultImage(ImageView imageView) {
        imageView.setImage(null);
    }

    private void openRestaurantMenu(Restaurant restaurant) {
        if (!restaurant.isOpen()) {
            showAlert(Alert.AlertType.WARNING, "Restaurant Closed",
                    restaurant.getName() + " is currently closed.\n" +
                            RestaurantOperatingHours.getClosingMessage());
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/RestaurantMenus.fxml"));
            Parent root = loader.load();

            RestaurantMenusController controller = loader.getController();
            controller.setRestaurantId(restaurant.getId());
            controller.setRestaurantName(restaurant.getName());

            Stage stage = new Stage();
            stage.setTitle(restaurant.getName() + " Menu");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.show();

            Stage currentStage = (Stage) restaurantsFlowPane.getScene().getWindow();
            currentStage.close();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Cannot open menu: " + e.getMessage());
        }
    }

    private void showNoRestaurantsMessage() {
        VBox messageBox = new VBox(20);
        messageBox.setAlignment(Pos.CENTER);
        messageBox.setPrefWidth(600);
        messageBox.setPrefHeight(400);

        Text messageText = new Text("🍽️ No restaurants found");
        messageText.setFill(Color.WHITE);
        messageText.setFont(Font.font("System", FontWeight.BOLD, 24));

        String subMessage = (currentUserCity != null && !currentUserCity.isEmpty())
                ? "No restaurants available in " + currentUserCity + ". Try other cities later."
                : "Try adjusting your search criteria";
        Text subText = new Text(subMessage);
        subText.setFill(Color.LIGHTGRAY);
        subText.setFont(Font.font("System", 16));

        Button refreshBtn = new Button("Refresh");
        refreshBtn.setStyle("-fx-background-color: #8B4513;-fx-text-fill: white;" +
                "-fx-font-weight: bold;-fx-padding: 10 20;-fx-background-radius: 5;");
        refreshBtn.setOnAction(e -> refreshRestaurants());

        messageBox.getChildren().addAll(messageText, subText, refreshBtn);
        restaurantsFlowPane.getChildren().add(messageBox);
    }

    private void searchRestaurants(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            displayRestaurants(restaurantList);
            updateResultCount(restaurantList.size());
            return;
        }

        String lowerKeyword = keyword.toLowerCase().trim();

        filteredList = restaurantList.stream()
                .filter(r ->
                        r.getName().toLowerCase().contains(lowerKeyword) ||
                                (r.getCity() != null && r.getCity().toLowerCase().contains(lowerKeyword)) ||
                                (r.getAddress() != null && r.getAddress().toLowerCase().contains(lowerKeyword))
                )
                .collect(Collectors.toCollection(FXCollections::observableArrayList));

        displayRestaurants(filteredList);
        updateResultCount(filteredList.size());
    }

    @FXML
    private void search() {
        searchRestaurants(searchBox.getText());
    }

    @FXML
    private void refreshRestaurants() {
        if (UserSession.getInstance().isLoggedIn()) {
            User currentUser = UserSession.getInstance().getCurrentUser();
            User updatedUser = UserDAO.getUserById(currentUser.getUid());
            if (updatedUser != null) {
                UserSession.getInstance().setCurrentUser(updatedUser);
                userNameLabel.setText(updatedUser.getUname());
                loadProfileImageDirect(updatedUser);
                System.out.println("✅ User profile refreshed from database");
            }
        }
        loadUserCity();
        checkRestaurantStatus();
        loadRestaurants();

        if (searchBox != null && !searchBox.getText().isEmpty()) {
            searchRestaurants(searchBox.getText());
        } else {
            displayRestaurants(restaurantList);
        }

        showAlert(Alert.AlertType.INFORMATION, "Refreshed",
                "Restaurant list and profile have been updated");
    }

    @FXML
    private void logout(ActionEvent event) {
        if (statusCheckTimer != null) {
            statusCheckTimer.cancel();
        }

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setContentText("Are you sure you want to logout?");

        Optional<ButtonType> result = alert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            UserSession.getInstance().clearSession();

            try {
                ((Stage) ((Node) event.getSource()).getScene().getWindow()).close();

                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/Home.fxml"));
                Parent root = loader.load();
                Stage homeStage = new Stage();
                homeStage.setTitle("Food Delivery Service - Home");
                homeStage.setScene(new Scene(root));
                homeStage.setMaximized(true);
                homeStage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    private void updateResultCount(int count) {
        if (resultCount != null) {
            String locationText = (currentUserCity != null && !currentUserCity.isEmpty())
                    ? " in " + currentUserCity
                    : "";
            resultCount.setText("📊 Found " + count + " restaurant(s)" + locationText);
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}