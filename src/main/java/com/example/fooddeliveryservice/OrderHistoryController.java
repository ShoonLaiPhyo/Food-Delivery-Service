package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.web.WebView;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class OrderHistoryController implements Initializable {

    @FXML private Label agentNameLabel;
    @FXML private Label agentStatsLabel;
    @FXML private TextField searchField;
    @FXML private Button refreshBtn;
    @FXML private Label totalOrdersCardLabel;
    @FXML private Label totalEarningsLabel;
    @FXML private ListView<TransactionItem> historyListView;
    @FXML private Button closeBtn;

    private ObservableList<TransactionItem> historyList = FXCollections.observableArrayList();
    private DeliveryPerson currentAgent;
    private DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("📋 OrderHistoryController initializing...");
        setupListView();
        setupListeners();
    }

    public void setCurrentAgent(DeliveryPerson agent) {
        this.currentAgent = agent;
        System.out.println("✅ Agent set: " + (agent != null ? agent.getName() : "null"));

        if (agent != null) {
            if (agentNameLabel != null) {
                agentNameLabel.setText(agent.getName());
            }
            loadHistoryData();
            updateSummaryCards();
        }
    }

    private void setupListView() {
        historyListView.setStyle("-fx-background-color: transparent; -fx-border-color: transparent;");
        historyListView.setPadding(new Insets(5, 0, 5, 0));

        historyListView.setCellFactory(listView -> new ListCell<TransactionItem>() {
            @Override
            protected void updateItem(TransactionItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    setGraphic(createOrderCard(item));
                    setText(null);
                    setPadding(new Insets(5, 0, 5, 0));
                }
            }
        });
    }

    private VBox createOrderCard(TransactionItem item) {
        VBox card = new VBox(10);
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.08), 10, 0, 0, 2);");
        card.setPadding(new Insets(15));

        // Row 1: Transaction ID + Status + Date
        HBox headerRow = new HBox(10);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        Label idLabel = new Label("#" + item.getTransactionId());
        idLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: #2c3e50;");

        Label statusLabel = new Label(item.getStatus());
        statusLabel.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-background-radius: 12; -fx-padding: 2 10 2 10; -fx-font-size: 11px; -fx-font-weight: bold;");

        Label dateLabel = new Label();
        if (item.getAssignedDate() != null) {
            dateLabel.setText(item.getAssignedDate().format(dateFormatter));
        } else {
            dateLabel.setText("-");
        }
        dateLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 11px;");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        headerRow.getChildren().addAll(idLabel, statusLabel, spacer, dateLabel);

        // Row 2: Restaurant Name
        HBox restaurantRow = new HBox(8);
        restaurantRow.setAlignment(Pos.CENTER_LEFT);
        Label restaurantIcon = new Label("🏪");
        Label restaurantLabel = new Label(item.getRestaurantName());
        restaurantLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        restaurantRow.getChildren().addAll(restaurantIcon, restaurantLabel);

        // Row 3: Item Name + Quantity
        HBox itemRow = new HBox(8);
        itemRow.setAlignment(Pos.CENTER_LEFT);
        Label itemIcon = new Label("🍽️");
        Label itemLabel = new Label(item.getItemName() + " x" + item.getQuantity());
        itemLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #34495e;");
        itemRow.getChildren().addAll(itemIcon, itemLabel);

        // Row 4: Customer Info (Address + Phone)
        VBox customerBox = new VBox(3);
        HBox addressRow = new HBox(8);
        addressRow.setAlignment(Pos.CENTER_LEFT);
        Label addressIcon = new Label("📍");
        Label addressLabel = new Label(item.getAddress() != null ? item.getAddress() : "No address");
        addressLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        addressRow.getChildren().addAll(addressIcon, addressLabel);

        HBox phoneRow = new HBox(8);
        phoneRow.setAlignment(Pos.CENTER_LEFT);
        Label phoneIcon = new Label("📞");
        Label phoneLabel = new Label(item.getPhone() != null ? item.getPhone() : "No phone");
        phoneLabel.setStyle("-fx-text-fill: #7f8c8d; -fx-font-size: 12px;");
        phoneRow.getChildren().addAll(phoneIcon, phoneLabel);

        customerBox.getChildren().addAll(addressRow, phoneRow);

        // Separator
        Separator separator = new Separator();
        separator.setStyle("-fx-background-color: #ecf0f1;");

        // Row 5: Pricing + Map Button
        HBox bottomRow = new HBox(15);
        bottomRow.setAlignment(Pos.CENTER_RIGHT);

        Button mapButton = new Button("🗺️ View Map");
        mapButton.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 15; -fx-padding: 5 15 5 15; -fx-cursor: hand; -fx-font-weight: bold;");
        mapButton.setOnAction(e -> showMapDialog(item));

        HBox priceBox = new HBox(20);
        priceBox.setAlignment(Pos.CENTER_RIGHT);

        VBox subtotalBox = new VBox(2);
        subtotalBox.setAlignment(Pos.CENTER_RIGHT);
        Label subtotalTitle = new Label("Subtotal");
        subtotalTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #95a5a6;");
        Label subtotalValue = new Label(String.format("%,d Ks", (int) item.getSubtotal()));
        subtotalValue.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");
        subtotalBox.getChildren().addAll(subtotalTitle, subtotalValue);

        VBox deliFeeBox = new VBox(2);
        deliFeeBox.setAlignment(Pos.CENTER_RIGHT);
        Label deliTitle = new Label("Delivery Fee");
        deliTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #95a5a6;");
        Label deliValue = new Label(String.format("%,d Ks", (int) item.getDeliFee()));
        deliValue.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #e67e22;");
        deliFeeBox.getChildren().addAll(deliTitle, deliValue);

        VBox totalBox = new VBox(2);
        totalBox.setAlignment(Pos.CENTER_RIGHT);
        Label totalTitle = new Label("Total");
        totalTitle.setStyle("-fx-font-size: 11px; -fx-text-fill: #95a5a6;");
        double totalAmount = item.getSubtotal() + item.getDeliFee();
        Label totalValue = new Label(String.format("%,d Ks", (int) totalAmount));
        totalValue.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #27ae60;");
        totalBox.getChildren().addAll(totalTitle, totalValue);

        priceBox.getChildren().addAll(subtotalBox, deliFeeBox, totalBox);

        Region priceSpacer = new Region();
        HBox.setHgrow(priceSpacer, Priority.ALWAYS);
        bottomRow.getChildren().addAll(priceSpacer, mapButton, priceBox);

        card.getChildren().addAll(headerRow, restaurantRow, itemRow, customerBox, separator, bottomRow);

        return card;
    }


    private double[] getCustomerLocationFromAddress(String address) throws Exception {
        if (address == null || address.trim().isEmpty()) {
            System.out.println("❌ Address is empty");
            return null;
        }

        System.out.println("📍 Geocoding customer address: " + address);

        double[] location = null;

        try {
            location = GeocodingUtil.getLatLng(address);
        } catch (Exception e) {
            System.out.println("⚠️ Geocoding error: " + e.getMessage());
        }

        // If geocoding fails, try with simplified address
        if (location == null) {
            System.out.println("🔄 Trying simplified address...");
            String simplifiedAddress = simplifyAddress(address);
            location = GeocodingUtil.getLatLng(simplifiedAddress);
        }

        // If still fails, use default fallback (Mandalay city center)
        if (location == null) {
            System.out.println("⚠️ Using fallback location (Mandalay city center)");
            // Mandalay city center coordinates
            location = new double[]{21.9588, 96.0891};
        }

        if (location != null) {
            System.out.println("✅ Final location: " + location[0] + ", " + location[1]);
        }

        return location;
    }

    private String simplifyAddress(String address) {
        // Remove street numbers, wards, etc. Keep only city/town name
        String simplified = address
                .replaceAll("\\d+(st|nd|rd|th)\\s+Street", "")  // Remove "42nd Street"
                .replaceAll("Street\\s*,?\\s*", "")
                .replaceAll("Ward\\s*,?\\s*", "")
                .trim();

        // If too short or empty, just use "Mandalay"
        if (simplified.isEmpty() || simplified.length() < 5) {
            simplified = "Mandalay, Myanmar";
        }

        System.out.println("   Simplified: '" + address + "' → '" + simplified + "'");
        return simplified;
    }

    /**
     * Get delivery person location from delivery_person table
     */
    private double[] getDeliveryPersonLocation() {
        if (currentAgent == null) {
            System.out.println("❌ currentAgent is null");
            return null;
        }

        String sql = "SELECT lat, lng FROM delivery_person WHERE deliperId = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentAgent.getDeliPerId());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                double lat = rs.getDouble("lat");
                double lng = rs.getDouble("lng");

                // Check if values are NULL
                if (rs.wasNull()) {
                    System.out.println("⚠️ lat/lng is NULL in database for agent ID: " + currentAgent.getDeliPerId());
                    return null;
                }

                System.out.println("📍 Agent location: lat=" + lat + ", lng=" + lng);

                if (lat != 0.0 || lng != 0.0) {
                    return new double[]{lat, lng};
                } else {
                    System.out.println("⚠️ lat/lng is (0,0) - might not be set");
                }
            } else {
                System.out.println("❌ No delivery person found with ID: " + currentAgent.getDeliPerId());
            }

        } catch (SQLException e) {
            System.out.println("❌ Database error: " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    private double calculateDistance(double lat1, double lon1, double lat2, double lon2) {
        final int R = 6371; // Earth's radius in km
        double latDistance = Math.toRadians(lat2 - lat1);
        double lonDistance = Math.toRadians(lon2 - lon1);
        double a = Math.sin(latDistance / 2) * Math.sin(latDistance / 2) +
                Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                        Math.sin(lonDistance / 2) * Math.sin(lonDistance / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return R * c;
    }

    private void showMapDialog(TransactionItem item) {
        Stage mapStage = new Stage();
        mapStage.initModality(Modality.APPLICATION_MODAL);
        mapStage.setTitle("📍 Delivery Map - Order #" + item.getTransactionId());
        mapStage.setMinWidth(800);
        mapStage.setMinHeight(600);

        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #2c3e50;");

        // Loading indicator
        VBox loadingBox = new VBox(10);
        loadingBox.setAlignment(Pos.CENTER);
        ProgressIndicator loadingIndicator = new ProgressIndicator();
        Label loadingLabel = new Label("🌍 Loading map...");
        loadingLabel.setStyle("-fx-text-fill: white;");
        loadingBox.getChildren().addAll(loadingIndicator, loadingLabel);
        root.setCenter(loadingBox);

        WebView webView = new WebView();

        // WebView error handling
        webView.getEngine().setOnError(event -> {
            System.out.println("WebView Error: " + event.getMessage());
            javafx.application.Platform.runLater(() -> {
                Label errorLabel = new Label("❌ WebView Error: " + event.getMessage());
                errorLabel.setStyle("-fx-text-fill: white;");
                root.setCenter(errorLabel);
            });
        });

        Thread loadThread = new Thread(() -> {
            try {
                System.out.println("\n=== Starting Map Loading ===");

                // Get locations (your existing code)
                double[] customerLocation = getCustomerLocationFromAddress(item.getAddress());
                double[] agentLocation = getDeliveryPersonLocation();

                System.out.println("Customer Location: " + (customerLocation != null ? customerLocation[0] + ", " + customerLocation[1] : "NULL"));
                System.out.println("Agent Location: " + (agentLocation != null ? agentLocation[0] + ", " + agentLocation[1] : "NULL"));

                if (customerLocation == null || agentLocation == null) {
                    javafx.application.Platform.runLater(() -> {
                        showErrorDialog(root, "❌ Location not found");
                    });
                    return;
                }

                double distance = calculateDistance(
                        customerLocation[0], customerLocation[1],
                        agentLocation[0], agentLocation[1]
                );

                // Generate HTML map with HTTPS resources
                String htmlMap = generateMapHtmlFixed(
                        customerLocation[0], customerLocation[1],
                        agentLocation[0], agentLocation[1],
                        distance,
                        item.getAddress()
                );

                System.out.println("HTML length: " + htmlMap.length());
                System.out.println("HTML preview (first 500 chars): " + htmlMap.substring(0, Math.min(500, htmlMap.length())));

                javafx.application.Platform.runLater(() -> {
                    webView.getEngine().loadContent(htmlMap);
                    root.setCenter(webView);
                });

            } catch (Exception e) {
                e.printStackTrace();
                javafx.application.Platform.runLater(() -> {
                    showErrorDialog(root, "❌ Error: " + e.getMessage());
                });
            }
        });
        loadThread.setDaemon(true);
        loadThread.start();

        Scene scene = new Scene(root);
        mapStage.setScene(scene);
        mapStage.show();
    }

    // NEW: Fixed HTML map with HTTPS and better compatibility
    private String generateMapHtmlFixed(double customerLat, double customerLng, double agentLat, double agentLng, double distance, String address) {
        String distanceText = String.format("%.2f km", distance);
        String safeAddress = address != null ? address.replace("'", "\\'").replace("\"", "&quot;") : "";

        String agentLatStr = String.format("%.8f", agentLat);
        String agentLngStr = String.format("%.8f", agentLng);
        String customerLatStr = String.format("%.8f", customerLat);
        String customerLngStr = String.format("%.8f", customerLng);

        // Simple string concatenation (ဒီနည်းက Java အားလုံးမှာ အလုပ်လုပ်တယ်)
        String html =
                "<!DOCTYPE html>\n" +
                        "<html>\n" +
                        "<head>\n" +
                        "    <meta charset=\"UTF-8\">\n" +
                        "    <title>Delivery Map</title>\n" +
                        "    <link rel=\"stylesheet\" href=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.css\" />\n" +
                        "    <script src=\"https://unpkg.com/leaflet@1.9.4/dist/leaflet.js\"></script>\n" +
                        "    <style>\n" +
                        "        #map { height: 100vh; width: 100%; }\n" +
                        "        .info-panel { position: absolute; bottom: 20px; left: 20px; right: 20px; background: rgba(0,0,0,0.85); color: white; padding: 12px 20px; border-radius: 12px; z-index: 1000; display: flex; justify-content: space-between; align-items: center; flex-wrap: wrap; }\n" +
                        "        .distance-box { background: #27ae60; padding: 8px 16px; border-radius: 25px; font-weight: bold; }\n" +
                        "        .address-box { opacity: 0.9; font-size: 12px; max-width: 300px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }\n" +
                        "    </style>\n" +
                        "</head>\n" +
                        "<body>\n" +
                        "    <div id=\"map\"></div>\n" +
                        "    <div class=\"info-panel\">\n" +
                        "        <span>🚴 Delivery → 🏠 Customer</span>\n" +
                        "        <span class=\"distance-box\">📏 " + distanceText + "</span>\n" +
                        "        <span class=\"address-box\" title=\"" + safeAddress + "\">📮 " + safeAddress + "</span>\n" +
                        "    </div>\n" +
                        "    <script>\n" +
                        "        var agentLat = " + agentLatStr + ";\n" +
                        "        var agentLng = " + agentLngStr + ";\n" +
                        "        var customerLat = " + customerLatStr + ";\n" +
                        "        var customerLng = " + customerLngStr + ";\n" +
                        "        var address = '" + safeAddress + "';\n" +
                        "        var map = L.map('map').setView([(agentLat+customerLat)/2, (agentLng+customerLng)/2], 14);\n" +
                        "        L.tileLayer('https://{s}.basemaps.cartocdn.com/light_all/{z}/{x}/{y}{r}.png', { attribution: '&copy; OpenStreetMap', subdomains: 'abcd', maxZoom: 19 }).addTo(map);\n" +
                        "        var agentIcon = L.divIcon({ html: '<div style=\"background-color:#3498db;width:32px;height:32px;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:18px;border:2px solid white;\">🚴</div>', iconSize: [32,32] });\n" +
                        "        var customerIcon = L.divIcon({ html: '<div style=\"background-color:#e74c3c;width:32px;height:32px;border-radius:50%;display:flex;align-items:center;justify-content:center;font-size:18px;border:2px solid white;\">🏠</div>', iconSize: [32,32] });\n" +
                        "        L.marker([agentLat, agentLng], { icon: agentIcon }).addTo(map).bindPopup('<b>🚴 Delivery Person</b>');\n" +
                        "        L.marker([customerLat, customerLng], { icon: customerIcon }).addTo(map).bindPopup('<b>🏠 Customer</b><br>' + address);\n" +
                        "        L.polyline([[agentLat, agentLng], [customerLat, customerLng]], { color: '#27ae60', weight: 4, dashArray: '8, 8' }).addTo(map);\n" +
                        "        map.fitBounds([[agentLat, agentLng], [customerLat, customerLng]], { padding: [50, 50] });\n" +
                        "    </script>\n" +
                        "</body>\n" +
                        "</html>";

        return html;
    }

    private void showErrorDialog(BorderPane root, String message) {
        VBox errorBox = new VBox(15);
        errorBox.setAlignment(Pos.CENTER);
        errorBox.setPadding(new Insets(20));

        Label errorLabel = new Label(message);
        errorLabel.setStyle("-fx-text-fill: white; -fx-wrap-text: true; -fx-font-size: 14px;");
        errorLabel.setMaxWidth(500);

        Button okBtn = new Button("OK");
        okBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-background-radius: 5; -fx-padding: 8 20;");
        okBtn.setOnAction(e -> ((Stage) errorBox.getScene().getWindow()).close());

        errorBox.getChildren().addAll(errorLabel, okBtn);
        root.setCenter(errorBox);
    }
    // ==================== DATA LOADING ====================

    private void loadHistoryData() {
        historyList.clear();
        if (currentAgent == null) return;

        String sql = "SELECT t.id, t.userorder_id, t.status, t.assigned_at, " +
                "u.itemName, u.resName, u.qua, u.total, u.address, u.phone, u.deli_fee " +
                "FROM transactions t " +
                "INNER JOIN userorder u ON t.userorder_id = u.id " +
                "WHERE t.agent_id = ? AND t.status = 'Delivered' " +
                "ORDER BY t.assigned_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentAgent.getDeliPerId());
            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                double totalAmount = rs.getDouble("total");
                double deliveryFee = rs.getDouble("deli_fee");
                double subtotal = totalAmount - deliveryFee;

                TransactionItem item = new TransactionItem(
                        rs.getInt("id"),
                        rs.getString("itemName"),
                        rs.getString("resName"),
                        rs.getInt("qua"),
                        subtotal,
                        rs.getString("address"),
                        rs.getString("phone"),
                        rs.getString("status"),
                        0.0, 0.0);

                item.setDeliFee(deliveryFee);

                Timestamp assignedAt = rs.getTimestamp("assigned_at");
                if (assignedAt != null) {
                    item.setAssignedDate(assignedAt.toLocalDateTime());
                }
                historyList.add(item);
                count++;
            }
            historyListView.setItems(historyList);
            System.out.println("✅ Loaded " + count + " delivered orders for agent ID: " + currentAgent.getDeliPerId());

        } catch (SQLException e) {
            System.err.println("❌ Error loading history: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateSummaryCards() {
        if (currentAgent == null) return;

        String sql = "SELECT COUNT(*) as total_orders, COALESCE(SUM(u.deli_fee), 0) as total_earnings " +
                "FROM transactions t INNER JOIN userorder u ON t.userorder_id = u.id " +
                "WHERE t.agent_id = ? AND t.status = 'Delivered'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, currentAgent.getDeliPerId());
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int totalOrders = rs.getInt("total_orders");
                double totalEarnings = rs.getDouble("total_earnings");

                totalOrdersCardLabel.setText(String.valueOf(totalOrders));
                totalEarningsLabel.setText(String.format("%,d Ks", (int) totalEarnings));
                agentStatsLabel.setText(String.format("📦 %d orders | 💰 %,d Ks earned",
                        totalOrders, (int) totalEarnings));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void setupListeners() {
        searchField.textProperty().addListener((obs, old, val) -> filterData());
        refreshBtn.setOnAction(e -> {
            searchField.clear();
            loadHistoryData();
            updateSummaryCards();
        });
        closeBtn.setOnAction(e -> ((Stage) closeBtn.getScene().getWindow()).close());
    }

    private void filterData() {
        String searchText = searchField.getText().toLowerCase().trim();
        if (searchText.isEmpty()) {
            historyListView.setItems(historyList);
            return;
        }

        ObservableList<TransactionItem> filtered = FXCollections.observableArrayList();
        for (TransactionItem item : historyList) {
            if (item.getRestaurantName().toLowerCase().contains(searchText) ||
                    item.getItemName().toLowerCase().contains(searchText) ||
                    String.valueOf(item.getTransactionId()).contains(searchText) ||
                    (item.getAddress() != null && item.getAddress().toLowerCase().contains(searchText))) {
                filtered.add(item);
            }
        }
        historyListView.setItems(filtered);
    }
}