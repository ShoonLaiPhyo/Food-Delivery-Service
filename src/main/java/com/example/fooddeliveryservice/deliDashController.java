
package com.example.fooddeliveryservice;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;

import java.io.File;
import java.io.InputStream;
import java.util.Optional;
import javafx.scene.control.ButtonType;
import javafx.scene.text.Text;
import javafx.scene.shape.Circle;
import javafx.scene.paint.Color;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class deliDashController implements Initializable {

    @FXML private AnchorPane dashboard;

    // Welcome section components
    @FXML private Text welcomePrefixText;
    @FXML private Text welcomeNameText;
    @FXML private Text welcomeMessageText;
    @FXML private Text welcomeEmoji;
    @FXML private Button backButton;

    // Sidebar components
    @FXML private Text userNameText;
    @FXML private Text userRoleText;
    @FXML private Text statusText;
    @FXML private ImageView profileImageView;
    @FXML private Circle statusCircle;
    @FXML private HBox statusBox;

    // Stats components
    @FXML private Text availableOrdersText;
    @FXML private Text completedTodayText;
    @FXML private Text totalEarningsText;

    // Guide section
    @FXML private Text guideStatusText;
    @FXML private Text guideOnlineText;
    @FXML private Text guideReadyText;

    // Date
    @FXML private Text dateText;

    private DeliveryPerson currentAgent;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println(" deliDashController initialized");

        if (profileImageView != null) {
            Circle clip = new Circle(46, 46, 46);
            profileImageView.setClip(clip);
        }

        setCurrentDate();

        // Get logged in agent
        currentAgent = DeliveryPerson.getCurrentAgent();

        if (currentAgent == null) {
            System.out.println("❌ No agent logged in!");
            showGuestView();
            return;
        }

        System.out.println(" Current agent: " + currentAgent.getName() + " (ID: " + currentAgent.getDeliPerId() + ")");

        // Load agent data and dashboard stats
        loadAgentData();
        loadDashboardStats();
    }

    private void setCurrentDate() {
        LocalDate currentDate = LocalDate.now();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy");
        String formattedDate = currentDate.format(formatter);

        if (dateText != null) {
            dateText.setText(formattedDate);
        }
    }


    @FXML
    private void goBack() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("deliDashboard.fxml"));
            Parent dashboardView = loader.load();
            if (backButton != null && backButton.getScene() != null) {
                backButton.getScene().setRoot(dashboardView);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void showGuestView() {
        Platform.runLater(() -> {
            if (userNameText != null) userNameText.setText("Guest");
            if (welcomeNameText != null) welcomeNameText.setText("Guest!");
            if (welcomeMessageText != null) welcomeMessageText.setText("Please log in to continue");
            if (welcomeEmoji != null) welcomeEmoji.setText("👋");

            if (profileImageView != null) profileImageView.setVisible(false);
            if (statusText != null) {
                statusText.setText("Offline");
                statusText.setFill(Color.RED);
            }
            if (statusCircle != null) statusCircle.setFill(Color.RED);
            if (guideOnlineText != null) {
                guideOnlineText.setText("Offline");
                guideOnlineText.setFill(Color.RED);
            }
            if (guideReadyText != null) guideReadyText.setText("- please log in");

            // Set default stats to 0
            if (availableOrdersText != null) availableOrdersText.setText("0");
            if (completedTodayText != null) completedTodayText.setText("0");
            if (totalEarningsText != null) totalEarningsText.setText("0 Ks");
        });
    }

    private void loadAgentData() {
        String sql = "SELECT name, is_ava, profile FROM delivery_person WHERE deliperId = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentAgent.getDeliPerId());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String name = rs.getString("name");
                int isAvailable = rs.getInt("is_ava");
                String profilePhotoPath = rs.getString("profile");

                System.out.println("📸 Database profile path: " + profilePhotoPath);

                final String imagePath = profilePhotoPath;

                Platform.runLater(() -> {
                    if (userNameText != null) userNameText.setText(name);
                    if (welcomeNameText != null) welcomeNameText.setText(name + "!");

                    loadProfilePicture(imagePath);

                    String timeOfDay = getTimeOfDay();
                    if (welcomeMessageText != null) {
                        welcomeMessageText.setText(timeOfDay + "! Ready for deliveries?");
                    }
                    updateStatus(isAvailable);
                });
            }

        } catch (SQLException e) {
            System.out.println("❌ Error loading agent data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadProfilePicture(String imagePath) {
        if (profileImageView == null) return;

        if (imagePath == null || imagePath.isEmpty()) {
            profileImageView.setVisible(false);
            System.out.println("❌ No profile path in database");
            return;
        }

        try {
            String fixedPath = imagePath;
            if (fixedPath.startsWith("/images/")) {
                String projectPath = System.getProperty("user.dir");
                fixedPath = projectPath + "/images/" + fixedPath.substring(8);
                fixedPath = fixedPath.replace("/", "\\");
            }

            File file = new File(fixedPath);
            System.out.println("📸 Trying to load: " + fixedPath);
            System.out.println("📸 File exists: " + file.exists());

            if (file.exists()) {
                Image image = new Image(file.toURI().toString(), 92, 92, true, true);
                profileImageView.setImage(image);
                profileImageView.setVisible(true);
                System.out.println("✅ Profile image loaded!");
            } else {
                profileImageView.setVisible(false);
                System.out.println("❌ File not found!");
            }
        } catch (Exception e) {
            profileImageView.setVisible(false);
            System.out.println("❌ Error loading image: " + e.getMessage());
        }
    }

    private String getTimeOfDay() {
        LocalTime now = LocalTime.now();
        int hour = now.getHour();

        if (hour < 12) return "Good morning";
        else if (hour < 17) return "Good afternoon";
        else return "Good evening";
    }

    private void updateStatus(int isAvailable) {
        Platform.runLater(() -> {
            if (isAvailable == 1) {
                if (statusText != null) {
                    statusText.setText("Online");
                    statusText.setFill(Color.GREEN);
                }
                if (statusCircle != null) statusCircle.setFill(Color.GREEN);
                if (guideOnlineText != null) {
                    guideOnlineText.setText("Online");
                    guideOnlineText.setFill(Color.GREEN);
                }
                if (guideReadyText != null) guideReadyText.setText("- ready to accept orders");
            } else {
                if (statusText != null) {
                    statusText.setText("Offline");
                    statusText.setFill(Color.RED);
                }
                if (statusCircle != null) statusCircle.setFill(Color.RED);
                if (guideOnlineText != null) {
                    guideOnlineText.setText("Offline");
                    guideOnlineText.setFill(Color.RED);
                }
                if (guideReadyText != null) guideReadyText.setText("- not accepting orders");
            }
        });
    }


    /**
     * Load dashboard statistics
     */
    private void loadDashboardStats() {
        new Thread(() -> {

            int unsettledCount = getUnsettledDeliveryCount();


            int todayCount = getTodayDeliveryCount();


            double unsettledEarnings = getUnsettledTotalEarnings();

            Platform.runLater(() -> {
                if (availableOrdersText != null) {
                    availableOrdersText.setText(String.valueOf(unsettledCount));
                }
                if (completedTodayText != null) {
                    completedTodayText.setText(String.valueOf(todayCount));
                }
                if (totalEarningsText != null) {
                    totalEarningsText.setText(String.format("%,.0f Ks", unsettledEarnings));
                }

                System.out.println("📊 Stats loaded - Unsettled: " + unsettledCount +
                        ", Today: " + todayCount +
                        ", Earnings: " + unsettledEarnings);
            });
        }).start();
    }

    private int getUnsettledDeliveryCount() {
        String sql =
                "SELECT COUNT(DISTINCT uo.id) as count " +
                        "FROM transactions t " +
                        "JOIN userorder uo ON t.userorder_id = uo.id " +
                        "WHERE t.agent_id = ? " +
                        "AND t.status = 'Delivered' " +
                        "AND NOT EXISTS (" +
                        "   SELECT 1 FROM agent_settlement_history h " +
                        "   WHERE h.agent_id = t.agent_id " +
                        "   AND FIND_IN_SET(uo.id, h.settled_order_ids) > 0" +
                        ")";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentAgent.getDeliPerId());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count");
            }

        } catch (SQLException e) {
            System.out.println("❌ Error getting unsettled count: " + e.getMessage());
        }

        return 0;
    }

    private int getTodayDeliveryCount() {
        String sql =
                "SELECT COUNT(*) as count " +
                        "FROM transactions t " +
                        "JOIN userorder uo ON t.userorder_id = uo.id " +
                        "WHERE t.agent_id = ? " +
                        "AND t.status = 'Delivered' " +
                        "AND DATE(uo.order_date) = CURDATE()";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentAgent.getDeliPerId());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("count");
            }

        } catch (SQLException e) {
            System.out.println("❌ Error getting today count: " + e.getMessage());
        }

        return 0;
    }

    private double getUnsettledTotalEarnings() {
        String sql =
                "SELECT COALESCE(SUM(uo.deli_fee), 0) as total " +
                        "FROM transactions t " +
                        "JOIN userorder uo ON t.userorder_id = uo.id " +
                        "WHERE t.agent_id = ? " +
                        "AND t.status = 'Delivered' " +
                        "AND NOT EXISTS (" +
                        "   SELECT 1 FROM agent_settlement_history h " +
                        "   WHERE h.agent_id = t.agent_id " +
                        "   AND FIND_IN_SET(uo.id, h.settled_order_ids) > 0" +
                        ")";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentAgent.getDeliPerId());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getDouble("total");
            }

        } catch (SQLException e) {
            System.out.println("❌ Error getting unsettled earnings: " + e.getMessage());
        }

        return 0;
    }


    @FXML
    void deliwork(MouseEvent event) {
        System.out.println("Navigating to DeliWork");

        if (currentAgent == null) {
            showAlert("Error", "No agent logged in!", null, Alert.AlertType.ERROR);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("DeliOrder.fxml"));
            Parent root = loader.load();
            DeliOrderController agentController = loader.getController();
            agentController.setCurrentAgent(currentAgent);

            if (dashboard != null) {
                dashboard.getChildren().clear();
                dashboard.getChildren().add(root);
                AnchorPane.setTopAnchor(root, 0.0);
                AnchorPane.setBottomAnchor(root, 0.0);
                AnchorPane.setLeftAnchor(root, 0.0);
                AnchorPane.setRightAnchor(root, 0.0);
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load order details", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void showOrderHistory(MouseEvent event) {
        System.out.println("📋 Opening Order History in Dashboard...");

        if (currentAgent == null) {
            showAlert("Error", "No agent logged in!", null, Alert.AlertType.ERROR);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("order_history.fxml"));
            Parent root = loader.load();
            OrderHistoryController controller = loader.getController();
            controller.setCurrentAgent(currentAgent);

            if (dashboard != null) {
                dashboard.getChildren().clear();
                dashboard.getChildren().add(root);
                AnchorPane.setTopAnchor(root, 0.0);
                AnchorPane.setBottomAnchor(root, 0.0);
                AnchorPane.setLeftAnchor(root, 0.0);
                AnchorPane.setRightAnchor(root, 0.0);
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to open order history", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void updatemenu(MouseEvent event) {
        System.out.println("Navigating to My Profile");

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/AgentProfile.fxml"));
            Parent root = loader.load();
            AgentProfileController controller = loader.getController();
            if (currentAgent != null) {
                controller.setAgent(currentAgent);
                // ✅ Pass dashboard controller reference for callback
                controller.setDashboardController(this);
            }

            if (dashboard != null) {
                dashboard.getChildren().clear();
                dashboard.getChildren().add(root);
                AnchorPane.setTopAnchor(root, 0.0);
                AnchorPane.setBottomAnchor(root, 0.0);
                AnchorPane.setLeftAnchor(root, 0.0);
                AnchorPane.setRightAnchor(root, 0.0);
            }

        } catch (IOException e) {
            System.err.println("❌ Error loading AgentProfile.fxml: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Failed to load profile: " + e.getMessage(), null, Alert.AlertType.ERROR);
        }
    }


    @FXML
    void showComplaint(MouseEvent event) {
        System.out.println("📋 Opening Delivery Reviews in Dashboard...");

        if (currentAgent == null) {
            showAlert("Error", "No agent logged in!", null, Alert.AlertType.ERROR);
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("delivery_complaints.fxml"));
            Parent root = loader.load();
            DeliveryComplaintsController controller = loader.getController();
            controller.setCurrentAgent(currentAgent);

            if (dashboard != null) {
                dashboard.getChildren().clear();
                dashboard.getChildren().add(root);
                AnchorPane.setTopAnchor(root, 0.0);
                AnchorPane.setBottomAnchor(root, 0.0);
                AnchorPane.setLeftAnchor(root, 0.0);
                AnchorPane.setRightAnchor(root, 0.0);
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Failed to load delivery reviews", e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void logout(MouseEvent event) throws IOException {
        Stage currentStage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        currentStage.close();

        Stage newStage = new Stage();
        Parent root = FXMLLoader.load(getClass().getResource("/com/example/fooddeliveryservice/home.fxml"));
        Scene scene = new Scene(root);
        newStage.setScene(scene);
        newStage.setTitle("Food Delivery Service - Home");
        newStage.setMaximized(true);
        newStage.show();
    }

    @FXML
    void orderComplete(MouseEvent event) {
        System.out.println("✅ Order Complete button clicked");

        if (currentAgent == null) {
            showAlert("Error", "No agent logged in!", null, Alert.AlertType.ERROR);
            return;
        }

        Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmAlert.setTitle("Order Complete");
        confirmAlert.setHeaderText("Mark Order as Complete");
        confirmAlert.setContentText("Are you sure you want to set your status back to Available?");

        Optional<ButtonType> result = confirmAlert.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.OK) {
            updateAgentStatusToAvailable();
        }
    }

    private void updateAgentStatusToAvailable() {
        System.out.println("🔄 Updating agent status to Available...");

        String sql = "UPDATE delivery_person SET is_ava = 1 WHERE deliPerId = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentAgent.getDeliPerId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                System.out.println("✅ Agent status updated to Available in database");
                currentAgent.setIsAva(1);
                Platform.runLater(() -> {
                    updateStatus(1);
                    showSuccessAlert("✅ Status Updated",
                            "Your status is now Available.\nYou can accept new orders.");
                });

            } else {
                System.out.println("❌ Failed to update agent status");
                showAlert("Error", "Failed to update status. Please try again.", null, Alert.AlertType.ERROR);
            }

        } catch (SQLException e) {
            System.out.println("❌ SQL Error: " + e.getMessage());
            e.printStackTrace();
            showAlert("Error", "Database error: " + e.getMessage(), null, Alert.AlertType.ERROR);
        }
    }

    public void refreshProfileImage() {
        System.out.println("🔄 Refreshing profile image in dashboard...");
        if (currentAgent != null) {
            loadAgentData();  // Reload agent data including new profile photo
        }
    }

    private void showSuccessAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showAlert(String title, String header, String content, Alert.AlertType type) {
        Platform.runLater(() -> {
            Alert alert = new Alert(type);
            alert.setTitle(title);
            alert.setHeaderText(header);
            alert.setContentText(content);
            alert.showAndWait();
        });
    }
}
