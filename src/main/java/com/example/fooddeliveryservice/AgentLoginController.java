package com.example.fooddeliveryservice;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AgentLoginController {

    @FXML
    private PasswordField password;

    @FXML
    private TextField username;

    @FXML
    private Label resultLabel;

    private HomeController homeController;

    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
    }

    @FXML
    void signUp(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("deliRegister.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) username.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Delivery Person Registration");
            stage.show();

        } catch (IOException e) {
            resultLabel.setText("Error loading registration form");
            resultLabel.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        }
    }


    private DeliveryPerson extractDeliveryPersonFromResultSet(ResultSet rs) throws SQLException {
        return new DeliveryPerson(
                rs.getInt("id"),
                rs.getInt("deliPerId"),
                rs.getString("name"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("address"),
                rs.getString("password"),
                rs.getInt("is_ava")
        );
    }


    private void openDashboard(DeliveryPerson loggedInAgent) {
        try {
            System.out.println("📦 Loading deliDashboard.fxml...");

            FXMLLoader loader = new FXMLLoader(getClass().getResource("deliDashboard.fxml"));
            Parent root = loader.load();

            // Get current stage (login window)
            Stage loginStage = (Stage) username.getScene().getWindow();

            // Create new stage for dashboard
            Stage dashboardStage = new Stage();
            dashboardStage.setTitle("Delivery Dashboard - " + loggedInAgent.getName());
            dashboardStage.setScene(new Scene(root));

            // Close login window
            loginStage.close();

            // Close home page if homeController exists
            if (homeController != null) {
                homeController.closeHomePage();
            }

            // Show dashboard
            dashboardStage.show();
            dashboardStage.setMaximized(true);

            System.out.println("✅ Navigated to Delivery Dashboard");

        } catch (IOException e) {
            System.out.println("❌ Error loading deliDashboard.fxml: " + e.getMessage());
            resultLabel.setText("Error loading dashboard");
            e.printStackTrace();
        }
    }

    @FXML
    void submit(MouseEvent event) {
        String enteredName = username.getText();
        String enteredPassword = password.getText();

        // Input validation
        if (enteredName.isEmpty() || enteredPassword.isEmpty()) {
            resultLabel.setText("⚠️ Please fill username and password");
            resultLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            return;
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();

            //access- status = 'confirmed'
            String sql = "SELECT id, deliPerId, name, phone, email, address, lat, lng, password, is_ava, status " +
                    "FROM delivery_person WHERE name = ? AND password = ? AND status = 'confirmed'";

            ps = conn.prepareStatement(sql);
            ps.setString(1, enteredName);
            ps.setString(2, enteredPassword);

            rs = ps.executeQuery();

            if (rs.next()) {

                DeliveryPerson loggedInAgent = extractDeliveryPersonFromResultSet(rs);


                loggedInAgent.setStatus(rs.getString("status"));


                DeliveryPerson.setCurrentAgent(loggedInAgent);


                System.out.println("✅ Login Successful!");
                System.out.println("   Agent ID: " + loggedInAgent.getDeliPerId());
                System.out.println("   Name: " + loggedInAgent.getName());
                System.out.println("   Phone: " + loggedInAgent.getPhone());
                System.out.println("   Status: " + loggedInAgent.getStatus());


                resultLabel.setText("✅ Login Successful! Welcome, " + loggedInAgent.getName() + "!");
                resultLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");


                openDashboard(loggedInAgent);

            } else {
                String checkSql = "SELECT status FROM delivery_person WHERE name = ? AND password = ?";
                PreparedStatement checkPs = conn.prepareStatement(checkSql);
                checkPs.setString(1, enteredName);
                checkPs.setString(2, enteredPassword);
                ResultSet checkRs = checkPs.executeQuery();

                if (checkRs.next()) {
                    String status = checkRs.getString("status");
                    if ("pending".equals(status)) {
                        resultLabel.setText("⚠️ Your account is pending approval. Please wait for admin confirmation.");
                        resultLabel.setStyle("-fx-text-fill: orange; -fx-font-weight: bold;");
                        System.out.println("⚠️ Login attempt: " + enteredName + " - Account not confirmed yet");
                    } else if ("rejected".equals(status)) {
                        resultLabel.setText("❌ Your account has been rejected. Contact admin for details.");
                        resultLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                        System.out.println("❌ Login attempt: " + enteredName + " - Account rejected");
                    } else {
                        resultLabel.setText("❌ Wrong username or password");
                        resultLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                        System.out.println("❌ Login Failed for username: " + enteredName);
                    }
                    checkRs.close();
                    checkPs.close();
                } else {
                    resultLabel.setText("❌ Wrong username or password");
                    resultLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    System.out.println("❌ Login Failed for username: " + enteredName);
                }
            }

        } catch (SQLException e) {
            resultLabel.setText("❌ Database error: " + e.getMessage());
            resultLabel.setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
            e.printStackTrace();
        } finally {
            // Clean up resources
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}