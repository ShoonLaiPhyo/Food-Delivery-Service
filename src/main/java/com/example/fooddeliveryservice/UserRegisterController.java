package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.ListView;
import javafx.scene.control.ListCell;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.geometry.Point2D;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class UserRegisterController {

    @FXML
    private TextField uname;
    @FXML
    private TextField uemail;
    @FXML
    private TextField uphnumber;
    @FXML
    private TextField cityField;
    @FXML
    private PasswordField upassword;
    @FXML
    private PasswordField confirmPassword;
    @FXML
    private Label resultLabel;
    @FXML
    private Label passwordStrengthLabel;
    @FXML
    private ImageView profileImageView;
    @FXML
    private Button chooseImageBtn;

    private File selectedImageFile;
    private static final String IMAGE_DIRECTORY = "src/main/resources/images/";


    private Popup suggestionPopup;
    private ListView<String> suggestionList;
    private static final String SUGGEST_DOMAIN = "@gmail.com";

    @FXML
    public void initialize() {
        setupEmailAutocomplete();
        upassword.textProperty().addListener((obs, oldVal, newVal) -> {
            checkPasswordStrength(newVal);
        });
    }

    private void setupEmailAutocomplete() {
        suggestionPopup = new Popup();
        VBox popupContent = new VBox();
        popupContent.setStyle("-fx-background-color: white; -fx-background-radius: 5; -fx-border-color: #ccc; -fx-border-radius: 5; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.2), 5, 0, 0, 2);");
        popupContent.setPrefWidth(200);

        suggestionList = new ListView<>();
        suggestionList.setPrefHeight(150);
        suggestionList.setStyle("-fx-background-color: white;");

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

        suggestionList.setOnMouseClicked(event -> {
            String selected = suggestionList.getSelectionModel().getSelectedItem();
            if (selected != null) {
                applySuggestion(selected);
                suggestionPopup.hide();
            }
        });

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

        uemail.textProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && newVal.contains("@")) {
                showSuggestion();
            } else {
                suggestionPopup.hide();
            }
        });

        uemail.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (!newVal) {
                suggestionPopup.hide();
            }
        });
    }

    private void showSuggestion() {
        String currentText = uemail.getText();
        int atIndex = currentText.indexOf("@");

        if (atIndex > 0) {
            String typedPart = currentText.substring(atIndex);

            if (SUGGEST_DOMAIN.toLowerCase().startsWith(typedPart.toLowerCase())) {
                suggestionList.getItems().setAll(SUGGEST_DOMAIN);

                Point2D point = uemail.localToScreen(0, uemail.getHeight());
                suggestionPopup.show(uemail, point.getX(), point.getY());
                suggestionPopup.setAutoHide(true);
            } else {
                suggestionPopup.hide();
            }
        } else {
            suggestionPopup.hide();
        }
    }

    private void applySuggestion(String domain) {
        String currentText = uemail.getText();
        int atIndex = currentText.indexOf("@");

        if (atIndex > 0) {
            String username = currentText.substring(0, atIndex);
            uemail.setText(username + domain);
            uemail.positionCaret(uemail.getText().length());
        } else {
            uemail.setText(currentText + domain);
        }
    }

    private void checkPasswordStrength(String password) {
        if (password == null || password.isEmpty()) {
            passwordStrengthLabel.setText("");
            return;
        }

        int score = 0;
        StringBuilder feedback = new StringBuilder();

        if (password.length() >= 8) {
            score++;
        } else {
            feedback.append("• At least 8 characters\n");
        }

        if (password.matches(".*[A-Z].*")) {
            score++;
        } else {
            feedback.append("• Add uppercase letter\n");
        }

        if (password.matches(".*[a-z].*")) {
            score++;
        } else {
            feedback.append("• Add lowercase letter\n");
        }

        if (password.matches(".*\\d.*")) {
            score++;
        } else {
            feedback.append("• Add a number\n");
        }

        if (password.matches(".*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?].*")) {
            score++;
        } else {
            feedback.append("• Add special character (!@#$%^&*)\n");
        }

        String strengthText;
        String color;

        if (score <= 2) {
            strengthText = "⚠️ Weak Password";
            color = "#e74c3c";
        } else if (score <= 4) {
            strengthText = "⚡ Medium Password";
            color = "#f39c12";
        } else {
            strengthText = "✅ Strong Password";
            color = "#27ae60";
        }

        passwordStrengthLabel.setText(strengthText);
        passwordStrengthLabel.setStyle("-fx-text-fill: " + color + "; -fx-font-size: 11px;");

        if (score < 5 && !feedback.toString().isEmpty()) {
            Tooltip tooltip = new Tooltip("Password needs:\n" + feedback.toString());
            passwordStrengthLabel.setTooltip(tooltip);
        }
    }

    @FXML
    void onClick(MouseEvent event) {
        try {
            String name = uname.getText().trim();
            String email = uemail.getText().trim();
            String phone = uphnumber.getText().trim();
            String city = cityField.getText().trim();
            String password = upassword.getText().trim();
            String confirmPwd = confirmPassword.getText().trim();

            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                resultLabel.setText("Please fill all required fields!");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            if (!password.equals(confirmPwd)) {
                resultLabel.setText("Passwords do not match!");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            if (password.length() < 6) {
                resultLabel.setText("Password must be at least 6 characters!");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            if (!isStrongPassword(password)) {
                resultLabel.setText("Password is too weak! Use at least 8 chars with uppercase, lowercase, numbers!");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            if (!email.matches("^[A-Za-z0-9+_.-]+@(.+)$")) {
                resultLabel.setText("Invalid email format!");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            if (UserRegisterDAO.isEmailExists(email)) {
                resultLabel.setText("Email already registered!");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            if (!phone.isEmpty() && !phone.matches("\\d{10,11}")) {
                resultLabel.setText("Invalid phone number!");
                resultLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            String imagePath = null;
            if (selectedImageFile != null) {
                imagePath = saveProfileImage(selectedImageFile);
            }

            UserRegisterDAO.insert(name, email, phone,city, password, imagePath);

            resultLabel.setText("✅ Successfully Registered!");
            resultLabel.setStyle("-fx-text-fill: green;");

            uname.clear();
            uemail.clear();
            uphnumber.clear();
            cityField.clear();
            upassword.clear();
            confirmPassword.clear();
            profileImageView.setImage(null);
            passwordStrengthLabel.setText("");

            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    javafx.application.Platform.runLater(() -> {
                        Stage stage = (Stage) uname.getScene().getWindow();
                        stage.close();
                    });
                } catch (InterruptedException e) {}
            }).start();

        } catch (Exception e) {
            resultLabel.setText("Registration Failed: " + e.getMessage());
            resultLabel.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        }
    }

    private boolean isStrongPassword(String password) {
        if (password.length() < 8) return false;
        if (!password.matches(".*[A-Z].*")) return false;
        if (!password.matches(".*[a-z].*")) return false;
        if (!password.matches(".*\\d.*")) return false;
        return true;
    }

    private String saveProfileImage(File sourceFile) {
        try {
            File dir = new File(IMAGE_DIRECTORY);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            String extension = getFileExtension(sourceFile.getName());
            String fileName = "user_" + System.currentTimeMillis() + "." + extension;
            File destFile = new File(IMAGE_DIRECTORY + fileName);

            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return destFile.getAbsolutePath();

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf(".");
        return lastDot > 0 ? fileName.substring(lastDot + 1) : "jpg";
    }

    @FXML
    private void handleChooseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Profile Picture");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        Stage stage = (Stage) chooseImageBtn.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            try {
                Image image = new Image(file.toURI().toString(), 100, 100, true, true);
                profileImageView.setImage(image);
                selectedImageFile = file;
                resultLabel.setText("Image selected!");
                resultLabel.setStyle("-fx-text-fill: green;");
            } catch (Exception e) {
                resultLabel.setText("Error loading image!");
                resultLabel.setStyle("-fx-text-fill: red;");
            }
        }
    }
}