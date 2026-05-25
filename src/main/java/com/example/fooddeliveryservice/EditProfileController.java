package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ResourceBundle;

public class EditProfileController implements Initializable {

    @FXML
    private TextField userNameField, userEmailField, userPhoneField;
    @FXML
    private TextField cityField;

    @FXML
    private Button saveButton, cancelButton, chooseImageButton;

    @FXML
    private ImageView profileImageView;

    @FXML
    private PasswordField passwordField;
    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label statusLabel;

    private User currentUser;
    private UserProfileController parentController;
    private File selectedImageFile;
    private static final String IMAGE_DIRECTORY = "/src/main/resources/images/";
//    C:\Usersuser\IdeaProjects\FoodDeliveryService\src\main\resources\images

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Make profile image circular
        Circle clip = new Circle(45, 45, 45);
        profileImageView.setClip(clip);

        // Create image directory if not exists
        File dir = new File(IMAGE_DIRECTORY);
        if (!dir.exists()) {
            dir.mkdirs();
        }

        // Set default image initially
        setDefaultProfileImage();
    }

    public void setUserData(User user) {
        this.currentUser = user;
        loadUserData();
    }

    public void setParentController(UserProfileController controller) {
        this.parentController = controller;
    }

    private void loadUserData() {
        if (currentUser != null) {
            userNameField.setText(currentUser.getUname() != null ? currentUser.getUname() : "");
            userEmailField.setText(currentUser.getUemail() != null ? currentUser.getUemail() : "");
            userPhoneField.setText(currentUser.getUphone() != null ? currentUser.getUphone() : "");
            cityField.setText(currentUser.getCity() != null ? currentUser.getCity() : "");
            loadProfilePicture();
        }
    }

    private void loadProfilePicture() {
        if (profileImageView == null || currentUser == null) {
            System.err.println("profileImageView or currentUser is null");
            return;
        }

        String path = currentUser.getProfilePicturePath();
        System.out.println("Loading profile picture from: " + path);

        if (path != null && !path.isEmpty()) {
            try {
                File file = new File(path);
                if (file.exists()) {
                    Image image = new Image(file.toURI().toString(), 90, 90, true, true);
                    profileImageView.setImage(image);
                    System.out.println("Image loaded successfully!");
                    return;
                } else {
                    System.out.println("File not found at: " + path);
                }
            } catch (Exception e) {
                System.err.println("Error loading image: " + e.getMessage());
            }
        }

        setDefaultProfileImage();
    }


    private void setDefaultProfileImage() {
        // Try multiple ways to load default image
        try {

            InputStream is = getClass().getResourceAsStream("/com/example/fooddeliveryservice/images/default-avatar.png");
            if (is != null) {
                Image image = new Image(is);
                profileImageView.setImage(image);
                System.out.println("Default image loaded from resources");
                return;
            }


            is = getClass().getResourceAsStream("images/default-avatar.png");
            if (is != null) {
                Image image = new Image(is);
                profileImageView.setImage(image);
                System.out.println("Default image loaded from relative path");
                return;
            }


            System.out.println("Default image not found, using placeholder");


        } catch (Exception e) {
            System.err.println("Could not load default image: " + e.getMessage());
        }
    }

    @FXML
    private void handleChooseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Choose Profile Picture");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );

        Stage stage = (Stage) chooseImageButton.getScene().getWindow();
        File file = fileChooser.showOpenDialog(stage);

        if (file != null) {
            try {
                Image image = new Image(file.toURI().toString());
                profileImageView.setImage(image);
                selectedImageFile = file;
                statusLabel.setText("Image selected. Click Save.");
                statusLabel.setStyle("-fx-text-fill: green;");
                System.out.println("Selected image: " + file.getAbsolutePath()); // Debug
            } catch (Exception e) {
                statusLabel.setText("Error loading image: " + e.getMessage());
                statusLabel.setStyle("-fx-text-fill: red;");
                e.printStackTrace();
            }
        }
    }



    @FXML
    private void handleSave() {
        try {
            String name = userNameField.getText().trim();
            String email = userEmailField.getText().trim();
            String phone = userPhoneField.getText().trim();
            String password = passwordField.getText().trim();
            String city = cityField.getText().trim();
            String confirmPassword = confirmPasswordField.getText().trim();

            if (name.isEmpty() || email.isEmpty()) {
                statusLabel.setText("Name and Email are required!");
                statusLabel.setStyle("-fx-text-fill: red;");
                return;
            }

            // Check if user wants to change password
            boolean isPasswordChanged = !password.isEmpty() || !confirmPassword.isEmpty();

            if (isPasswordChanged) {
                if (password.isEmpty() || confirmPassword.isEmpty()) {
                    statusLabel.setText("Please fill both password fields!");
                    statusLabel.setStyle("-fx-text-fill: red;");
                    return;
                }
                if (!password.equals(confirmPassword)) {
                    statusLabel.setText("Passwords do not match!");
                    statusLabel.setStyle("-fx-text-fill: red;");
                    return;
                }
                if (password.length() < 5) {
                    statusLabel.setText("Password must be at least 5 characters!");
                    statusLabel.setStyle("-fx-text-fill: red;");
                    return;
                }
            }


            String imagePath = currentUser.getProfilePicturePath();
            if (selectedImageFile != null) {
                imagePath = saveProfileImage(selectedImageFile, currentUser.getUid());
                System.out.println("New image saved to: " + imagePath);
            }

            // Update database
            boolean updated;
            if (isPasswordChanged) {
                updated = UserDAO.updateUserWithPictureAndPassword(
                        currentUser.getUid(), name, email, phone, imagePath, password,city
                );
            } else {
                updated = UserDAO.updateUserWithoutPassword(
                        currentUser.getUid(), name, email, phone, imagePath,city
                );
            }

            if (updated) {
                // Update current user object
                currentUser.setUname(name);
                currentUser.setUemail(email);
                currentUser.setUphone(phone);
                currentUser.setProfilePicturePath(imagePath);
                if (isPasswordChanged) {
                    currentUser.setUpassword(password);
                }


                UserSession.getInstance().setCurrentUser(currentUser);

                if (parentController != null) {
                    parentController.refreshProfile();  // Call refresh method
                }

                statusLabel.setText("Profile updated successfully!");
                statusLabel.setStyle("-fx-text-fill: green;");

                passwordField.clear();
                confirmPasswordField.clear();

                // Close after 1.5 seconds
                new Thread(() -> {
                    try {
                        Thread.sleep(1500);
                        javafx.application.Platform.runLater(() -> {
                            Stage stage = (Stage) saveButton.getScene().getWindow();
                            stage.close();
                        });
                    } catch (InterruptedException e) {}
                }).start();
            } else {
                statusLabel.setText("Update failed!");
                statusLabel.setStyle("-fx-text-fill: red;");
            }
        } catch (Exception e) {
            statusLabel.setText("Error: " + e.getMessage());
            statusLabel.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        }
    }

    private String saveProfileImage(File sourceFile, int userId) {
        try {
            String extension = getFileExtension(sourceFile.getName());
            String fileName = "user_" + userId + "_" + System.currentTimeMillis() + "." + extension;

            // ✅ Direct save to project root/images folder (simpler)
            String projectDir = System.getProperty("user.dir");
            File destDir = new File(projectDir, "/src/main/resources/images/");

            if (!destDir.exists()) {
                destDir.mkdirs();
            }

            File destFile = new File(destDir, fileName);
            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);

            // ✅ Save absolute path
            String savedPath = destFile.getAbsolutePath();
            System.out.println("Image saved to: " + savedPath);

            return savedPath;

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
    private void handleCancel() {
        Stage stage = (Stage) cancelButton.getScene().getWindow();
        stage.close();
    }
}