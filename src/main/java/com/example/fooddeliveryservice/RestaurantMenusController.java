

package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

public class RestaurantMenusController implements Initializable {

    @FXML private FlowPane menuContainer;
    @FXML private Text restaurantTitle;
    @FXML private Text restaurantAddress;
    @FXML private Text restaurantPhone;
    @FXML private Button backButton;
    @FXML private Button viewCartButton;

    // 🆕 Cart Badge Label
    @FXML private Label cartBadge;

    private GlobalCart globalCart = GlobalCart.getInstance();
    private int restaurantId = -1;
    private String restaurantName = "";
    private String restaurantAddressText = "";
    private String restaurantPhoneText = "";
    private List<MenuItem> restaurantMenus = new ArrayList<>();
    private Runnable onBackAction;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // 🆕 Add listener to update cart badge when cart changes
        globalCart.getCartItems().addListener((javafx.collections.ListChangeListener<CartItem>) change -> {
            updateCartBadge();
        });

        updateCartBadge();
    }

    public void setRestaurantId(int id) {
        this.restaurantId = id;
        loadRestaurantInfo();
        loadMenusForRestaurant();
        displayMenus();
        maximizeWindow();
    }

    private void loadRestaurantInfo() {
        String query = "SELECT res_name, address, phone, city, rlat, rlng FROM restaurant_list WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, restaurantId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                this.restaurantName = rs.getString("res_name");
                this.restaurantAddressText = rs.getString("address");
                this.restaurantPhoneText = rs.getString("phone");

                if (restaurantTitle != null) {
                    restaurantTitle.setText(getRestaurantEmoji() + " " + restaurantName + " MENU");
                }

                if (restaurantAddress != null) {
                    String address = restaurantAddressText != null ? restaurantAddressText : "Address not available";
                    if (address.length() > 50) {
                        address = address.substring(0, 47) + "...";
                    }
                    restaurantAddress.setText("📍 " + address);
                }

                if (restaurantPhone != null) {
                    String phone = restaurantPhoneText != null ? restaurantPhoneText : "Phone not available";
                    restaurantPhone.setText("📞 " + phone);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            if (restaurantAddress != null) restaurantAddress.setText("📍 Address not available");
            if (restaurantPhone != null) restaurantPhone.setText("📞 Phone not available");
        }
    }

    public void setRestaurantName(String name) {
        this.restaurantName = name;
        if (restaurantTitle != null) {
            restaurantTitle.setText(getRestaurantEmoji() + " " + name + " MENU");
        }
    }

    private String getRestaurantEmoji() {
        switch (restaurantId) {
            case 1: return "🍗";
            case 2: return "🍜";
            case 3: return "🍛";
            default: return "🍽️";
        }
    }

    private void loadMenusForRestaurant() {
        if (restaurantId == -1) {
            showNoItemsMessage("Please select a restaurant first");
            return;
        }

        restaurantMenus.clear();

        String query = "SELECT a.*, r.res_name as restaurant_name, r.rlat, r.rlng " +
                "FROM addmenu a " +
                "LEFT JOIN restaurant_list r ON a.restaurant_id = r.id " +
                "WHERE a.restaurant_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, restaurantId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                MenuItem menu = new MenuItem(
                        rs.getInt("did"),
                        restaurantId,
                        rs.getString("restaurant_name"),
                        rs.getString("dname"),
                        rs.getDouble("dprice"),
                        rs.getString("dtype"),
                        rs.getString("dphoto"),
                        rs.getDouble("rlat"),
                        rs.getDouble("rlng")
                );
                restaurantMenus.add(menu);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showNoItemsMessage("Error loading menus: " + e.getMessage());
        }
    }

    private void displayMenus() {
        menuContainer.getChildren().clear();

        if (restaurantMenus.isEmpty()) {
            showNoItemsMessage("No menu items available for this restaurant");
            return;
        }

        for (MenuItem menu : restaurantMenus) {
            VBox card = createMenuItemCard(menu);
            menuContainer.getChildren().add(card);
        }
    }

    private VBox createMenuItemCard(MenuItem menu) {
        VBox card = new VBox(10);
        card.setPrefWidth(220);
        card.setPrefHeight(350);
        card.setStyle("-fx-background-color: #7d413e; -fx-background-radius: 10; -fx-padding: 15; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.3), 5, 0, 0, 2);");
        card.setAlignment(Pos.TOP_CENTER);

        Text restaurantText = new Text(menu.getRestaurantName() != null ? menu.getRestaurantName() : "");
        restaurantText.setFill(Color.GOLD);
        restaurantText.setFont(Font.font("System", FontWeight.BOLD, 12));

        Text nameText = new Text(menu.getName() != null ? menu.getName() : "");
        nameText.setFill(Color.WHITE);
        nameText.setFont(Font.font("System", FontWeight.BOLD, 18));
        nameText.setWrappingWidth(190);

        ImageView imageView = new ImageView();
        imageView.setFitHeight(120);
        imageView.setFitWidth(180);
        imageView.setPreserveRatio(true);

        String imagePath = menu.getPhotoPath();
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

        Text priceText = new Text("Price: " + (int)menu.getPrice() + " Ks");
        priceText.setFill(Color.GOLD);
        priceText.setFont(Font.font("System", FontWeight.BOLD, 16));

        Text typeText = new Text("(" + (menu.getDishType() != null ? menu.getDishType() : "") + ")");
        typeText.setFill(Color.LIGHTGREEN);
        typeText.setFont(Font.font("System", FontWeight.BOLD, 12));

        Spinner<Integer> quantitySpinner = new Spinner<>();
        quantitySpinner.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 100, 1));
        quantitySpinner.setPrefWidth(80);
        quantitySpinner.setStyle("-fx-background-color: white;");

        HBox qtyBox = new HBox(5);
        qtyBox.setAlignment(Pos.CENTER);
        Text qtyLabel = new Text("Qty:");
        qtyLabel.setFill(Color.WHITE);
        qtyLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
        qtyBox.getChildren().addAll(qtyLabel, quantitySpinner);

        Button addToCartButton = new Button("Add to Cart");
        addToCartButton.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 5; -fx-cursor: hand; -fx-padding: 5 15 5 15;");


        addToCartButton.setOnAction(e -> {
            int qty = quantitySpinner.getValue();
            CartItem newItem = new CartItem(menu, qty);
            globalCart.addItem(newItem);

            // 🆕 Show confirmation message without opening cart
            showTemporaryMessage("✅ Added to cart: " + menu.getName() + " x" + qty);

            // Update cart badge
            updateCartBadge();
        });

        card.getChildren().addAll(restaurantText, nameText, imageView, priceText, typeText, qtyBox, addToCartButton);
        return card;
    }

    // 🆕 Show temporary message (Toast)
