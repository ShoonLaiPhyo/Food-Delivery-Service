package com.example.fooddeliveryservice;

import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.paint.Color;
import javafx.stage.Modality;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import javafx.stage.Window;
import netscape.javascript.JSObject;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.stream.Collectors;

public class CartController implements Initializable {


    @FXML
    private TextArea distanceDisplayArea;

    @FXML
    private TableView<CartItem> cartTableView;
    @FXML
    private TableColumn<CartItem, String> imageColumn;
    @FXML
    private TableColumn<CartItem, String> nameColumn;
    @FXML
    private TableColumn<CartItem, Number> quantityColumn;
    @FXML
    private TableColumn<CartItem, Number> priceColumn;
    @FXML
    private TableColumn<CartItem, Number> totalColumn;
    @FXML
    private TableColumn<CartItem, Void> actionColumn;
    @FXML
    private Label totalLabel;
    @FXML
    private Button continueBtn;
    @FXML
    private Button checkoutBtn;
    @FXML
    private VBox deliverySection;
    @FXML
    private TextField addressField;
    @FXML
    private TextField phoneField;
    @FXML
    private Button submitAddressBtn;
    @FXML
    private Button mapBtn;


    @FXML
    private Label deliveryFeeLabel;


    /**
     * Set delivery address from rejected order
     */
    public void setDeliveryAddress(String address) {
        if (addressField != null && address != null && !address.isEmpty()) {
            addressField.setText(address);
            System.out.println("✅ Delivery address set: " + address);
        }
    }

    /**
     * Set delivery phone from rejected order
     */
    public void setDeliveryPhone(String phone) {
        if (phoneField != null && phone != null && !phone.isEmpty()) {
            phoneField.setText(phone);
            System.out.println("✅ Delivery phone set: " + phone);
        }
    }

    /**
     * Set delivery coordinates from rejected order (optional)
     */
    public void setDeliveryCoordinates(double lat, double lng) {
        this.userLat = lat;
        this.userLng = lng;
        System.out.println("✅ Delivery coordinates set: " + lat + ", " + lng);
    }


