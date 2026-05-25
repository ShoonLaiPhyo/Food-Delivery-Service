package com.example.fooddeliveryservice;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Circle;
import javafx.scene.text.Text;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.ResourceBundle;

public class UserProfileController implements Initializable {

    @FXML
    private Text userIdText, userNameText, userEmailText, userFullNameText;

    @FXML
    private Text userEmailDetailText, userPhoneText, userPasswordText,userCity;

    @FXML
    private Button editProfileBtn, logoutBtn;

    @FXML
    private ImageView profileImageView;

    private User currentUser;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        // Make profile image circular
        Circle clip = new Circle(45, 45, 45);
        profileImageView.setClip(clip);

        // Get from session
        currentUser = UserSession.getInstance().getCurrentUser();

        // Force get fresh data from database
        if (currentUser != null) {
            System.out.println("=== FORCE REFRESH FROM DB ===");
            User dbUser = UserDAO.getUserById(currentUser.getUid());
            if (dbUser != null) {
                System.out.println("DB User profile path: " + dbUser.getProfilePicturePath());
                currentUser = dbUser;
                UserSession.getInstance().setCurrentUser(currentUser);
            }
        }

        Platform.runLater(() -> {
            if (currentUser != null) {
                displayUserData();
            } else {
                setDefaultData();
            }
        });
    }

    public void setUserData(User user) {
        this.currentUser = user;
        Platform.runLater(() -> {
            displayUserData();
            // Force refresh image
            loadProfilePicture();
        });
    }

    /**
     * ✅ NEW: Refresh profile from database
     */
    public void refreshProfile() {
        if (currentUser != null) {
            System.out.println("🔄 Refreshing profile from database...");
            User updatedUser = UserDAO.getUserById(currentUser.getUid());
            if (updatedUser != null) {
                this.currentUser = updatedUser;
                UserSession.getInstance().setCurrentUser(currentUser);
                Platform.runLater(() -> {
                    displayUserData();
                    forceReloadImage();  // Force reload image from disk
                });
                System.out.println("✅ Profile refreshed successfully!");
                System.out.println("   New image path: " + updatedUser.getProfilePicturePath());
            } else {
                System.out.println("❌ Failed to refresh profile - user not found");
            }
        }
    }

    /**
     * ✅ NEW: Force reload image from disk (clear cache)
     */
    public void forceReloadImage() {
        if (profileImageView == null || currentUser == null) return;

        String path = currentUser.getProfilePicturePath();
        System.out.println("🖼️ Force reloading image from: " + path);

        if (path == null || path.isEmpty()) {
            setDefaultProfilePicture();
            return;
        }

        try {
            File file = new File(path);
            if (file.exists()) {
                // Load image with caching disabled
                Image image = new Image(file.toURI().toString(), 90, 90, true, true, false);
                profileImageView.setImage(image);
                System.out.println("✅ Image forcefully reloaded!");
            } else {
                System.out.println("❌ File not found: " + path);
                setDefaultProfilePicture();
            }
        } catch (Exception e) {
            System.err.println("Error force reloading image: " + e.getMessage());
            setDefaultProfilePicture();
        }
    }

    private void displayUserData() {
        if (userIdText == null || currentUser == null) {
            return;
        }

        userIdText.setText(String.valueOf(currentUser.getUid()));
        userNameText.setText(currentUser.getUname() != null ? currentUser.getUname() : "Not set");
        userEmailText.setText(currentUser.getUemail() != null ? currentUser.getUemail() : "Not set");
        userFullNameText.setText(currentUser.getUname() != null ? currentUser.getUname() : "Not set");
        userEmailDetailText.setText(currentUser.getUemail() != null ? currentUser.getUemail() : "Not set");
        userPhoneText.setText(currentUser.getUphone() != null ? currentUser.getUphone() : "Not set");
        userPasswordText.setText("••••••••");
        userCity.setText(currentUser.getCity() != null ? currentUser.getCity() : "Not set");

        loadProfilePicture();
    }

    private void setDefaultProfilePicture() {
        String defaultPath = "/com/example/fooddeliveryservice/images/default-avatar.png";
        try {
            InputStream is = getClass().getResourceAsStream(defaultPath);
            if (is != null) {
                Image image = new Image(is);
                profileImageView.setImage(image);
                System.out.println("Default image loaded");
            } else {
                System.err.println("Default image not found");
            }
        } catch (Exception e) {
            System.err.println("Could not load default image: " + e.getMessage());
        }
    }

    @FXML
    private void handleLogout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText(null);
        alert.setContentText("Are you sure you want to logout?");

        if (alert.showAndWait().get() == javafx.scene.control.ButtonType.OK) {
            UserSession.getInstance().clearSession();
            Stage stage = (Stage) logoutBtn.getScene().getWindow();
            stage.close();
        }
    }

    @FXML
    private void handleEditProfile() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("EditProfile.fxml"));
            Parent root = loader.load();

            EditProfileController controller = loader.getController();
            controller.setUserData(currentUser);
            controller.setParentController(this);  // ✅ Set this as parent

            Stage editStage = new Stage();
            editStage.setScene(new Scene(root));
            editStage.setTitle("Edit Profile");
            editStage.initModality(Modality.APPLICATION_MODAL);
            editStage.initOwner(editProfileBtn.getScene().getWindow());
            editStage.showAndWait();

            // ✅ AFTER edit window closes, refresh profile
            refreshProfile();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Error", "Could not open edit profile window: " + e.getMessage());
        }
    }

    private void loadProfilePicture() {
        if (profileImageView == null || currentUser == null) return;

        String path = currentUser.getProfilePicturePath();
        System.out.println("Loading profile picture from: " + path);

        if (path == null || path.isEmpty()) {
            setDefaultProfilePicture();
            return;
        }

        try {
            File file = new File(path);
            if (file.exists()) {
                Image image = new Image(file.toURI().toString(), 90, 90, true, true, true);
                profileImageView.setImage(image);
                System.out.println("✅ Image loaded successfully!");
            } else {
                System.out.println("❌ File not found: " + path);
                setDefaultProfilePicture();
            }
        } catch (Exception e) {
            e.printStackTrace();
            setDefaultProfilePicture();
        }
    }

    private void setDefaultData() {
        if (userIdText == null) return;

        Platform.runLater(() -> {
            userNameText.setText("Guest");
            userEmailText.setText("Not logged in");
            userIdText.setText("N/A");
            userFullNameText.setText("Guest");
            userEmailDetailText.setText("Not logged in");
            userPhoneText.setText("Not set");

            userPasswordText.setText("••••••••");
            userCity.setText("Not set");
            setDefaultProfilePicture();
        });
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}