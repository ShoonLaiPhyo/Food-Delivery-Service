package com.example.fooddeliveryservice;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class AgentProfileController implements Initializable {

    @FXML private Label agentNameLabel;
    @FXML private Label agentStatusLabel;
    @FXML private Label agentIdLabel;
    @FXML private Label agentPhoneLabel;
    @FXML private Label agentEmailLabel;
    @FXML private Label agentAddressLabel;
    @FXML private Label statusMessageLabel;
    @FXML private Button refreshBtn;
    @FXML private Button backButton;
    @FXML private Button editButton;
    @FXML private Circle statusCircle;
    @FXML private ImageView profileImageView;
    @FXML private Button uploadPhotoButton;
    @FXML private Circle clipCircle;

    private DeliveryPerson currentAgent;
    private String currentProfilePhotoPath;

    private deliDashController dashboardController;


    public void setDashboardController(deliDashController controller) {
        this.dashboardController = controller;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {

        clipCircle.centerXProperty().bind(profileImageView.fitWidthProperty().divide(2));
        clipCircle.centerYProperty().bind(profileImageView.fitHeightProperty().divide(2));
        clipCircle.radiusProperty().bind(profileImageView.fitWidthProperty().divide(2));
        System.out.println("✅ AgentProfileController initialized");

        currentAgent = DeliveryPerson.getCurrentAgent();

        if (currentAgent != null) {
            System.out.println("✅ Agent from session: " + currentAgent.getName());
            loadFullAgentDetails();
        } else {
            showEmptyState();
        }

        setupRefreshButton();
        setupEditButton();

        if (uploadPhotoButton != null) {
            uploadPhotoButton.setOnAction(e -> uploadPhoto());
        }
    }


    private void setupEditButton() {
        if (editButton != null) {
            editButton.setOnAction(e -> openEditWindow());
        }
    }


    private void openEditWindow() {
        if (currentAgent == null) {
            showAlert("Error", "No agent data to edit.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/DeliPersonAdd.fxml"));
            Parent root = loader.load();

            // Get controller and pass data
            DeliveryPersonAddController controller = loader.getController();
            controller.setDeliveryPersonData(currentAgent);
            controller.setAgentProfileController(this);  // For callback

            // Create new window (MODAL)
            Stage editStage = new Stage();
            editStage.setTitle("Edit Delivery Person");
            editStage.setScene(new Scene(root));
            editStage.initModality(Modality.APPLICATION_MODAL);
            editStage.initOwner(editButton.getScene().getWindow());
            editStage.setResizable(false);

            // Show and wait
            editStage.showAndWait();

            // ✅ After edit window closes, just refresh this profile (no navigation)
            refreshProfileOnly();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot open edit form: " + e.getMessage());
        }
    }

    private void refreshProfileOnly() {
        loadFullAgentDetails();
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        if (statusMessageLabel != null) {
            statusMessageLabel.setText("✓ Profile updated at " + time);
        }
        showAlert("Success", "Profile updated successfully!");
    }


    public void refreshAfterEdit() {
        Platform.runLater(() -> {
            loadFullAgentDetails();
            String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
            if (statusMessageLabel != null) {
                statusMessageLabel.setText("✓ Profile updated at " + time);
            }
        });
    }

    @FXML
    void uploadPhoto() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Profile Photo");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        File selectedFile = fileChooser.showOpenDialog(uploadPhotoButton.getScene().getWindow());

        if (selectedFile != null) {
            currentProfilePhotoPath = selectedFile.getAbsolutePath();
            Image image = new Image(selectedFile.toURI().toString(), 100, 100, true, true);
            profileImageView.setImage(image);
            saveProfilePhoto(currentProfilePhotoPath);

            if (dashboardController != null) {
                dashboardController.refreshProfileImage();
            }
        }
    }

    private void saveProfilePhoto(String photoPath) {
        String sql = "UPDATE delivery_person SET profile = ? WHERE deliperId = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, photoPath);
            pstmt.setInt(2, currentAgent.getDeliPerId());
            int affected = pstmt.executeUpdate();

            if (affected > 0) {
                System.out.println("✅ Profile photo saved: " + photoPath);
                currentAgent.setProfilePhoto(photoPath);

                if (dashboardController != null) {
                    Platform.runLater(() -> dashboardController.refreshProfileImage());
                }

                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Profile photo updated successfully!");
                alert.showAndWait();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Failed to save photo");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
        }
    }

    public void setAgent(DeliveryPerson agent) {
        this.currentAgent = agent;
        loadFullAgentDetails();
    }

    private void loadFullAgentDetails() {
        String sql = "SELECT id, deliPerId, name, phone, email, address, lat, lng, password, is_ava, profile " +
                "FROM delivery_person WHERE deliPerId = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, currentAgent.getDeliPerId());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                int id = rs.getInt("id");
                int deliPerId = rs.getInt("deliPerId");
                String name = rs.getString("name");
                String phone = rs.getString("phone");
                String email = rs.getString("email");
                String address = rs.getString("address");
                String password = rs.getString("password");
                int isAva = rs.getInt("is_ava");
                String profilePhoto = rs.getString("profile");

                currentAgent = new DeliveryPerson(id, deliPerId, name, phone, email, address, password, isAva);
                currentAgent.setProfilePhoto(profilePhoto);

                displayAgentInfo(profilePhoto);

            } else {
                System.out.println("❌ Agent not found");
                showEmptyState();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showEmptyState();
        }
    }

    private void displayAgentInfo(String profilePhoto) {
        Platform.runLater(() -> {
            if (agentNameLabel != null) agentNameLabel.setText(currentAgent.getName());
            if (agentIdLabel != null) agentIdLabel.setText(String.valueOf(currentAgent.getDeliPerId()));
            if (agentPhoneLabel != null) agentPhoneLabel.setText(currentAgent.getPhone());
            if (agentEmailLabel != null) agentEmailLabel.setText(currentAgent.getEmail());
            if (agentAddressLabel != null) agentAddressLabel.setText(currentAgent.getAddress());

            if (agentStatusLabel != null && statusCircle != null) {
                int isAva = currentAgent.getIsAva();
                if (isAva == 1) {
                    agentStatusLabel.setText("Available");
                    agentStatusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    statusCircle.setFill(javafx.scene.paint.Color.GREEN);
                } else {
                    agentStatusLabel.setText("Not Available");
                    agentStatusLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    statusCircle.setFill(javafx.scene.paint.Color.RED);
                }
            }

            loadProfilePicture(profilePhoto);
        });
    }

    private void loadProfilePicture(String profilePhoto) {
        if (profileImageView == null) return;

        if (profilePhoto == null || profilePhoto.isEmpty()) {
            setDefaultProfilePicture();
            return;
        }

        try {
            File file = new File(profilePhoto);
            if (file.exists()) {
                Image image = new Image(file.toURI().toString(), 90, 90, true, true);
                profileImageView.setImage(image);
                profileImageView.setFitHeight(90);
                profileImageView.setFitWidth(90);
                profileImageView.setPreserveRatio(true);
            } else {
                setDefaultProfilePicture();
            }
        } catch (Exception e) {
            setDefaultProfilePicture();
        }
    }

    private void setDefaultProfilePicture() {
        String defaultPath = "/com/example/fooddeliveryservice/images/default-avatar.png";
        try {
            java.io.InputStream is = getClass().getResourceAsStream(defaultPath);
            if (is != null) {
                Image image = new Image(is, 90, 90, true, true);
                profileImageView.setImage(image);
                profileImageView.setFitHeight(90);
                profileImageView.setFitWidth(90);
                profileImageView.setPreserveRatio(true);
            } else {
                profileImageView.setImage(null);
            }
        } catch (Exception e) {
            profileImageView.setImage(null);
        }
    }

    private void showEmptyState() {
        Platform.runLater(() -> {
            if (agentNameLabel != null) agentNameLabel.setText("No Agent");
            if (agentIdLabel != null) agentIdLabel.setText("-");
            if (agentPhoneLabel != null) agentPhoneLabel.setText("-");
            if (agentEmailLabel != null) agentEmailLabel.setText("-");
            if (agentAddressLabel != null) agentAddressLabel.setText("Please log in");
            if (agentStatusLabel != null) {
                agentStatusLabel.setText("Offline");
                agentStatusLabel.setStyle("-fx-text-fill: red;");
            }
            if (statusCircle != null) statusCircle.setFill(javafx.scene.paint.Color.RED);
            setDefaultProfilePicture();
        });
    }

    private void setupRefreshButton() {
        if (refreshBtn != null) {
            refreshBtn.setOnAction(e -> {
                loadFullAgentDetails();
                String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
                if (statusMessageLabel != null) {
                    statusMessageLabel.setText("✓ Profile refreshed at " + time);
                }
            });
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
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
}