//    private void showTemporaryMessage(String message) {
//        // Create a temporary label
//        Label tempLabel = new Label(message);
//        tempLabel.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 20;");
//        tempLabel.setOpacity(1.0);
//
//        // Add to scene
//        if (menuContainer.getScene() != null) {
//            StackPane rootPane = (StackPane) menuContainer.getScene().getRoot();
//            StackPane.setAlignment(tempLabel, Pos.TOP_CENTER);
//            rootPane.getChildren().add(tempLabel);
//
//            // Animate and remove after 1.5 seconds
//            javafx.animation.Timeline timeline = new javafx.animation.Timeline(
//                    new javafx.animation.KeyFrame(javafx.util.Duration.seconds(1.5), e -> {
//                        rootPane.getChildren().remove(tempLabel);
//                    })
//            );
//            timeline.play();
//        }
//    }

    // 🆕 Show temporary message (Toast) - FIXED
    private void showTemporaryMessage(String message) {
        // Create a temporary label
        Label tempLabel = new Label(message);
        tempLabel.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-weight: bold; -fx-padding: 8 15; -fx-background-radius: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 5, 0, 0, 2);");
        tempLabel.setOpacity(1.0);

        // ✅ Get the root node safely
        if (menuContainer.getScene() != null) {
            // Get the root pane (could be AnchorPane, StackPane, etc.)
            Parent root = menuContainer.getScene().getRoot();

            // Create a StackPane overlay for the message
            StackPane overlay = new StackPane();
            overlay.setAlignment(Pos.TOP_CENTER);
            overlay.getChildren().add(tempLabel);

            // Add to root
            if (root instanceof StackPane) {
                ((StackPane) root).getChildren().add(overlay);
            } else if (root instanceof AnchorPane) {
                ((AnchorPane) root).getChildren().add(overlay);
                // Set constraints
                AnchorPane.setTopAnchor(overlay, 80.0);
                AnchorPane.setLeftAnchor(overlay, 0.0);
                AnchorPane.setRightAnchor(overlay, 0.0);
            } else if (root instanceof Pane) {
                ((Pane) root).getChildren().add(overlay);
            }

            // Animate and remove after 1.5 seconds
            javafx.animation.Timeline timeline = new javafx.animation.Timeline(
                    new javafx.animation.KeyFrame(javafx.util.Duration.seconds(1.5), e -> {
                        ((Pane) root).getChildren().remove(overlay);
                    })
            );
            timeline.play();
        }
    }

    // 🆕 Update cart badge
    private void updateCartBadge() {
        if (cartBadge != null) {
            int itemCount = globalCart.getCartItems().size();
            if (itemCount > 0) {
                cartBadge.setText(String.valueOf(itemCount));
                cartBadge.setVisible(true);
                cartBadge.setManaged(true);
            } else {
                cartBadge.setVisible(false);
                cartBadge.setManaged(false);
            }
        }
    }

    private void showCartWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Cart.fxml"));
            Parent root = loader.load();
            CartController cartController = loader.getController();
            cartController.setCartItems(globalCart.getCartItems());

            Stage cartStage = new Stage();
            cartStage.setTitle("Shopping Cart");
            cartStage.setScene(new Scene(root));
            cartStage.setMaximized(true);
            cartStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot open cart: " + e.getMessage());
        }
    }

    private void setDefaultImage(ImageView imageView) {
        try {
            Image defaultImage = new Image(getClass().getResourceAsStream("/img/default-food.png"));
            imageView.setImage(defaultImage);
        } catch (Exception e) {
            imageView.setStyle("-fx-background-color: #cccccc; -fx-background-radius: 5;");
        }
    }

    private void showNoItemsMessage(String message) {
        VBox messageBox = new VBox(10);
        messageBox.setPrefWidth(600);
        messageBox.setPrefHeight(400);
        messageBox.setAlignment(Pos.CENTER);
        Text msgText = new Text(message);
        msgText.setFill(Color.WHITE);
        msgText.setFont(Font.font("System", FontWeight.BOLD, 20));
        messageBox.getChildren().add(msgText);
        menuContainer.getChildren().add(messageBox);
    }

    private void maximizeWindow() {
        try {
            if (menuContainer != null && menuContainer.getScene() != null) {
                Stage stage = (Stage) menuContainer.getScene().getWindow();
                stage.setMaximized(true);
            }
        } catch (Exception e) {
            System.err.println("Could not maximize window: " + e.getMessage());
        }
    }

    @FXML
    private void handleBackButton() {
        if (onBackAction != null) {
            onBackAction.run();
        } else {
            goBackToRestaurants();
        }
    }

    public void setOnBackAction(Runnable action) {
        this.onBackAction = action;
    }

    private void goBackToRestaurants() {
        try {
            Stage currentStage = (Stage) backButton.getScene().getWindow();
            currentStage.close();

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/Restaurants.fxml"));
            Parent root = loader.load();

            Stage newStage = new Stage();
            newStage.setTitle("Food Delivery Service - Restaurant Menu");
            newStage.setScene(new Scene(root));
            newStage.setMaximized(true);
            newStage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot go back: " + e.getMessage());
        }
    }

    @FXML
    private void handleViewCart() {
        showCartWindow();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}