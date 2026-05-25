package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.input.KeyCode;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.List;
import java.util.ResourceBundle;

public class UserLoginController implements Initializable {

    @FXML
    private TextField email;
    @FXML
    private PasswordField password;
    @FXML
    private Label resultLabel;
    @FXML
    private Button loginBtn;

    private HomeController homeController;
    private Popup suggestionPopup;
    private ListView<String> suggestionList;



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("✅ UserLoginController initialized");

        if (email == null) {
            System.err.println("❌ email field is null");
        } else {
            System.out.println("✅ email field injected");
            setupEmailAutocomplete();
        }



        if (password == null) {
            System.err.println("❌ password field is null");
        }

        if (resultLabel != null) {
            resultLabel.setText("");
        }

    }

    private void setupEmailAutocomplete() {
        // Create popup for suggestions
        suggestionPopup = new Popup();
        VBox popupContent = new VBox();
        popupContent.setStyle("-fx-background-color: white; -fx-background-radius: 5; -fx-border-color: #ccc; -fx-border-radius: 5; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");
        popupContent.setPrefWidth(200);

        suggestionList = new ListView<>();
        suggestionList.setPrefHeight(150);
        suggestionList.setStyle("-fx-background-color: white;");

        // Style for list items
        suggestionList.setCellFactory(lv -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle("-fx-padding: 8 10; -fx-font-size: 13px;");
                    setOnMouseEntered(e -> setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-padding: 8 10; -fx-font-size: 13px;"));
                    setOnMouseExited(e -> setStyle("-fx-padding: 8 10; -fx-font-size: 13px;"));
                }
            }
        });

        // Handle selection
        suggestionList.setOnMouseClicked(event -> {
            String selected = suggestionList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                applySuggestion(selected);
                suggestionPopup.hide();
            }
        });

        // Keyboard navigation
        suggestionList.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                String selected = suggestionList.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    applySuggestion(selected);
                    suggestionPopup.hide();
                }
            } else if (event.getCode() == KeyCode.ESCAPE) {
                suggestionPopup.hide();
            }
        });

        popupContent.getChildren().add(suggestionList);
        suggestionPopup.getContent().add(popupContent);

        // Listen to text changes
        email.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.contains("@")) {
                String[] parts = newVal.split("@");
                if (parts.length > 0 && parts[0] != null) {
                    showSuggestions();
                } else {
                    suggestionPopup.hide();
                }
            } else if (newVal != null && !newVal.isEmpty() && !newVal.contains("@")) {
                // Show suggestions when typing (optional)
                // showUsernameSuggestions();
            } else {
                suggestionPopup.hide();
            }
        });
    }

    private void showSuggestions() {
        String currentText = email.getText();
        int atIndex = currentText.indexOf("@");

        if (atIndex >= 0) {
            // Always show only gmail suggestion
            suggestionList.getItems().setAll("@gmail.com");

            Point2D point = email.localToScreen(0, email.getHeight());
            suggestionPopup.show(email, point.getX(), point.getY());
            suggestionPopup.setAutoHide(true);
        } else {
            suggestionPopup.hide();
        }
    }

    private void applySuggestion(String domain) {
        String currentText = email.getText();
        int atIndex = currentText.indexOf("@");

        if (atIndex > 0) {
            String username = currentText.substring(0, atIndex);
            email.setText(username + domain);
            email.positionCaret(email.getText().length());
        } else {
            email.setText(currentText + domain);
        }
    }

    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
        System.out.println("✅ HomeController set");
    }

    @FXML
    private void login() {
        System.out.println("🔑 Login button clicked");

        if (email == null || password == null) {
            System.err.println("❌ Critical error: UI fields are null");
            if (resultLabel != null) {
                resultLabel.setText("System error - please restart");
            }
            return;
        }

        String emailText = email.getText().trim();
        String passwordText = password.getText().trim();

        System.out.println("📧 Email entered: " + emailText);

        if (emailText.isEmpty()) {
            resultLabel.setText("📧 Email is required!");
            return;
        }

        if (passwordText.isEmpty()) {
            resultLabel.setText("🔒 Password is required!");
            return;
        }

        if (loginBtn != null) {
            loginBtn.setText("Logging in...");
            loginBtn.setDisable(true);
        }

        User user = authenticateUser(emailText, passwordText);

        if (user != null) {
            UserSession.getInstance().setCurrentUser(user);
            System.out.println("✅ User logged in: " + user.getUname() + " (ID: " + user.getUid() + ")");

            Stage loginStage = (Stage) email.getScene().getWindow();
            loginStage.close();

            if (homeController != null) {
                homeController.closeHomePage();
            }

            openRestaurantMenu();
        } else {
            resultLabel.setText("❌ Invalid email or password");
            if (loginBtn != null) {
                loginBtn.setText("🍽️ Login");
                loginBtn.setDisable(false);
            }
        }
    }

    @FXML
    private void createAcc() {
        System.out.println("📝 Create Account clicked");
        openRegisterForm();
    }

    private void openRegisterForm() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("user-register.fxml"));
            Parent root = loader.load();

            Stage registerStage = new Stage();
            registerStage.setTitle("User Registration");
            registerStage.setScene(new Scene(root));
            registerStage.initModality(Modality.APPLICATION_MODAL);
            registerStage.initOwner(email.getScene().getWindow());
            registerStage.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot open registration form: " + e.getMessage());
        }
    }

    private User authenticateUser(String emailText, String passwordText) {
        String query = "SELECT uid, uname, uemail, uphone, upassword, profile_picture FROM user_resgister WHERE uemail = ? AND upassword = ?";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/deliverysystem", "root", "Shoon@1322003");
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, emailText);
            pstmt.setString(2, passwordText);

            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String profilePicture = rs.getString("profile_picture");
                System.out.println("🔍 Profile picture from DB: " + profilePicture);

                return new User(
                        rs.getInt("uid"),
                        rs.getString("uname"),
                        rs.getString("uemail"),
                        rs.getString("uphone"),
                        rs.getString("upassword"),
                        profilePicture
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void openRestaurantMenu() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("Restaurants.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Restaurant Menu");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Cannot open restaurant menu: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) email.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
