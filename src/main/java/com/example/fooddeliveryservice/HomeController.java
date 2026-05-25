package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;

public class HomeController {

    private Stage homeStage;

    @FXML
    void admin(MouseEvent event) {

        homeStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        openLoginModal("AdminLogin.fxml", "Admin Login");
    }

    @FXML
    void delivery(MouseEvent event) {
        homeStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        openLoginModal("agentLogin.fxml", "Agent Login");
    }

    @FXML
    void restaurant(MouseEvent event) {
        System.out.println(" Restaurant button clicked - Opening ResLogin");
        homeStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        openLoginModal("ResLogin.fxml", "Restaurant Login");
    }


    @FXML
    void user(MouseEvent event) {
        homeStage = (Stage) ((javafx.scene.Node) event.getSource()).getScene().getWindow();
        openLoginModal("user-login.fxml", "User Login");
    }


    private void openLoginModal(String fxmlFile, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            Object controller = loader.getController();
            if (controller instanceof AdminLoginController) {
                ((AdminLoginController) controller).setHomeController(this);
            } else if (controller instanceof AgentLoginController) {
                ((AgentLoginController) controller).setHomeController(this);
            } else if (controller instanceof ResLoginController) {
                ((ResLoginController) controller).setHomeController(this);
            } else if (controller instanceof UserLoginController) {
                ((UserLoginController) controller).setHomeController(this);
            }

            Stage modalStage = new Stage();
            modalStage.setTitle(title);
            modalStage.setScene(new Scene(root));


            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(homeStage);

            modalStage.showAndWait();

        } catch (IOException e) {
            System.out.println("❌ Error loading " + fxmlFile + ": " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void closeHomePage() {
        if (homeStage != null) {
            homeStage.close();
        }
    }
}