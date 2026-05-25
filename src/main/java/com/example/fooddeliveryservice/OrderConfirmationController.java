//package com.example.fooddeliveryservice;
//
//import javafx.collections.ObservableList;
//import javafx.fxml.FXML;
//import javafx.fxml.FXMLLoader;
//import javafx.fxml.Initializable;
//import javafx.scene.Parent;
//import javafx.scene.Scene;
//import javafx.scene.control.*;
//import javafx.scene.layout.VBox;
//import javafx.scene.paint.Color;
//import javafx.stage.Stage;
//import javafx.stage.Modality;
//
//import java.io.IOException;
//import java.net.URL;
//import java.sql.Connection;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//import java.util.stream.Collectors;
//import java.util.stream.Stream;
//
//public class OrderConfirmationController implements Initializable {
//
//    @FXML private Label orderIdLabel;
//    @FXML private Label orderDateLabel;
//    @FXML private Label orderStatusLabel;
//    @FXML private TextArea itemsTextArea;
//    @FXML private Label subtotalLabel;
//    @FXML private Label deliveryFeeLabel;
//    @FXML private Label totalLabel;
//    @FXML private Label restaurantNameLabel;
//    @FXML private Label addressLabel;
//    @FXML private Label phoneLabel;
//    @FXML private Hyperlink foodReviewLink;
//    @FXML private Hyperlink deliveryReviewLink;
//    @FXML private Label rejectReasonLabel;
//    @FXML private VBox rejectReasonBox;
//
//    // 🆕 Back to Cart Button
//    @FXML private Button backToCartButton;
//
//    private int currentOrderId;
//    private String currentItems;
//    private String currentRestaurantName;
//    private String currentAddress;
//    private String currentPhone;
//    private double currentSubtotal;
//    private double currentDeliveryFee;
//    private double currentTotalAmount;
//    private String orderStatus;
//    private String currentRestaurantCity;
//    private double restaurantLat;
//    private double restaurantLng;
//
//    @Override
//    public void initialize(URL url, ResourceBundle resourceBundle) {
//        itemsTextArea.setStyle("-fx-font-family: 'System'; -fx-font-size: 13px;");
//        itemsTextArea.setEditable(false);
//
//        if (rejectReasonBox != null) {
//            rejectReasonBox.setVisible(false);
//        }
//
//        if (foodReviewLink != null) {
//            foodReviewLink.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 14px; -fx-underline: true; -fx-border-color: transparent;");
//        }
//
//        if (deliveryReviewLink != null) {
//            deliveryReviewLink.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 14px; -fx-underline: true; -fx-border-color: transparent");
//        }
//
//        // 🆕 Back to Cart Button Action
//        if (backToCartButton != null) {
//            backToCartButton.setOnAction(e -> handleBackToCart());
//        }
//    }
//
//    // 🆕 Handle Back to Cart
//    private void handleBackToCart() {
//        // Load restaurant location
//        loadRestaurantLocation();
//
//        // Parse items from the order
//        List<RejectedOrderItem> items = parseOrderItems();
//
//        // Open Cart with these items
//        openCartWithRejectedItems(items);
//    }
//
//    // 🆕 Parse order items from text
//    private List<RejectedOrderItem> parseOrderItems() {
//        List<RejectedOrderItem> items = new ArrayList<>();
//
//        if (currentItems == null || currentItems.isEmpty()) {
//            return items;
//        }
//
//        // Format: "Item Name xQuantity" or "Item Name x Quantity"
//        String[] itemArray = currentItems.split(", ");
//
//        for (String itemStr : itemArray) {
//            try {
//                String name = itemStr;
//                int quantity = 1;
//
//                // Check for "x" pattern
//                if (itemStr.contains(" x")) {
//                    String[] parts = itemStr.split(" x");
//                    name = parts[0];
//                    quantity = Integer.parseInt(parts[1].trim());
//                } else if (itemStr.toLowerCase().contains("x")) {
//                    int xIndex = itemStr.toLowerCase().indexOf('x');
//                    name = itemStr.substring(0, xIndex).trim();
//                    String qtyPart = itemStr.substring(xIndex + 1).trim();
//                    quantity = Integer.parseInt(qtyPart);
//                }
//
//                items.add(new RejectedOrderItem(name, quantity));
//
//            } catch (Exception e) {
//                System.err.println("Error parsing item: " + itemStr);
//            }
//        }
//
//        return items;
//    }
//
//    // 🆕 Load restaurant location from database
//    private void loadRestaurantLocation() {
//        String query = "SELECT rlat, rlng, city FROM restaurant_list WHERE res_name = ?";
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//
//            pstmt.setString(1, currentRestaurantName);
//            ResultSet rs = pstmt.executeQuery();
//
//            if (rs.next()) {
//                restaurantLat = rs.getDouble("rlat");
//                restaurantLng = rs.getDouble("rlng");
//                currentRestaurantCity = rs.getString("city");
//            }
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }
//
//    // 🆕 Open Cart with rejected items
//    private void openCartWithRejectedItems(List<RejectedOrderItem> items) {
//        try {
//            // Load restaurant menu to get full item details
//            List<MenuItem> menuItems = loadRestaurantMenu();
//
//            // Create Cart items
//            List<CartItem> cartItemsList = new ArrayList<>();
//
//            for (RejectedOrderItem orderItem : items) {
//                // Find matching menu item
//                MenuItem matchingMenuItem = menuItems.stream()
//                        .filter(m -> m.getName().equalsIgnoreCase(orderItem.getName()))
//                        .findFirst()
//                        .orElse(null);
//
//                if (matchingMenuItem != null) {
//                    CartItem cartItem = new CartItem(
//                            matchingMenuItem,
//                            orderItem.getQuantity()
//                    );
//                    cartItemsList.add(cartItem);
//                } else {
//                    // If not found in menu, create from order data
//                    System.out.println("Warning: Item not found in menu: " + orderItem.getName());
//                }
//            }
//
//            if (cartItemsList.isEmpty()) {
//                showAlert("Error", "Could not load items to cart");
//                return;
//            }
//
//            // Load Cart FXML
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/Cart.fxml"));
//            Parent root = loader.load();
//
//            CartController cartController = loader.getController();
//
//            // Convert to ObservableList and set
//            ObservableList<CartItem> observableCartItems = javafx.collections.FXCollections.observableArrayList(cartItemsList);
//            cartController.setCartItems(observableCartItems);
//
//            // Set delivery address if available
//            if (currentAddress != null && !currentAddress.isEmpty()) {
//                cartController.setDeliveryAddress(currentAddress);
//            }
//            if (currentPhone != null && !currentPhone.isEmpty()) {
//                cartController.setDeliveryPhone(currentPhone);
//            }
//
//            Stage cartStage = new Stage();
//            cartStage.setTitle("Shopping Cart - Edit Rejected Order");
//            cartStage.setScene(new Scene(root));
//            cartStage.setMaximized(true);
//            cartStage.show();
//
//            // Close current order confirmation window
//            Stage currentStage = (Stage) orderIdLabel.getScene().getWindow();
//            currentStage.close();
//
//        } catch (IOException e) {
//            e.printStackTrace();
//            showAlert("Error", "Cannot open cart: " + e.getMessage());
//        }
//    }
//
//    // 🆕 Load restaurant menu from database
//    private List<MenuItem> loadRestaurantMenu() {
//        List<MenuItem> menuItems = new ArrayList<>();
//
//        String query = "SELECT did, restaurant_id, dname, dprice, dtype, dphoto " +
//                "FROM addmenu " +
//                "WHERE restaurant_id = (SELECT id FROM restaurant_list WHERE res_name = ?)";
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//
//            pstmt.setString(1, currentRestaurantName);
//            ResultSet rs = pstmt.executeQuery();
//
//            while (rs.next()) {
//                MenuItem menu = new MenuItem(
//                        rs.getInt("did"),
//                        0, // restaurantId will be set later
//                        currentRestaurantName,
//                        rs.getString("dname"),
//                        rs.getDouble("dprice"),
//                        rs.getString("dtype"),
//                        rs.getString("dphoto"),
//                        restaurantLat,
//                        restaurantLng
//                );
//                menuItems.add(menu);
//            }
//
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//
//        return menuItems;
//    }
//
//    public void setOrderDetails(int orderId, String items, String restaurantName,
//                                String address, String phone, double subtotal,
//                                double deliveryFee, double totalAmount) {
//
//        currentOrderId = orderId;
//        currentItems = items;
//        currentRestaurantName = restaurantName;
//        currentAddress = address;
//        currentPhone = phone;
//        currentSubtotal = subtotal;
//        currentDeliveryFee = deliveryFee;
//        currentTotalAmount = totalAmount;
//
//        orderIdLabel.setText("#" + orderId);
//
//        LocalDateTime now = LocalDateTime.now();
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
//        orderDateLabel.setText(now.format(formatter));
//
//        orderStatusLabel.setText("WAITING");
//        orderStatusLabel.setTextFill(Color.web("#f39c12"));
//
//        restaurantNameLabel.setText(restaurantName);
//
//        String[] itemList = items.split(", ");
//        StringBuilder formattedItems = new StringBuilder();
//        for (String item : itemList) {
//            formattedItems.append("• ").append(item).append("\n");
//        }
//        itemsTextArea.setText(formattedItems.toString());
//
//        addressLabel.setText(address);
//        phoneLabel.setText(phone);
//
//        double st = subtotal - deliveryFee;
//        subtotalLabel.setText(String.format("%,.0f Ks", st));
//        deliveryFeeLabel.setText(String.format("%,.0f Ks", deliveryFee));
//        double total = totalAmount - deliveryFee;
//        totalLabel.setText(String.format("%,.0f Ks", total));
//
//        loadRejectReason(orderId);
//    }
//
////    public void setOrderDetailsWithStatus(int orderId, String items, String restaurantName,
////                                          String address, String phone, double subtotal,
////                                          double deliveryFee, double totalAmount, String status) {
////
////        double actualSubtotal = subtotal;
////        if (Math.abs(subtotal - totalAmount) < 0.01 && deliveryFee > 0) {
////            actualSubtotal = totalAmount - deliveryFee;
////        }
////        if (actualSubtotal > totalAmount) {
////            actualSubtotal = totalAmount - deliveryFee;
////        }
////
////        currentOrderId = orderId;
////        currentItems = items;
////        currentRestaurantName = restaurantName;
////        currentAddress = address;
////        currentPhone = phone;
////        currentSubtotal = actualSubtotal;
////        currentDeliveryFee = deliveryFee;
////        currentTotalAmount = totalAmount;
////
////        orderIdLabel.setText("#" + orderId);
////
////        LocalDateTime now = LocalDateTime.now();
////        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
////        orderDateLabel.setText(now.format(formatter));
////
////        this.orderStatus = status;
////        if (status == null || status.isEmpty()) {
////            status = "WAITING";
////        }
////        orderStatusLabel.setText(status.toUpperCase());
////
////        if ("confirmed".equalsIgnoreCase(status)) {
////            orderStatusLabel.setTextFill(Color.web("#27ae60"));
////        } else if ("waiting".equalsIgnoreCase(status)) {
////            orderStatusLabel.setTextFill(Color.web("#f39c12"));
////        } else if ("rejected".equalsIgnoreCase(status)) {
////            orderStatusLabel.setTextFill(Color.web("#e74c3c"));
////        } else {
////            orderStatusLabel.setTextFill(Color.web("#e74c3c"));
////        }
////
////        restaurantNameLabel.setText(restaurantName);
////
////        String[] itemList = items.split(", ");
////        StringBuilder formattedItems = new StringBuilder();
////        for (String item : itemList) {
////            formattedItems.append("• ").append(item).append("\n");
////        }
////        itemsTextArea.setText(formattedItems.toString());
////
////        addressLabel.setText(address);
////        phoneLabel.setText(phone);
////
////        double st = subtotal - deliveryFee;
////        subtotalLabel.setText(String.format("%,.0f Ks", st));
////        deliveryFeeLabel.setText(String.format("%,.0f Ks", deliveryFee));
////        double total = totalAmount - deliveryFee;
////        totalLabel.setText(String.format("%,.0f Ks", total));
////
////        loadRejectReason(orderId);
////
////        if ("rejected".equalsIgnoreCase(status)) {
////            showRejectReason();
////            // 🆕 Show back to cart button when order is rejected
////            if (backToCartButton != null) {
////                backToCartButton.setVisible(true);
////                backToCartButton.setManaged(true);
////            }
////        }
////    }
//
//    public void setOrderDetailsWithStatus(int orderId, String items, String restaurantName,
//                                          String address, String phone, double subtotal,
//                                          double deliveryFee, double totalAmount, String status) {
//
//        // ✅ ပထမဆုံး ဒီ Order က လက်ရှိ User ရဲ့ဟုတ်မဟုတ် စစ်ပါ
//        int currentUserId = UserSession.getInstance().getUserId();
//
//        if (currentUserId == -1) {
//            showAlert(Alert.AlertType.WARNING, "Not Logged In", "Please login first.");
//            closeWindow();
//            return;
//        }
//
//        // ✅ Order ကို ပိုင်ဆိုင်သူ User ID ကို Database ကနေ ထပ်စစ်ပါ
//        int orderOwnerId = getOrderOwnerId(orderId);
//
//        if (orderOwnerId != currentUserId) {
//            showAlert(Alert.AlertType.ERROR, "Access Denied",
//                    "You don't have permission to view this order.");
//            closeWindow();
//            return;
//        }
//
//        // ... ကျန်တဲ့ code တွေ ဆက်လုပ်ပါ ...
//    }
//
//    // Order ရဲ့ owner ကို ရှာတဲ့ Method အသစ်
//    private int getOrderOwnerId(int orderId) {
//        String query = "SELECT user_id FROM userorder WHERE id = ?";
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//            pstmt.setInt(1, orderId);
//            ResultSet rs = pstmt.executeQuery();
//            if (rs.next()) {
//                return rs.getInt("user_id");
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return -1;
//    }
//
//    private void closeWindow() {
//        Stage stage = (Stage) orderIdLabel.getScene().getWindow();
//        stage.close();
//    }
//
//    private void loadRejectReason(int orderId) {
//        String query = "SELECT reject_reason FROM userorder WHERE id = ?";
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//            pstmt.setInt(1, orderId);
//            ResultSet rs = pstmt.executeQuery();
//            if (rs.next()) {
//                String reason = rs.getString("reject_reason");
//                if (reason != null && !reason.isEmpty() && rejectReasonLabel != null) {
//                    rejectReasonLabel.setText(reason);
//                }
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }
//
//    private void showRejectReason() {
//        if (rejectReasonBox != null) {
//            rejectReasonBox.setVisible(true);
//            rejectReasonBox.setManaged(true);
//            orderStatusLabel.setText("REJECTED");
//            orderStatusLabel.setTextFill(Color.web("#e74c3c"));
//        }
//    }
//
//    @FXML
//    private void openFoodReviewForm() {
//        openReviewForm("Food Review", "🍔 Please rate the food quality, taste, and presentation");
//    }
//
//    @FXML
//    private void openDeliveryReviewForm() {
//        openReviewForm("Delivery Review", "🚚 Please rate the delivery speed, packaging, and service");
//    }
//
//    private int getRestaurantIdByName(String restaurantName) {
//        String query = "SELECT id FROM restaurant_list WHERE res_name = ?";
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//            pstmt.setString(1, restaurantName);
//            ResultSet rs = pstmt.executeQuery();
//            if (rs.next()) {
//                return rs.getInt("id");
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return -1;
//    }
//
//    private void openReviewForm(String reviewType, String promptMessage) {
//        try {
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/feedback_form.fxml"));
//            Parent feedbackRoot = loader.load();
//
//            FeedbackController feedbackController = loader.getController();
//            int restaurantId = getRestaurantIdByName(currentRestaurantName);
//
//            feedbackController.setOrderDetailsForFeedback(
//                    currentOrderId,
//                    currentRestaurantName,
//                    currentTotalAmount,
//                    orderStatus != null ? orderStatus : "WAITING",
//                    reviewType,
//                    promptMessage,
//                    restaurantId
//            );
//
//            Stage reviewStage = new Stage();
//            reviewStage.setTitle(reviewType);
//            reviewStage.setScene(new Scene(feedbackRoot));
//            reviewStage.setResizable(false);
//            reviewStage.initModality(Modality.APPLICATION_MODAL);
//
//            reviewStage.showAndWait();
//
//        } catch (IOException e) {
//            e.printStackTrace();
//            System.err.println("Error loading review form: " + e.getMessage());
//            showAlert(Alert.AlertType.ERROR, "Error", "Could not open review form: " + e.getMessage());
//        }
//    }
//
//    private void showAlert(String title, String message) {
//        Alert alert = new Alert(Alert.AlertType.ERROR);
//        alert.setTitle(title);
//        alert.setHeaderText(null);
//        alert.setContentText(message);
//        alert.showAndWait();
//    }
//
//    private void showAlert(Alert.AlertType type, String title, String message) {
//        Alert alert = new Alert(type);
//        alert.setTitle(title);
//        alert.setHeaderText(null);
//        alert.setContentText(message);
//        alert.showAndWait();
//    }
//
//    // Inner class for rejected order items
//    private static class RejectedOrderItem {
//        private String name;
//        private int quantity;
//
//        public RejectedOrderItem(String name, int quantity) {
//            this.name = name;
//            this.quantity = quantity;
//        }
//
//        public String getName() { return name; }
//        public int getQuantity() { return quantity; }
//    }
//}

