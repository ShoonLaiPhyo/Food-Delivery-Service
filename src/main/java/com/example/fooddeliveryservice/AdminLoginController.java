package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class AdminLoginController {

    @FXML
    private PasswordField password;

    @FXML
    private TextField username;

    private HomeController homeController;

    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
    }

    @FXML
    public void submit() {

        String user = username.getText();
        String pass = password.getText();

        if (user.equals("Shoon") && pass.equals("132003")) {

            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("AdminDash.fxml"));
                Parent root = loader.load();

                Stage dashboardStage = new Stage();
                dashboardStage.setTitle("Admin Dashboard");
                dashboardStage.setScene(new Scene(root));

                Stage loginStage = (Stage) username.getScene().getWindow();
                loginStage.close();


                if (homeController != null) {
                    homeController.closeHomePage();
                }

                dashboardStage.show();
                dashboardStage.setMaximized(true);

            } catch (Exception e) {
                e.printStackTrace();
                showAlert(Alert.AlertType.ERROR, "Error", "Failed to load Admin Dashboard");
            }

        } else {
            showAlert(Alert.AlertType.ERROR, "Login Failed", "Incorrect username or password!");
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}