    @FXML
    void LogOut(MouseEvent event) throws IOException {
        try {
            // Clear user session
            UserSession.getInstance().clearSession();
            System.out.println("✅ User session cleared");

            // Load home.fxml first
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/home.fxml"));
            Parent root = loader.load();

            // Create new stage for home
            Stage homeStage = new Stage();
            homeStage.setTitle("Food Delivery Service - Home");
            homeStage.setScene(new Scene(root));
            homeStage.setMaximized(true);
            homeStage.show();

            // Close ALL open windows (including CartController and all others)
            // Small delay to ensure home stage is shown first
            Platform.runLater(() -> {
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }

                // Get all open windows and close them
                java.util.List<Stage> stagesToClose = new java.util.ArrayList<>();
                for (Window window : Stage.getWindows()) {
                    if (window instanceof Stage && window != homeStage) {
                        stagesToClose.add((Stage) window);
                    }
                }

                // Close all other stages
                for (Stage stage : stagesToClose) {
                    if (stage.isShowing()) {
                        stage.close();
                        System.out.println("Closed window: " + (stage.getTitle() != null ? stage.getTitle() : "Untitled"));
                    }
                }
            });

            System.out.println("✅ Logged out successfully, all windows closed, home opened in full screen");

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to logout: " + e.getMessage());
        }
    }

    private double deliveryFee = 0;

    public static class DeliveryFeeCalculator {

        public static double calculateDeliveryFee(double distanceKm) {
            double baseFee = 2000; // Base fee in Ks

            if (distanceKm <= 1.0) {
                return baseFee;
            } else if (distanceKm <= 2.0) {
                return baseFee + 500;
            } else if (distanceKm <= 3.0) {
                return baseFee + 1000;
            } else if (distanceKm <= 5.0) {
                return baseFee + 1500;
            } else if (distanceKm <= 7.0) {
                return baseFee + 2000;
            } else if (distanceKm <= 10.0) {
                return baseFee + 2500;
            } else {
                // For distances beyond 10 km, add 500 Ks per km
                return baseFee + 2500 + ((distanceKm - 10) * 500);
            }
        }
    }

    @FXML
    void MapClick(MouseEvent event) {
        try {
            Stage mapStage = new Stage();
            mapStage.setTitle("Select Your Location on Map");

            Label resultLabel = new Label();
            WebView webView = new WebView();
            WebEngine engine = webView.getEngine();

            double shopLat = 21.986;
            double shopLng = 96.084;

            if (cartItems != null && !cartItems.isEmpty()) {
                CartItem firstItem = cartItems.get(0);
                shopLat = firstItem.getRestaurantLat();
                shopLng = firstItem.getRestaurantLng();
            }

            // Load the map HTML
            engine.loadContent(createMapHtml(shopLat, shopLng));

            // Set up the bridge when page is loaded
            engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
                if (newState == Worker.State.SUCCEEDED) {
                    JSObject window = (JSObject) engine.executeScript("window");
                    MapConnector connector = new MapConnector(this, mapStage);
                    window.setMember("app", connector);
                }
            });

            VBox root = new VBox(10, resultLabel, webView);
            root.setPadding(new Insets(10));

            Scene scene = new Scene(root, 900, 650);
            mapStage.setScene(scene);
            mapStage.show();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to open map: " + e.getMessage());
        }
    }


    public class MapConnector {
        private CartController controller;
        private Stage mapStage;

        public MapConnector(CartController controller, Stage mapStage) {
            this.controller = controller;
            this.mapStage = mapStage;
            System.out.println("MapConnector created");
        }

        public void onLocationSelected(double lat, double lng, String address) {
            Platform.runLater(() -> {
                try {
                    if (controller.addressField == null) {
                        System.err.println("addressField is null!");
                        return;
                    }

                    // Clean up address
                    String cleanAddress = address.replaceAll(",+", ",")
                            .replaceAll("^,|,$", "")
                            .trim();

                    controller.addressField.setText(cleanAddress);
                    System.out.println("✅ addressField updated with: " + cleanAddress);

                    // Save coordinates
                    controller.userLat = lat;
                    controller.userLng = lng;

                    // Optional: Show success message
                    controller.showAlert("Location Selected",
                            "Address: " + cleanAddress + "\n\n" +
                                    "Distance: " + DistanceCalculator.formatDistance(
                                    DistanceCalculator.calculateDistance(
                                            lat, lng,
                                            controller.cartItems.get(0).getRestaurantLat(),
                                            controller.cartItems.get(0).getRestaurantLng()
                                    )
                            ));

                    if (mapStage != null) {
                        mapStage.close();
                    }

                } catch (Exception e) {
                    e.printStackTrace();
                    controller.showAlert("Error", "Failed to update address: " + e.getMessage());
                }
            });
        }
    }


    private String createMapHtml(double sLat, double sLng) {
        return """
                <html>
                <head>
                  <link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
                  <script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
                  <style>
                    body { margin: 0; padding: 0; }
                    #map { height: 100vh; width: 100%%; }
                    .distance-label {
                        background: white;
                        padding: 5px 10px;
                        border: 2px solid #27ae60;
                        border-radius: 20px;
                        font-weight: bold;
                        text-align: center;
                        box-shadow: 0 2px 5px rgba(0,0,0,0.2);
                    }
                    .loading {
                        position: absolute;
                        top: 10px;
                        left: 50%%;
                        transform: translateX(-50%%);
                        background: white;
                        padding: 5px 15px;
                        border-radius: 20px;
                        z-index: 1000;
                        display: none;
                    }
                  </style>
                </head>
                <body>
                <div id="map"></div>
                <div class="loading" id="loading">📍 Getting address...</div>
                
                <script>
                  var shop = [%f, %f];
                  var map = L.map('map').setView(shop, 14);
                  L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
                      attribution: '© OpenStreetMap'
                  }).addTo(map);
                
                  // Shop marker
                  L.marker(shop).addTo(map)
                      .bindPopup("🏪 Shop Location")
                      .openPopup();
                
                  var customerMarker, line, distanceLabel;
                
                  // Function to get address from coordinates using multiple methods
                  async function getShortAddress(lat, lng) {
                      // Method 1: OpenStreetMap Nominatim
                      try {
                          const response = await fetch(
                              'https://nominatim.openstreetmap.org/reverse?' +
                              'lat=' + lat + '&lon=' + lng +
                              '&format=json&addressdetails=1&accept-language=en',
                              {
                                  headers: {
                                      'User-Agent': 'FoodDeliveryApp/1.0'
                                  }
                              }
                          );
                
                          if (!response.ok) {
                              throw new Error('Nominatim failed');
                          }
                
                          const data = await response.json();
                
                          // Build short address
                          if (data.display_name) {
                              let parts = data.display_name.split(',');
                              // Return first 3-4 parts
                              return parts.slice(0, 4).join(',').trim();
                          }
                
                      } catch (error) {
                          console.log('Nominatim error:', error);
                      }
                
                      // Method 2: Simple coordinates
                      return `Location at ${lat.toFixed(4)}, ${lng.toFixed(4)}`;
                  }
                
                  // Function to draw distance and send to Java
                  async function drawDistance(lat, lng) {
                      console.log('drawDistance called with:', lat, lng);
                
                      // Show loading
                      document.getElementById('loading').style.display = 'block';
                
                      // Remove existing markers
                      if(customerMarker) map.removeLayer(customerMarker);
                      if(line) map.removeLayer(line);
                      if(distanceLabel) map.removeLayer(distanceLabel);
                
                      // Add customer marker
                      customerMarker = L.marker([lat,lng]).addTo(map)
                          .bindPopup("📍 Your Location")
                          .openPopup();
                
                      // Draw line
                      line = L.polyline([shop, [lat,lng]], {
                          color: '#27ae60',
                          weight: 3,
                          opacity: 0.7
                      }).addTo(map);
                
                      // Calculate midpoint
                      var midLat = (shop[0] + lat) / 2;
                      var midLng = (shop[1] + lng) / 2;
                
                      // Calculate distance
                      var R = 6371;
                      function toRad(x){ return x * Math.PI / 180; }
                      var dLat = toRad(lat - shop[0]);
                      var dLng = toRad(lng - shop[1]);
                      var a = Math.sin(dLat/2) ** 2 +
                              Math.cos(toRad(shop[0])) * Math.cos(toRad(lat)) *
                              Math.sin(dLng/2) ** 2;
                      var c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
                      var distance = R * c;
                
                      // Add distance label
                      distanceLabel = L.marker([midLat, midLng], {
                          icon: L.divIcon({
                              className: 'distance-label',
                              html: '<b>' + distance.toFixed(2) + ' km</b>',
                              iconSize: [80, 30]
                          })
                      }).addTo(map);
                
                      // Get address
                      var shortAddress = await getShortAddress(lat, lng);
                      console.log('Got address:', shortAddress);
                
                      // Hide loading
                      document.getElementById('loading').style.display = 'none';
                
                      // Send to Java
                      if (window.app) {
                          console.log('Calling Java with address:', shortAddress);
                          window.app.onLocationSelected(lat, lng, shortAddress);
                      } else {
                          console.error('window.app is not set!');
                      }
                  }
                
                  // Map click event
                  map.on('click', function(e){
                      console.log('Map clicked at:', e.latlng);
                      drawDistance(e.latlng.lat, e.latlng.lng);
                  });
                
                  console.log('Map loaded successfully');
                </script>
                </body>
                </html>
                """.formatted(sLat, sLng);
    }


    private ObservableList<CartItem> cartItems;
    private Runnable onContinueShopping;
    private Runnable onCheckout;


    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        setupTableColumns();
        setupButtons();
        setupDeliverySection();


    }


    private void setupTableColumns() {
        // 1. Product Image Column
        imageColumn.setCellValueFactory(new PropertyValueFactory<>("imagePath"));
        imageColumn.setCellFactory(col -> new TableCell<CartItem, String>() {
            private final ImageView imageView = new ImageView();

            @Override
            protected void updateItem(String imagePath, boolean empty) {
                super.updateItem(imagePath, empty);

                if (empty || imagePath == null || imagePath.isEmpty()) {
                    setGraphic(null);
                } else {
                    imageView.setFitHeight(60);
                    imageView.setFitWidth(60);
                    imageView.setPreserveRatio(true);

                    try {
                        File file = new File(imagePath);
                        if (file.exists()) {
                            Image image = new Image(file.toURI().toString());
                            imageView.setImage(image);
                        } else {
                            setDefaultImage(imageView);
                        }
                    } catch (Exception e) {
                        setDefaultImage(imageView);
                    }

                    setGraphic(imageView);
                    setAlignment(Pos.CENTER);
                }
            }

            private void setDefaultImage(ImageView imgView) {
                try {
                    Image defaultImg = new Image(getClass().getResourceAsStream("/img/default-food.png"));
                    if (defaultImg != null) {
                        imgView.setImage(defaultImg);
                    } else {
                        imgView.setStyle("-fx-background-color: #cccccc; -fx-background-radius: 5;");
                        imgView.setFitHeight(60);
                        imgView.setFitWidth(60);
                    }
                } catch (Exception e) {
                    imgView.setStyle("-fx-background-color: #cccccc; -fx-background-radius: 5;");
                    imgView.setFitHeight(60);
                    imgView.setFitWidth(60);
                }
            }
        });

        // 2. Name Column - Show item name and restaurant
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        nameColumn.setCellFactory(col -> new TableCell<CartItem, String>() {
            @Override
            protected void updateItem(String name, boolean empty) {
                super.updateItem(name, empty);
                if (empty || name == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    CartItem item = getTableView().getItems().get(getIndex());

                    VBox vbox = new VBox(5);
                    vbox.setAlignment(Pos.CENTER_LEFT);

                    Label itemNameLabel = new Label(name);
                    itemNameLabel.setFont(Font.font("System", FontWeight.BOLD, 14));

                    Label restaurantLabel = new Label("🏪 " + item.getRestaurantName());
                    restaurantLabel.setFont(Font.font("System", 12));
                    restaurantLabel.setStyle("-fx-text-fill: #666666;");

                    vbox.getChildren().addAll(itemNameLabel, restaurantLabel);
                    setGraphic(vbox);
                    setText(null);
                }
            }
        });
        nameColumn.setPrefWidth(200);

        // 3. Quantity Column
        quantityColumn.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        quantityColumn.setCellFactory(col -> new TableCell<CartItem, Number>() {
            @Override
            protected void updateItem(Number quantity, boolean empty) {
                super.updateItem(quantity, empty);
                if (empty || quantity == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(String.valueOf(quantity.intValue()));
                    setAlignment(Pos.CENTER);
                    setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
                }
            }
        });
        quantityColumn.setPrefWidth(80);

        // 4. Price Column
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        priceColumn.setCellFactory(col -> new TableCell<CartItem, Number>() {
            @Override
            protected void updateItem(Number price, boolean empty) {
                super.updateItem(price, empty);
                if (empty || price == null) {
                    setText(null);
                } else {
                    setText(String.format("%,d Ks", price.intValue()));
                    setAlignment(Pos.CENTER_RIGHT);
                    setStyle("-fx-font-weight: bold;");
                }
            }
        });
        priceColumn.setPrefWidth(100);

        // 5. Total Column
        totalColumn.setCellValueFactory(new PropertyValueFactory<>("total"));
        totalColumn.setCellFactory(col -> new TableCell<CartItem, Number>() {
            @Override
            protected void updateItem(Number total, boolean empty) {
                super.updateItem(total, empty);
                if (empty || total == null) {
                    setText(null);
                } else {
                    setText(String.format("%,d Ks", total.intValue()));
                    setAlignment(Pos.CENTER_RIGHT);
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #4CAF50;");
                }
            }
        });
        totalColumn.setPrefWidth(100);

        // 6. Action Column (Remove button)
        actionColumn.setCellFactory(col -> new TableCell<CartItem, Void>() {
            private final Button removeBtn = new Button("Remove");

            {
                removeBtn.setStyle(
                        "-fx-background-color: #ff4444; " +
                                "-fx-text-fill: white; " +
                                "-fx-font-weight: bold; " +
                                "-fx-cursor: hand; " +
                                "-fx-background-radius: 5; " +
                                "-fx-padding: 5 10;"
                );

                removeBtn.setOnAction(e -> {
                    CartItem item = getTableView().getItems().get(getIndex());
                    cartItems.remove(item);
                    updateTotalLabel();

                    if (cartItems.isEmpty()) {
                        showAlert("Cart Empty", "Your cart is now empty.");
                    }
                });

                removeBtn.setOnMouseEntered(e ->
                        removeBtn.setStyle(
                                "-fx-background-color: #cc0000; " +
                                        "-fx-text-fill: white; " +
                                        "-fx-font-weight: bold; " +
                                        "-fx-cursor: hand; " +
                                        "-fx-background-radius: 5; " +
                                        "-fx-padding: 5 10;"
                        )
                );

                removeBtn.setOnMouseExited(e ->
                        removeBtn.setStyle(
                                "-fx-background-color: #ff4444; " +
                                        "-fx-text-fill: white; " +
                                        "-fx-font-weight: bold; " +
                                        "-fx-cursor: hand; " +
                                        "-fx-background-radius: 5; " +
                                        "-fx-padding: 5 10;"
                        )
                );
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(removeBtn);
                    setAlignment(Pos.CENTER);
                }
            }
        });
        actionColumn.setPrefWidth(100);
    }

    private void setupDeliverySection() {
        if (deliverySection != null) {
            // Delivery section styling
            deliverySection.setStyle(
                    "-fx-background-color: #f8f9fa; " +
                            "-fx-border-color: #dee2e6; " +
                            "-fx-border-radius: 10; " +
                            "-fx-background-radius: 10; " +
                            "-fx-padding: 15;"
            );

            if (addressField != null) {
                addressField.setPromptText("Enter Street and City");
                addressField.setTooltip(new Tooltip("Please enter your complete delivery address"));
            }

            if (phoneField != null) {
                phoneField.setPromptText("Enter phone number (e.g., 09xxxxxxxxx)");
                phoneField.setTooltip(new Tooltip("We need your phone number for delivery updates"));
            }

            if (submitAddressBtn != null) {
                submitAddressBtn.setOnAction(e -> {
                    try {
                        handleSubmitDeliveryInfo();  // ဒီ method က payment summary window ကိုဖွင့်မယ်
                    } catch (Exception ex) {
                        ex.printStackTrace();
                        showAlert("Error", ex.getMessage());
                    }
                });
            }
        }
    }


    double userLat = 0.0;
    double userLng = 0.0;


    private void handleSubmitDeliveryInfo() throws Exception {
        if (addressField == null || phoneField == null) return;

        String address = addressField.getText().trim();
        String phone = phoneField.getText().trim();

        // Validation
        if (address.isEmpty()) {
            showAlert("Missing Information", "Please enter your delivery address.");
            addressField.requestFocus();
            return;
        }

        if (phone.isEmpty()) {
            showAlert("Missing Information", "Please enter your phone number.");
            phoneField.requestFocus();
            return;
        }

        if (!phone.matches("^(09|\\+959)\\d{7,9}$")) {
            showAlert("Invalid Phone Number",
                    "Please enter a valid Myanmar phone number (e.g., 09123456789)");
            phoneField.requestFocus();
            return;
        }

        // Check if user has selected location via map
        if (userLat == 0.0 && userLng == 0.0) {
            // Try to geocode the address
            try {
                double[] coords = GeocodingUtil.getLatLng(address);
                if (coords != null) {
                    // Successfully got coordinates from address
                    userLat = coords[0];
                    userLng = coords[1];

                    // Show success message with distance
                    CartItem firstItem = cartItems.get(0);
                    double distance = DistanceCalculator.calculateDistance(
                            userLat, userLng,
                            firstItem.getRestaurantLat(),
                            firstItem.getRestaurantLng()
                    );

                    Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
                    confirmAlert.setTitle("Address Located");
                    confirmAlert.setHeaderText("We found your location!");
                    confirmAlert.setContentText(
                            "Address: " + address + "\n" +
                                    "Distance to restaurant: " + DistanceCalculator.formatDistance(distance) + "\n\n" +
                                    "Would you like to proceed with this address?"
                    );

                    ButtonType proceedBtn = new ButtonType("Proceed");
                    ButtonType openMapBtn = new ButtonType("Open Map to Verify");
                    ButtonType cancelBtn = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

                    confirmAlert.getButtonTypes().setAll(proceedBtn, openMapBtn, cancelBtn);

                    confirmAlert.showAndWait().ifPresent(response -> {
                        if (response == proceedBtn) {
                            try {
                                showPaymentSummaryWindow(address, phone);
                            } catch (Exception e) {
                                e.printStackTrace();
                                showAlert("Error", e.getMessage());
                            }
                        } else if (response == openMapBtn) {
                            MapClick(null); // Open map for verification
                        }
                    });
                } else {
                    // Geocoding failed - offer to open map
                    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
                    alert.setTitle("Location Not Found");
                    alert.setHeaderText("Could not find your address automatically");
                    alert.setContentText("Would you like to open map to select your exact location?");

                    ButtonType mapButton = new ButtonType("Open Map");
                    ButtonType cancelButton = new ButtonType("Cancel", ButtonBar.ButtonData.CANCEL_CLOSE);

                    alert.getButtonTypes().setAll(mapButton, cancelButton);

                    alert.showAndWait().ifPresent(response -> {
                        if (response == mapButton) {
                            MapClick(null);
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Could not find location: " + e.getMessage() + "\n\nPlease open map to select location manually.");
                MapClick(null);
            }
        } else {
            // User already selected location via map
            showPaymentSummaryWindow(address, phone);
        }
    }

    private void showPaymentSummaryWindow(String address, String phone) {
        try {

            if (cartItems == null || cartItems.isEmpty()) {
                showAlert("Empty Cart", "No items in cart");
                return;
            }

            Set<String> uniqueRestaurants = new HashSet<>();
            double maxDistance = 0;

            for (CartItem item : cartItems) {
                String restaurantName = item.getRestaurantName();

                if (!uniqueRestaurants.contains(restaurantName)) {
                    uniqueRestaurants.add(restaurantName);

                    double distance = DistanceCalculator.calculateDistance(
                            userLat, userLng,
                            item.getRestaurantLat(),
                            item.getRestaurantLng()
                    );

                    if (distance > maxDistance) {
                        maxDistance = distance;
                    }
                }
            }

            double subtotal = cartItems.stream().mapToDouble(CartItem::getTotal).sum();
            double deliveryFee = DeliveryFeeCalculator.calculateDeliveryFee(maxDistance);
            double total = subtotal + deliveryFee;
            this.deliveryFee = deliveryFee;


            Stage paymentStage = new Stage();
            paymentStage.setTitle("Payment Summary");
            paymentStage.initModality(Modality.APPLICATION_MODAL);

            // Main container
            VBox mainContainer = new VBox(20);
            mainContainer.setStyle("-fx-background-color: #f8f9fa; -fx-padding: 25;");
            mainContainer.setAlignment(Pos.TOP_CENTER);
            mainContainer.setPrefWidth(550);
            mainContainer.setPrefHeight(500);

            // Title
            Label titleLabel = new Label("🧾 PAYMENT SUMMARY");
            titleLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
            titleLabel.setTextFill(Color.web("#2c3e50"));

            // Delivery Info Card
            VBox infoCard = new VBox(10);
            infoCard.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);");

            Label addressLabel = new Label("📍 " + address);
            addressLabel.setWrapText(true);
            addressLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));

            Label phoneLabel = new Label("📞 " + phone);
            phoneLabel.setFont(Font.font("System", FontWeight.NORMAL, 14));

            infoCard.getChildren().addAll(addressLabel, phoneLabel);

            // ✅ Order Items Card (Item Name and Price တစ်ခုချင်းစီ)
            VBox itemsCard = new VBox(10);
            itemsCard.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);");

            Label itemsTitleLabel = new Label("🛒 ORDER ITEMS");
            itemsTitleLabel.setFont(Font.font("System", FontWeight.BOLD, 14));
            itemsTitleLabel.setTextFill(Color.web("#2c3e50"));


            VBox itemsListBox = new VBox(8);
            itemsListBox.setPadding(new Insets(5, 0, 5, 0));

            for (CartItem item : cartItems) {
                HBox itemRow = new HBox(10);
                itemRow.setAlignment(Pos.CENTER_LEFT);
                itemRow.setStyle("-fx-padding: 5 0;");

                Label nameLabel = new Label("• " + item.getName() + " x" + item.getQuantity());
                nameLabel.setFont(Font.font("System", FontWeight.NORMAL, 13));
                nameLabel.setStyle("-fx-text-fill: #34495e;");
                nameLabel.setPrefWidth(250);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.ALWAYS);

                Label priceLabel = new Label(String.format("%,d Ks", (int) item.getTotal()));
                priceLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
                priceLabel.setStyle("-fx-text-fill: #27ae60;");

                itemRow.getChildren().addAll(nameLabel, spacer, priceLabel);
                itemsListBox.getChildren().add(itemRow);
            }

            itemsCard.getChildren().addAll(itemsTitleLabel, new Separator(), itemsListBox);

            // Payment Details Card
            VBox paymentCard = new VBox(10);
            paymentCard.setStyle("-fx-background-color: white; -fx-padding: 15; -fx-background-radius: 10; -fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.1), 10, 0, 0, 2);");

            GridPane paymentGrid = new GridPane();
            paymentGrid.setHgap(20);
            paymentGrid.setVgap(10);
            paymentGrid.setAlignment(Pos.CENTER);

            // Add rows
            paymentGrid.add(new Label("Subtotal:"), 0, 0);
            paymentGrid.add(new Label(String.format("%,d Ks", (int) subtotal)), 1, 0);

            paymentGrid.add(new Label("Delivery Fee:"), 0, 1);
            paymentGrid.add(new Label(String.format("%,d Ks", (int) deliveryFee)), 1, 1);

            paymentGrid.add(new Label("Distance:"), 0, 2);
            paymentGrid.add(new Label(DistanceCalculator.formatDistance(maxDistance)), 1, 2);

            Separator separator = new Separator();
            separator.setStyle("-fx-background-color: #cccccc;");

            Label totalLabel = new Label(String.format("TOTAL: %,d Ks", (int) total));
            totalLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
            totalLabel.setTextFill(Color.web("#27ae60"));

            paymentCard.getChildren().addAll(paymentGrid, separator, totalLabel);

            // Buttons
            HBox buttonBox = new HBox(15);
            buttonBox.setAlignment(Pos.CENTER);

            Button closeBtn = new Button("Close");
            closeBtn.setStyle(
                    "-fx-background-color: #95a5a6; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-background-radius: 5; " +
                            "-fx-padding: 10 30;"
            );
            closeBtn.setOnAction(e -> paymentStage.close());

            Button checkoutBtn = new Button("Proceed to Pay");
            checkoutBtn.setStyle(
                    "-fx-background-color: #27ae60; " +
                            "-fx-text-fill: white; " +
                            "-fx-font-weight: bold; " +
                            "-fx-background-radius: 5; " +
                            "-fx-padding: 10 30;"
            );
            checkoutBtn.setOnAction(e -> {
                paymentStage.close();
                proceedToCheckout();
            });

            buttonBox.getChildren().addAll(closeBtn, checkoutBtn);

            // Add everything to main container
            mainContainer.getChildren().addAll(titleLabel, infoCard, itemsCard, paymentCard, buttonBox);

            Scene scene = new Scene(mainContainer);
            paymentStage.setScene(scene);
            paymentStage.showAndWait();

        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Failed to show payment summary: " + e.getMessage());
        }
    }

    private void setupButtons() {
        // Continue Shopping Button
        continueBtn.setOnAction(e -> {
            if (onContinueShopping != null) {
                onContinueShopping.run();
            }
            closeWindow();
        });
        checkoutBtn.setVisible(false);
    }

    @FXML
    private void proceedToCheckout() {
        Platform.runLater(() -> {
            try {
                String address = addressField != null ? addressField.getText() : "";
                String phone = phoneField != null ? phoneField.getText() : "";

                // Validation
                if (address.isEmpty()) {
                    showAlert("Error", "Please enter delivery address");
                    return;
                }
                if (phone.isEmpty()) {
                    showAlert("Error", "Please enter phone number");
                    return;
                }
                if (cartItems.isEmpty()) {
                    showAlert("Error", "Your cart is empty");
                    return;
                }

                // Calculate totals
                String combinedItemNames = cartItems.stream()
                        .map(item -> item.getName() + " x" + item.getQuantity())
                        .collect(Collectors.joining(", "));

                double subtotal = cartItems.stream()
                        .mapToDouble(CartItem::getTotal)
                        .sum();

                double totalAmount = subtotal + deliveryFee;
                CartItem firstItem = cartItems.get(0);

                // ✅ Step 1: Show Payment Method Dialog
                String paymentMethod = showPaymentMethodDialog(totalAmount);
                System.out.println("Payment method selected: " + paymentMethod);

                if (paymentMethod == null) {
                    System.out.println("User cancelled payment selection");
                    return;
                }

                if (paymentMethod.equals("COD")) {
                    // COD - Save order directly
                    saveOrderWithCOD(address, phone, combinedItemNames, firstItem,
                            subtotal, deliveryFee, totalAmount);
                } else {
                    // ✅ Step 2: Show Reference No Dialog for Online Payment
                    String refNo = showReferenceNoDialog(paymentMethod, totalAmount);
                    System.out.println("Reference No: " + refNo);

                    if (refNo == null || refNo.isEmpty()) {
                        showAlert("Error", "Reference No is required for online payment");
                        return;
                    }

                    saveOrderWithOnlinePayment(paymentMethod, refNo, address, phone,
                            combinedItemNames, firstItem, subtotal, deliveryFee, totalAmount);
                }

            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Error", "Failed: " + e.getMessage());
            }
        });
    }

    // ✅ Payment Method Selection Dialog
    private String showPaymentMethodDialog(double totalAmount) {
        List<String> choices = Arrays.asList(
                "💵 Cash on Delivery (COD)",
                "🏦 KBZ Pay",
                "📱 Wave Pay"
//                "🏦 Bank Transfer"
        );

        ChoiceDialog<String> dialog = new ChoiceDialog<>("💵 Cash on Delivery (COD)", choices);
        dialog.setTitle("Payment Method");
        dialog.setHeaderText("💰 Total Amount: " + String.format("%,.0f", totalAmount) + " MMK");
        dialog.setContentText("Please select payment method:");
        dialog.getDialogPane().setMinWidth(350);

        Optional<String> optional = dialog.showAndWait();

        if (optional.isPresent()) {
            String selected = optional.get();
            if (selected.contains("COD")) return "COD";
            if (selected.contains("KBZ")) return "KBZ Pay";
            if (selected.contains("Wave")) return "Wave Pay";
//            return "Bank Transfer";
        }
        return null;
    }



    private String showReferenceNoDialog(String paymentMethod, double totalAmount) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Online Payment");
        dialog.setHeaderText(paymentMethod + " Payment");


        String accountInfo = getRestaurantAccountInfo(paymentMethod, getCurrentRestaurantName());


        int requiredLength = getRequiredReferenceLength(paymentMethod);
        String lengthHint = getLengthHint(paymentMethod);

        dialog.setContentText(
                "💰 Amount: " + String.format("%,.0f", totalAmount) + " MMK\n\n" +
                        "📋 Payment Instructions:\n" +
                        accountInfo + "\n\n" +
                        "─────────────────────────────\n" +
                        "1️⃣ Send money to above account\n" +
                        "2️⃣ Copy Transaction Reference No\n" +
                        "3️⃣ Paste below and Confirm\n" +
                        "─────────────────────────────\n\n" +
                        "📌 Reference No (" + lengthHint + "):"
        );
        dialog.getDialogPane().setMinWidth(500);

        // ✅ Validation
        final TextInputControl textInput = dialog.getEditor();
        textInput.textProperty().addListener((observable, oldValue, newValue) -> {
            if (newValue != null && !newValue.isEmpty()) {
                String trimmed = newValue.trim();
                boolean isValid = validateReferenceNo(paymentMethod, trimmed);

                if (!isValid) {
                    textInput.setStyle("-fx-border-color: red; -fx-border-width: 2px;");
                    dialog.getDialogPane().lookupButton(ButtonType.OK).setDisable(true);
                } else {
                    textInput.setStyle("");
                    dialog.getDialogPane().lookupButton(ButtonType.OK).setDisable(false);
                }
            } else {
                textInput.setStyle("");
                dialog.getDialogPane().lookupButton(ButtonType.OK).setDisable(false);
            }
        });

        Optional<String> result = dialog.showAndWait();

        if (result.isPresent()) {
            String refNo = result.get().trim();

            if (!validateReferenceNo(paymentMethod, refNo)) {
                String errorMsg = getErrorMessage(paymentMethod);
                showAlert("Invalid Reference No", errorMsg);
                return showReferenceNoDialog(paymentMethod, totalAmount);
            }
            return refNo;
        }
        return null;
    }

    private String getCurrentRestaurantName() {
        if (cartItems != null && !cartItems.isEmpty()) {
            return cartItems.get(0).getRestaurantName();
        }
        return "";
    }

    private String getRestaurantAccountInfo(String paymentMethod, String restaurantName) {
        String sql = "SELECT res_name, kpay_phone, wave_phone FROM restaurant_list WHERE res_name = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, restaurantName);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String resName = rs.getString("res_name");
                String kpayPhone = rs.getString("kpay_phone");
                String wavePhone = rs.getString("wave_phone");


                System.out.println("✅ Found restaurant: " + resName);
                System.out.println("   KBZ Pay: " + kpayPhone);
                System.out.println("   Wave Pay: " + wavePhone);

                switch (paymentMethod) {
                    case "KBZ Pay":
                        if (kpayPhone != null && !kpayPhone.isEmpty()) {
                            return "🏦 KBZ Pay Account\n   📱 " + kpayPhone + "\n   💳 Please send exact amount and note Reference No";
                        } else {
                            return "⚠️ KBZ Pay account not available for this restaurant.\n   Please contact restaurant directly.";
                        }

                    case "Wave Pay":
                        if (wavePhone != null && !wavePhone.isEmpty()) {
                            return "📱 Wave Pay Account\n   📞 " + wavePhone + "\n   💳 Please send exact amount and note Reference No";
                        } else {
                            return "⚠️ Wave Pay account not available for this restaurant.\n   Please contact restaurant directly.";
                        }


                    default:
                        return "📞 Please contact restaurant for payment info";
                }
            } else {
                System.out.println("❌ Restaurant not found: " + restaurantName);
                return "❌ Restaurant not found. Please contact support.";
            }

        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
            return "⚠️ Unable to fetch payment info. Please try again.";
        }
    }


    private int getRequiredReferenceLength(String paymentMethod) {
        switch (paymentMethod) {
            case "KBZ Pay":
                return 20;  // KBZ Pay က 20 လုံး
            case "Wave Pay":
                return 9;   // Wave Pay က 9 လုံး
            default:
                return 0;
        }
    }


    private String getLengthHint(String paymentMethod) {
        switch (paymentMethod) {
            case "KBZ Pay":
                return "KBZ Pay Reference No have to 20 Numbers";
            case "Wave Pay":
                return "Wave Pay Reference No have to 9 Numbers";
            default:
                return "";
        }
    }


    private boolean validateReferenceNo(String paymentMethod, String refNo) {
        if (refNo == null || refNo.isEmpty()) {
            return false;
        }

        boolean isNumeric = refNo.matches("\\d+");

        switch (paymentMethod) {
            case "KBZ Pay":
                return isNumeric && refNo.length() == 20;
            case "Wave Pay":
                return isNumeric && refNo.length() == 9;
            default:
                return refNo.length() > 0;
        }
    }


    private String getErrorMessage(String paymentMethod) {
        switch (paymentMethod) {
            case "KBZ Pay":
                return "Please enter 20 Numbers။";
            case "Wave Pay":
                return "Please enter 9 Numbers။";
            default:
                return "Invalid Reference No. Please try again.";
        }
    }

    private void saveOrderWithCOD(String address, String phone, String combinedItemNames,
                                  CartItem firstItem, double subtotal, double deliveryFee,
                                  double totalAmount) {
        try {
            OrderDAO orderDAO = new OrderDAO();

            int orderId = orderDAO.saveCombinedOrderWithPayment(

                    combinedItemNames,
                    firstItem.getRestaurantName(),
                    cartItems.size(),
                    address,
                    phone,
                    totalAmount,
                    deliveryFee,
                    "COD",
                    null,
                    "verified"

            );

            if (orderId > 0) {


                showAlert("Success", "✅ Order placed successfully!");
                openOrderConfirmation(orderId, combinedItemNames, firstItem.getRestaurantName(),
                        address, phone, subtotal, deliveryFee, totalAmount);
                cartItems.clear();
                closeWindow();
            } else {
                showAlert("Error", "Failed to save order. Please try again.");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Database error: " + e.getMessage());
        }
    }



    private void saveOrderWithOnlinePayment(String paymentMethod, String refNo, String address,
                                            String phone, String combinedItemNames,
                                            CartItem firstItem, double subtotal,
                                            double deliveryFee, double totalAmount) {
        OrderDAO orderDAO = new OrderDAO();


        int orderId = orderDAO.saveCombinedOrderWithPayment(
                combinedItemNames,
                firstItem.getRestaurantName(),
                cartItems.size(),
                address,
                phone,
                totalAmount,
                deliveryFee,
                paymentMethod,
                refNo,
                "verified"

        );

        System.out.println("Order saved with ID: " + orderId + ", payment pending");

        if (orderId > 0) {
            openOrderConfirmation(orderId, combinedItemNames, firstItem.getRestaurantName(),
                    address, phone, subtotal, deliveryFee, totalAmount);

            showAlert("Order Placed",
                    "✅ We receive your order\n\n" +

                            "📌 Order ID: " + orderId + "\n" +
                            "💳 Payment: " + paymentMethod + "\n" +
                            "📌 Reference No: " + refNo + "\n\n" +
                            "⏳ Please Wait And See Your Order Tracking To Know Order Status ");

            cartItems.clear();
            closeWindow();
        }
    }


    private void openOrderConfirmation(int orderId, String items, String restaurantName,
                                       String address, String phone, double subtotal,
                                       double deliveryFee, double totalAmount) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/order-confirmation.fxml"));
            Parent root = loader.load();
            OrderConfirmationController controller = loader.getController();
            controller.setOrderDetails(orderId, items, restaurantName, address, phone,
                    subtotal, deliveryFee, totalAmount);
            Stage stage = new Stage();
            stage.setTitle("Order Confirmation");
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void setCartItems(ObservableList<CartItem> items) {
        this.cartItems = items;
        cartTableView.setItems(items);
        updateTotalLabel();

        items.addListener((ListChangeListener.Change<? extends CartItem> c) -> {
            updateTotalLabel();
        });
    }

    private void updateTotalLabel() {
        if (cartItems == null || cartItems.isEmpty()) {
            totalLabel.setText("Total: 0 Ks");
            return;
        }

        double grandTotal = cartItems.stream()
                .mapToDouble(CartItem::getTotal)
                .sum();

        totalLabel.setText(String.format("Total: %,d Ks", (int) grandTotal));
    }


    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) continueBtn.getScene().getWindow();
        stage.close();
    }

    public void setOnCheckout(Runnable callback) {
        this.onCheckout = callback;
    }

}