//package com.example.fooddeliveryservice;
//
//import javafx.collections.ObservableList;
//import javafx.fxml.FXML;
//import javafx.fxml.FXMLLoader;
//import javafx.fxml.Initializable;
//import javafx.scene.Parent;
//import javafx.scene.Scene;
//import javafx.scene.control.*;
//import javafx.scene.layout.VBox;
//import javafx.scene.paint.Color;
//import javafx.stage.Stage;
//import javafx.stage.Modality;
//
//import java.io.IOException;
//import java.net.URL;
//import java.sql.Connection;
//import java.sql.PreparedStatement;
//import java.sql.ResultSet;
//import java.sql.SQLException;
//import java.time.LocalDateTime;
//import java.time.format.DateTimeFormatter;
//import java.util.*;
//
//public class OrderConfirmationController implements Initializable {
//
//    @FXML private Label orderIdLabel;
//    @FXML private Label orderDateLabel;
//    @FXML private Label orderStatusLabel;
//    @FXML private TextArea itemsTextArea;
//    @FXML private Label subtotalLabel;
//    @FXML private Label deliveryFeeLabel;
//    @FXML private Label totalLabel;
//    @FXML private Label restaurantNameLabel;
//    @FXML private Label addressLabel;
//    @FXML private Label phoneLabel;
//    @FXML private Hyperlink foodReviewLink;
//    @FXML private Hyperlink deliveryReviewLink;
//    @FXML private Label rejectReasonLabel;
//    @FXML private VBox rejectReasonBox;
//    @FXML private Button backToCartButton;
//
//    private int currentOrderId;
//    private String currentItems;
//    private String currentRestaurantName;
//    private String currentAddress;
//    private String currentPhone;
//    private double currentSubtotal;
//    private double currentDeliveryFee;
//    private double currentTotalAmount;
//    private String orderStatus;
//    private String currentRestaurantCity;
//    private double restaurantLat;
//    private double restaurantLng;
//
//    private Stage currentStage;
//    private boolean isAccessAllowed = true;
//
//    @Override
//    public void initialize(URL url, ResourceBundle resourceBundle) {
//        itemsTextArea.setStyle("-fx-font-family: 'System'; -fx-font-size: 13px;");
//        itemsTextArea.setEditable(false);
//
//        if (rejectReasonBox != null) {
//            rejectReasonBox.setVisible(false);
//        }
//
//        if (foodReviewLink != null) {
//            foodReviewLink.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 14px; -fx-underline: true; -fx-border-color: transparent;");
//        }
//
//        if (deliveryReviewLink != null) {
//            deliveryReviewLink.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 14px; -fx-underline: true; -fx-border-color: transparent");
//        }
//
//        if (backToCartButton != null) {
//            backToCartButton.setOnAction(e -> handleBackToCart());
//            backToCartButton.setVisible(false);
//            backToCartButton.setManaged(false);
//        }
//    }
//
//    public void setStage(Stage stage) {
//        this.currentStage = stage;
//    }
//
//    // ပိုင်ဆိုင်မှုစစ်ဆေး - Alert မပါ၊ false ပြန်ရင် တိတ်တဆိတ်ပိတ်
//    private boolean verifyOrderOwnership(int orderId) {
//        int currentUserId = UserSession.getInstance().getUserId();
//
//        if (currentUserId == -1) {
//            return false;
//        }
//
//        String query = "SELECT user_id FROM userorder WHERE id = ?";
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//            pstmt.setInt(1, orderId);
//            ResultSet rs = pstmt.executeQuery();
//            if (rs.next()) {
//                int orderOwnerId = rs.getInt("user_id");
//                return orderOwnerId == currentUserId;
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return false;
//    }
//
//    private void closeWindowSilently() {
//        try {
//            if (currentStage != null) {
//                currentStage.close();
//            } else if (orderIdLabel != null && orderIdLabel.getScene() != null) {
//                Stage stage = (Stage) orderIdLabel.getScene().getWindow();
//                if (stage != null) {
//                    stage.close();
//                }
//            }
//        } catch (Exception e) {
//            // တိတ်တဆိတ်
//        }
//    }
//
//    public void setOrderDetails(int orderId, String items, String restaurantName,
//                                String address, String phone, double subtotal,
//                                double deliveryFee, double totalAmount) {
//
//        if (!verifyOrderOwnership(orderId)) {
//            closeWindowSilently();
//            return;
//        }
//
//        currentOrderId = orderId;
//        currentItems = items;
//        currentRestaurantName = restaurantName;
//        currentAddress = address;
//        currentPhone = phone;
//        currentSubtotal = subtotal;
//        currentDeliveryFee = deliveryFee;
//        currentTotalAmount = totalAmount;
//
//        orderIdLabel.setText("#" + orderId);
//
//        LocalDateTime now = LocalDateTime.now();
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
//        orderDateLabel.setText(now.format(formatter));
//
//        orderStatusLabel.setText("WAITING");
//        orderStatusLabel.setTextFill(Color.web("#f39c12"));
//
//        restaurantNameLabel.setText(restaurantName);
//
//        String[] itemList = items.split(", ");
//        StringBuilder formattedItems = new StringBuilder();
//        for (String item : itemList) {
//            formattedItems.append("• ").append(item).append("\n");
//        }
//        itemsTextArea.setText(formattedItems.toString());
//
//        addressLabel.setText(address);
//        phoneLabel.setText(phone);
//
//        double st = subtotal - deliveryFee;
//        subtotalLabel.setText(String.format("%,.0f Ks", st));
//        deliveryFeeLabel.setText(String.format("%,.0f Ks", deliveryFee));
//        double total = totalAmount - deliveryFee;
//        totalLabel.setText(String.format("%,.0f Ks", total));
//
//        loadRejectReason(orderId);
//    }
//
//
//
////    public void setOrderDetailsWithStatus(int orderId, String items, String restaurantName,
////                                          String address, String phone, double subtotal,
////                                          double deliveryFee, double totalAmount, String status) {
////
////        // Order ID ကို သိမ်းပါ
////        currentOrderId = orderId;
////        currentItems = items;
////        currentRestaurantName = restaurantName;
////        currentAddress = address;
////        currentPhone = phone;
////        currentSubtotal = subtotal;
////        currentDeliveryFee = deliveryFee;
////        currentTotalAmount = totalAmount;
////
////        // Order ID ပြပါ
////        orderIdLabel.setText("#" + orderId);
////
////        // Order Date ပြပါ
////        LocalDateTime now = LocalDateTime.now();
////        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
////        orderDateLabel.setText(now.format(formatter));
////
////        // ✅ Status ကို သတ်မှတ်ပါ (WAITING ဖြစ်အောင်)
////        this.orderStatus = status;
////        if (status == null || status.isEmpty()) {
////            status = "WAITING";
////        }
////        orderStatusLabel.setText(status.toUpperCase());
////
////        // Status အလိုက် အရောင်သတ်မှတ်ပါ
////        if ("confirmed".equalsIgnoreCase(status)) {
////            orderStatusLabel.setTextFill(Color.web("#27ae60"));
////        } else if ("waiting".equalsIgnoreCase(status)) {
////            orderStatusLabel.setTextFill(Color.web("#f39c12"));
////        } else if ("rejected".equalsIgnoreCase(status)) {
////            orderStatusLabel.setTextFill(Color.web("#e74c3c"));
////        } else {
////            orderStatusLabel.setTextFill(Color.web("#e74c3c"));
////        }
////
////        // Restaurant Name
////        restaurantNameLabel.setText(restaurantName);
////
////        // Items များကို ပြပါ
////        String[] itemList = items.split(", ");
////        StringBuilder formattedItems = new StringBuilder();
////        for (String item : itemList) {
////            formattedItems.append("• ").append(item).append("\n");
////        }
////        itemsTextArea.setText(formattedItems.toString());
////
////        // Address နဲ့ Phone
////        addressLabel.setText(address);
////        phoneLabel.setText(phone);
////
////        // စုစုပေါင်းများ
////        double st = subtotal - deliveryFee;
////        subtotalLabel.setText(String.format("%,.0f Ks", st));
////        deliveryFeeLabel.setText(String.format("%,.0f Ks", deliveryFee));
////        double total = totalAmount - deliveryFee;
////        totalLabel.setText(String.format("%,.0f Ks", total));
////
////        // Reject Reason ရှိရင် Load လုပ်ပါ
////        loadRejectReason(orderId);
////
////        // Rejected ဖြစ်ရင် Back to Cart Button ပြပါ
////        if ("rejected".equalsIgnoreCase(status)) {
////            showRejectReason();
////            if (backToCartButton != null) {
////                backToCartButton.setVisible(true);
////                backToCartButton.setManaged(true);
////            }
////        }
////    }
//
////    public void setOrderDetailsWithStatus(int orderId, String items, String restaurantName,
////                                          String address, String phone, double subtotal,
////                                          double deliveryFee, double totalAmount, String status) {
////
////        double actualSubtotal = subtotal;
////        if (Math.abs(subtotal - totalAmount) < 0.01 && deliveryFee > 0) {
////            actualSubtotal = totalAmount - deliveryFee;
////        }
////        if (actualSubtotal > totalAmount) {
////            actualSubtotal = totalAmount - deliveryFee;
////        }
////
////        currentOrderId = orderId;
////        currentItems = items;
////        currentRestaurantName = restaurantName;
////        currentAddress = address;
////        currentPhone = phone;
////        currentSubtotal = actualSubtotal;
////        currentDeliveryFee = deliveryFee;
////        currentTotalAmount = totalAmount;
////
////        orderIdLabel.setText("#" + orderId);
////
////        LocalDateTime now = LocalDateTime.now();
////        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
////        orderDateLabel.setText(now.format(formatter));
////
////        this.orderStatus = status;
////        if (status == null || status.isEmpty()) {
////            status = "WAITING";
////        }
////        orderStatusLabel.setText(status.toUpperCase());
////
////        if ("confirmed".equalsIgnoreCase(status)) {
////            orderStatusLabel.setTextFill(Color.web("#27ae60"));
////        } else if ("waiting".equalsIgnoreCase(status)) {
////            orderStatusLabel.setTextFill(Color.web("#f39c12"));
////        } else if ("rejected".equalsIgnoreCase(status)) {
////            orderStatusLabel.setTextFill(Color.web("#e74c3c"));
////        } else {
////            orderStatusLabel.setTextFill(Color.web("#e74c3c"));
////        }
////
////        restaurantNameLabel.setText(restaurantName);
////
////        String[] itemList = items.split(", ");
////        StringBuilder formattedItems = new StringBuilder();
////        for (String item : itemList) {
////            formattedItems.append("• ").append(item).append("\n");
////        }
////        itemsTextArea.setText(formattedItems.toString());
////
////        addressLabel.setText(address);
////        phoneLabel.setText(phone);
////
////        double st = subtotal - deliveryFee;
////        subtotalLabel.setText(String.format("%,.0f Ks", st));
////        deliveryFeeLabel.setText(String.format("%,.0f Ks", deliveryFee));
////        double total = totalAmount - deliveryFee;
////        totalLabel.setText(String.format("%,.0f Ks", total));
////
////        loadRejectReason(orderId);
////
////        if ("rejected".equalsIgnoreCase(status)) {
////            showRejectReason();
////            // 🆕 Show back to cart button when order is rejected
////            if (backToCartButton != null) {
////                backToCartButton.setVisible(true);
////                backToCartButton.setManaged(true);
////            }
////        }
////    }
//
//    public void setOrderDetailsWithStatus(int orderId, String items, String restaurantName,
//                                          String address, String phone, double subtotal,
//                                          double deliveryFee, double totalAmount, String status) {
//
//        // ✅ Database ထဲက status ဘာပဲရှိရှိ WAITING လို့ပဲ ပြမယ်
//        String displayStatus = "WAITING";
//
//        currentOrderId = orderId;
//        currentItems = items;
//        currentRestaurantName = restaurantName;
//        currentAddress = address;
//        currentPhone = phone;
//        currentSubtotal = subtotal;
//        currentDeliveryFee = deliveryFee;
//        currentTotalAmount = totalAmount;
//
//        orderIdLabel.setText("#" + orderId);
//
//        LocalDateTime now = LocalDateTime.now();
//        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
//        orderDateLabel.setText(now.format(formatter));
//
//        // ✅ WAITING လို့ပဲ ပြမယ်
//        orderStatusLabel.setText(displayStatus);
//        orderStatusLabel.setTextFill(Color.web("#f39c12"));  // WAITING အတွက် အဝါရောင်
//
//        restaurantNameLabel.setText(restaurantName);
//
//        String[] itemList = items.split(", ");
//        StringBuilder formattedItems = new StringBuilder();
//        for (String item : itemList) {
//            formattedItems.append("• ").append(item).append("\n");
//        }
//        itemsTextArea.setText(formattedItems.toString());
//
//        addressLabel.setText(address);
//        phoneLabel.setText(phone);
//
//        double st = subtotal - deliveryFee;
//        subtotalLabel.setText(String.format("%,.0f Ks", st));
//        deliveryFeeLabel.setText(String.format("%,.0f Ks", deliveryFee));
//        double total = totalAmount - deliveryFee;
//        totalLabel.setText(String.format("%,.0f Ks", total));
//
//        loadRejectReason(orderId);
//
//        if ("rejected".equalsIgnoreCase(status)) {
//            showRejectReason();
//            if (backToCartButton != null) {
//                backToCartButton.setVisible(true);
//                backToCartButton.setManaged(true);
//            }
//        }
//    }
//
//    //    public void setOrderDetailsWithStatus(int orderId, String items, String restaurantName,
////                                          String address, String phone, double subtotal,
////                                          double deliveryFee, double totalAmount, String status) {
////
////        // ✅ ပထမဆုံး ဒီ Order က လက်ရှိ User ရဲ့ဟုတ်မဟုတ် စစ်ပါ
////        int currentUserId = UserSession.getInstance().getUserId();
////
////        if (currentUserId == -1) {
////            showAlert(Alert.AlertType.WARNING, "Not Logged In", "Please login first.");
////            closeWindow();
////            return;
////        }
////
////        // ✅ Order ကို ပိုင်ဆိုင်သူ User ID ကို Database ကနေ ထပ်စစ်ပါ
////        int orderOwnerId = getOrderOwnerId(orderId);
////
////        if (orderOwnerId != currentUserId) {
////            showAlert(Alert.AlertType.ERROR, "Access Denied",
////                    "You don't have permission to view this order.");
////            closeWindow();
////            return;
////        }
////
////        // ... ကျန်တဲ့ code တွေ ဆက်လုပ်ပါ ...
////    }
//
//    private void loadRejectReason(int orderId) {
//        String query = "SELECT reject_reason FROM userorder WHERE id = ?";
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//            pstmt.setInt(1, orderId);
//            ResultSet rs = pstmt.executeQuery();
//            if (rs.next()) {
//                String reason = rs.getString("reject_reason");
//                if (reason != null && !reason.isEmpty() && rejectReasonLabel != null) {
//                    rejectReasonLabel.setText(reason);
//                }
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }
//
//    private void showRejectReason() {
//        if (rejectReasonBox != null) {
//            rejectReasonBox.setVisible(true);
//            rejectReasonBox.setManaged(true);
//            orderStatusLabel.setText("REJECTED");
//            orderStatusLabel.setTextFill(Color.web("#e74c3c"));
//        }
//    }
//
//    private void handleBackToCart() {
//        loadRestaurantLocation();
//        List<RejectedOrderItem> items = parseOrderItems();
//        openCartWithRejectedItems(items);
//    }
//
//    private List<RejectedOrderItem> parseOrderItems() {
//        List<RejectedOrderItem> items = new ArrayList<>();
//        if (currentItems == null || currentItems.isEmpty()) {
//            return items;
//        }
//        String[] itemArray = currentItems.split(", ");
//        for (String itemStr : itemArray) {
//            try {
//                String name = itemStr;
//                int quantity = 1;
//                if (itemStr.contains(" x")) {
//                    String[] parts = itemStr.split(" x");
//                    name = parts[0];
//                    quantity = Integer.parseInt(parts[1].trim());
//                } else if (itemStr.toLowerCase().contains("x")) {
//                    int xIndex = itemStr.toLowerCase().indexOf('x');
//                    name = itemStr.substring(0, xIndex).trim();
//                    String qtyPart = itemStr.substring(xIndex + 1).trim();
//                    quantity = Integer.parseInt(qtyPart);
//                }
//                items.add(new RejectedOrderItem(name, quantity));
//            } catch (Exception e) {
//                // တိတ်တဆိတ်
//            }
//        }
//        return items;
//    }
//
//    private void loadRestaurantLocation() {
//        String query = "SELECT rlat, rlng, city FROM restaurant_list WHERE res_name = ?";
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//            pstmt.setString(1, currentRestaurantName);
//            ResultSet rs = pstmt.executeQuery();
//            if (rs.next()) {
//                restaurantLat = rs.getDouble("rlat");
//                restaurantLng = rs.getDouble("rlng");
//                currentRestaurantCity = rs.getString("city");
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//    }
//
//    private List<MenuItem> loadRestaurantMenu() {
//        List<MenuItem> menuItems = new ArrayList<>();
//        String query = "SELECT did, restaurant_id, dname, dprice, dtype, dphoto " +
//                "FROM addmenu " +
//                "WHERE restaurant_id = (SELECT id FROM restaurant_list WHERE res_name = ?)";
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//            pstmt.setString(1, currentRestaurantName);
//            ResultSet rs = pstmt.executeQuery();
//            while (rs.next()) {
//                MenuItem menu = new MenuItem(
//                        rs.getInt("did"),
//                        0,
//                        currentRestaurantName,
//                        rs.getString("dname"),
//                        rs.getDouble("dprice"),
//                        rs.getString("dtype"),
//                        rs.getString("dphoto"),
//                        restaurantLat,
//                        restaurantLng
//                );
//                menuItems.add(menu);
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return menuItems;
//    }
//
//    private void openCartWithRejectedItems(List<RejectedOrderItem> items) {
//        try {
//            List<MenuItem> menuItems = loadRestaurantMenu();
//            List<CartItem> cartItemsList = new ArrayList<>();
//            for (RejectedOrderItem orderItem : items) {
//                MenuItem matchingMenuItem = menuItems.stream()
//                        .filter(m -> m.getName().equalsIgnoreCase(orderItem.getName()))
//                        .findFirst()
//                        .orElse(null);
//                if (matchingMenuItem != null) {
//                    cartItemsList.add(new CartItem(matchingMenuItem, orderItem.getQuantity()));
//                }
//            }
//            if (cartItemsList.isEmpty()) {
//                return;
//            }
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/Cart.fxml"));
//            Parent root = loader.load();
//            CartController cartController = loader.getController();
//            ObservableList<CartItem> observableCartItems = javafx.collections.FXCollections.observableArrayList(cartItemsList);
//            cartController.setCartItems(observableCartItems);
//            if (currentAddress != null && !currentAddress.isEmpty()) {
//                cartController.setDeliveryAddress(currentAddress);
//            }
//            if (currentPhone != null && !currentPhone.isEmpty()) {
//                cartController.setDeliveryPhone(currentPhone);
//            }
//            Stage cartStage = new Stage();
//            cartStage.setTitle("Shopping Cart - Edit Rejected Order");
//            cartStage.setScene(new Scene(root));
//            cartStage.setMaximized(true);
//            cartStage.show();
//            closeWindowSilently();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    @FXML
//    private void openFoodReviewForm() {
//        openReviewForm("Food Review", "🍔 Please rate the food quality, taste, and presentation");
//    }
//
//    @FXML
//    private void openDeliveryReviewForm() {
//        openReviewForm("Delivery Review", "🚚 Please rate the delivery speed, packaging, and service");
//    }
//
//    private int getRestaurantIdByName(String restaurantName) {
//        String query = "SELECT id FROM restaurant_list WHERE res_name = ?";
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(query)) {
//            pstmt.setString(1, restaurantName);
//            ResultSet rs = pstmt.executeQuery();
//            if (rs.next()) {
//                return rs.getInt("id");
//            }
//        } catch (SQLException e) {
//            e.printStackTrace();
//        }
//        return -1;
//    }
//
//    private void openReviewForm(String reviewType, String promptMessage) {
//        try {
//            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/feedback_form.fxml"));
//            Parent feedbackRoot = loader.load();
//            FeedbackController feedbackController = loader.getController();
//            int restaurantId = getRestaurantIdByName(currentRestaurantName);
//            feedbackController.setOrderDetailsForFeedback(
//                    currentOrderId, currentRestaurantName, currentTotalAmount,
//                    orderStatus != null ? orderStatus : "WAITING",
//                    reviewType, promptMessage, restaurantId
//            );
//            Stage reviewStage = new Stage();
//            reviewStage.setTitle(reviewType);
//            reviewStage.setScene(new Scene(feedbackRoot));
//            reviewStage.setResizable(false);
//            reviewStage.initModality(Modality.APPLICATION_MODAL);
//            reviewStage.showAndWait();
//        } catch (IOException e) {
//            e.printStackTrace();
//        }
//    }
//
//    private static class RejectedOrderItem {
//        private String name;
//        private int quantity;
//        public RejectedOrderItem(String name, int quantity) {
//            this.name = name;
//            this.quantity = quantity;
//        }
//        public String getName() { return name; }
//        public int getQuantity() { return quantity; }
//    }
//}

package com.example.fooddeliveryservice;

import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.stage.Modality;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class OrderConfirmationController implements Initializable {

    @FXML private Label orderIdLabel;
    @FXML private Label orderDateLabel;
    @FXML private Label orderStatusLabel;
    @FXML private TextArea itemsTextArea;
    @FXML private Label subtotalLabel;
    @FXML private Label deliveryFeeLabel;
    @FXML private Label totalLabel;
    @FXML private Label restaurantNameLabel;
    @FXML private Label addressLabel;
    @FXML private Label phoneLabel;
    @FXML private Hyperlink foodReviewLink;
    @FXML private Hyperlink deliveryReviewLink;
    @FXML private Label rejectReasonLabel;
    @FXML private VBox rejectReasonBox;
    @FXML private Button backToCartButton;

    private int currentOrderId;
    private String currentItems;
    private String currentRestaurantName;
    private String currentAddress;
    private String currentPhone;
    private double currentSubtotal;
    private double currentDeliveryFee;
    private double currentTotalAmount;
    private String orderStatus;
    private String currentRestaurantCity;
    private double restaurantLat;
    private double restaurantLng;

    private Stage currentStage;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        itemsTextArea.setStyle("-fx-font-family: 'System'; -fx-font-size: 13px;");
        itemsTextArea.setEditable(false);

        if (rejectReasonBox != null) {
            rejectReasonBox.setVisible(false);
        }

        if (foodReviewLink != null) {
            foodReviewLink.setStyle("-fx-text-fill: #e67e22; -fx-font-size: 14px; -fx-underline: true; -fx-border-color: transparent;");
        }

        if (deliveryReviewLink != null) {
            deliveryReviewLink.setStyle("-fx-text-fill: #27ae60; -fx-font-size: 14px; -fx-underline: true; -fx-border-color: transparent");
        }

        if (backToCartButton != null) {
            backToCartButton.setOnAction(e -> handleBackToCart());
            backToCartButton.setVisible(false);
            backToCartButton.setManaged(false);
        }
    }

    public void setStage(Stage stage) {
        this.currentStage = stage;
    }

    // Order ပိုင်ဆိုင်မှုစစ်ဆေးရန်
    private boolean verifyOrderOwnership(int orderId) {
        int currentUserId = UserSession.getInstance().getUserId();
        if (currentUserId == -1) {
            return false;
        }
        String query = "SELECT user_id FROM userorder WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("user_id") == currentUserId;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    private void closeWindowSilently() {
        try {
            if (currentStage != null) {
                currentStage.close();
            } else if (orderIdLabel != null && orderIdLabel.getScene() != null) {
                Stage stage = (Stage) orderIdLabel.getScene().getWindow();
                if (stage != null) stage.close();
            }
        } catch (Exception e) {}
    }

    public void setOrderDetails(int orderId, String items, String restaurantName,
                                String address, String phone, double subtotal,
                                double deliveryFee, double totalAmount) {

        if (!verifyOrderOwnership(orderId)) {
            closeWindowSilently();
            return;
        }

        currentOrderId = orderId;
        currentItems = items;
        currentRestaurantName = restaurantName;
        currentAddress = address;
        currentPhone = phone;
        currentSubtotal = subtotal;
        currentDeliveryFee = deliveryFee;
        currentTotalAmount = totalAmount;

        orderIdLabel.setText("#" + orderId);

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        orderDateLabel.setText(now.format(formatter));

        orderStatusLabel.setText("WAITING");
        orderStatusLabel.setTextFill(Color.web("#f39c12"));

        restaurantNameLabel.setText(restaurantName);

        String[] itemList = items.split(", ");
        StringBuilder formattedItems = new StringBuilder();
        for (String item : itemList) {
            formattedItems.append("• ").append(item).append("\n");
        }
        itemsTextArea.setText(formattedItems.toString());

        addressLabel.setText(address);
        phoneLabel.setText(phone);

        double st = subtotal ;
        subtotalLabel.setText(String.format("%,.0f Ks", st));
        deliveryFeeLabel.setText(String.format("%,.0f Ks", deliveryFee));
        double total = totalAmount;
        totalLabel.setText(String.format("%,.0f Ks", total));

        loadRejectReason(orderId);
    }

    public void setOrderDetailsWithStatus(int orderId, String items, String restaurantName,
                                          String address, String phone, double subtotal,
                                          double deliveryFee, double totalAmount, String status) {


        if (!verifyOrderOwnership(orderId)) {
            closeWindowSilently();
            return;
        }

        double actualSubtotal = subtotal;
        if (Math.abs(subtotal - totalAmount) < 0.01 && deliveryFee > 0) {
            actualSubtotal = totalAmount - deliveryFee;
        }
        if (actualSubtotal > totalAmount) {
            actualSubtotal = totalAmount - deliveryFee;
        }

        currentOrderId = orderId;
        currentItems = items;
        currentRestaurantName = restaurantName;
        currentAddress = address;
        currentPhone = phone;
        currentSubtotal = actualSubtotal;
        currentDeliveryFee = deliveryFee;
        currentTotalAmount = totalAmount;

        orderIdLabel.setText("#" + orderId);

        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");
        orderDateLabel.setText(now.format(formatter));

        this.orderStatus = status;


        String displayStatus = (status == null || status.isEmpty()) ? "WAITING" : status.toUpperCase();
        if ("VERIFIED".equalsIgnoreCase(displayStatus)) {
            displayStatus = "WAITING";
        }
        orderStatusLabel.setText(displayStatus);


        if ("CONFIRMED".equalsIgnoreCase(status)) {
            orderStatusLabel.setTextFill(Color.web("#27ae60"));
        } else if ("WAITING".equalsIgnoreCase(status) || "VERIFIED".equalsIgnoreCase(status)) {
            orderStatusLabel.setTextFill(Color.web("#f39c12"));
        } else if ("REJECTED".equalsIgnoreCase(status)) {
            orderStatusLabel.setTextFill(Color.web("#e74c3c"));
        } else {
            orderStatusLabel.setTextFill(Color.web("#f39c12"));
        }

        restaurantNameLabel.setText(restaurantName);

        String[] itemList = items.split(", ");
        StringBuilder formattedItems = new StringBuilder();
        for (String item : itemList) {
            formattedItems.append("• ").append(item).append("\n");
        }
        itemsTextArea.setText(formattedItems.toString());

        addressLabel.setText(address);
        phoneLabel.setText(phone);

        double st = subtotal - deliveryFee;
        subtotalLabel.setText(String.format("%,.0f Ks", st));
        deliveryFeeLabel.setText(String.format("%,.0f Ks", deliveryFee));
        double total = totalAmount - deliveryFee;
        totalLabel.setText(String.format("%,.0f Ks", total));

        loadRejectReason(orderId);

        if ("rejected".equalsIgnoreCase(status)) {
            showRejectReason();
            if (backToCartButton != null) {
                backToCartButton.setVisible(true);
                backToCartButton.setManaged(true);
            }
        }
    }

    private void loadRejectReason(int orderId) {
        String query = "SELECT reject_reason FROM userorder WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setInt(1, orderId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                String reason = rs.getString("reject_reason");
                if (reason != null && !reason.isEmpty() && rejectReasonLabel != null) {
                    rejectReasonLabel.setText(reason);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showRejectReason() {
        if (rejectReasonBox != null) {
            rejectReasonBox.setVisible(true);
            rejectReasonBox.setManaged(true);
            orderStatusLabel.setText("REJECTED");
            orderStatusLabel.setTextFill(Color.web("#e74c3c"));
        }
    }

    private void handleBackToCart() {
        loadRestaurantLocation();
        List<RejectedOrderItem> items = parseOrderItems();
        openCartWithRejectedItems(items);
    }

    private List<RejectedOrderItem> parseOrderItems() {
        List<RejectedOrderItem> items = new ArrayList<>();
        if (currentItems == null || currentItems.isEmpty()) return items;
        String[] itemArray = currentItems.split(", ");
        for (String itemStr : itemArray) {
            try {
                String name = itemStr;
                int quantity = 1;
                if (itemStr.contains(" x")) {
                    String[] parts = itemStr.split(" x");
                    name = parts[0];
                    quantity = Integer.parseInt(parts[1].trim());
                } else if (itemStr.toLowerCase().contains("x")) {
                    int xIndex = itemStr.toLowerCase().indexOf('x');
                    name = itemStr.substring(0, xIndex).trim();
                    String qtyPart = itemStr.substring(xIndex + 1).trim();
                    quantity = Integer.parseInt(qtyPart);
                }
                items.add(new RejectedOrderItem(name, quantity));
            } catch (Exception e) {}
        }
        return items;
    }

    private void loadRestaurantLocation() {
        String query = "SELECT rlat, rlng, city FROM restaurant_list WHERE res_name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, currentRestaurantName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                restaurantLat = rs.getDouble("rlat");
                restaurantLng = rs.getDouble("rlng");
                currentRestaurantCity = rs.getString("city");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private List<MenuItem> loadRestaurantMenu() {
        List<MenuItem> menuItems = new ArrayList<>();
        String query = "SELECT did, restaurant_id, dname, dprice, dtype, dphoto " +
                "FROM addmenu WHERE restaurant_id = (SELECT id FROM restaurant_list WHERE res_name = ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, currentRestaurantName);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                MenuItem menu = new MenuItem(
                        rs.getInt("did"), 0, currentRestaurantName,
                        rs.getString("dname"), rs.getDouble("dprice"),
                        rs.getString("dtype"), rs.getString("dphoto"),
                        restaurantLat, restaurantLng
                );
                menuItems.add(menu);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return menuItems;
    }

    private void openCartWithRejectedItems(List<RejectedOrderItem> items) {
        try {
            List<MenuItem> menuItems = loadRestaurantMenu();
            List<CartItem> cartItemsList = new ArrayList<>();
            for (RejectedOrderItem orderItem : items) {
                MenuItem matchingMenuItem = menuItems.stream()
                        .filter(m -> m.getName().equalsIgnoreCase(orderItem.getName()))
                        .findFirst().orElse(null);
                if (matchingMenuItem != null) {
                    cartItemsList.add(new CartItem(matchingMenuItem, orderItem.getQuantity()));
                }
            }
            if (cartItemsList.isEmpty()) return;
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/Cart.fxml"));
            Parent root = loader.load();
            CartController cartController = loader.getController();
            ObservableList<CartItem> observableCartItems = javafx.collections.FXCollections.observableArrayList(cartItemsList);
            cartController.setCartItems(observableCartItems);
            if (currentAddress != null && !currentAddress.isEmpty()) {
                cartController.setDeliveryAddress(currentAddress);
            }
            if (currentPhone != null && !currentPhone.isEmpty()) {
                cartController.setDeliveryPhone(currentPhone);
            }
            Stage cartStage = new Stage();
            cartStage.setTitle("Shopping Cart - Edit Rejected Order");
            cartStage.setScene(new Scene(root));
            cartStage.setMaximized(true);
            cartStage.show();
            closeWindowSilently();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void openFoodReviewForm() {
        openReviewForm("Food Review", "🍔 Please rate the food quality, taste, and presentation");
    }

    @FXML
    private void openDeliveryReviewForm() {
        openReviewForm("Delivery Review", "🚚 Please rate the delivery speed, packaging, and service");
    }

    private int getRestaurantIdByName(String restaurantName) {
        String query = "SELECT id FROM restaurant_list WHERE res_name = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, restaurantName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt("id");
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    private void openReviewForm(String reviewType, String promptMessage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/feedback_form.fxml"));
            Parent feedbackRoot = loader.load();
            FeedbackController feedbackController = loader.getController();
            int restaurantId = getRestaurantIdByName(currentRestaurantName);
            feedbackController.setOrderDetailsForFeedback(
                    currentOrderId, currentRestaurantName, currentTotalAmount,
                    orderStatus != null ? orderStatus : "WAITING",
                    reviewType, promptMessage, restaurantId
            );
            Stage reviewStage = new Stage();
            reviewStage.setTitle(reviewType);
            reviewStage.setScene(new Scene(feedbackRoot));
            reviewStage.setResizable(false);
            reviewStage.initModality(Modality.APPLICATION_MODAL);
            reviewStage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private static class RejectedOrderItem {
        private String name;
        private int quantity;
        public RejectedOrderItem(String name, int quantity) {
            this.name = name;
            this.quantity = quantity;
        }
        public String getName() { return name; }
        public int getQuantity() { return quantity; }
    }
}