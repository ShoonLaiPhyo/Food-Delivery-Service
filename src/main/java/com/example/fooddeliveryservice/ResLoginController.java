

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
import java.sql.*;

public class ResLoginController {

    @FXML
    private TextField username;

    @FXML
    private PasswordField password;

    @FXML
    private Label resultLabel;

    private HomeController homeController;

    private static Restaurant currentRestaurant = null;

    public static Restaurant getCurrentRestaurant() {
        return currentRestaurant;
    }

    public void setHomeController(HomeController homeController) {
        this.homeController = homeController;
    }

    @FXML
    public void initialize() {
        System.out.println("ResLoginController initialized");
        System.out.println("resultLabel is: " + (resultLabel != null ? "not null" : "null"));

        // Test label
//        if (resultLabel != null) {
//            resultLabel.setText("Ready");
//            resultLabel.setStyle("-fx-text-fill: yellow;");
//        }
    }

    @FXML
    void Signin(MouseEvent event) {
        System.out.println("Signin button clicked");

        String enteredUsername = username.getText().trim();
        String enteredPassword = password.getText().trim();

        System.out.println("Username: " + enteredUsername);
        System.out.println("Password length: " + enteredPassword.length());

        if (resultLabel == null) {
            System.out.println("ERROR: resultLabel is null!");
            return;
        }

        if (enteredUsername.isEmpty()) {
            resultLabel.setText("Please enter username");
            resultLabel.setStyle("-fx-text-fill: white;");
            System.out.println("Set text: Please enter username");
            return;
        }

        if (enteredPassword.isEmpty()) {
            resultLabel.setText("Please enter password");
            resultLabel.setStyle("-fx-text-fill: white;");
            System.out.println("Set text: Please enter password");
            return;
        }

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            System.out.println("Database connected");

            String checkUserSql = "SELECT res_name FROM restaurant_list WHERE res_name = ?";
            PreparedStatement checkPs = conn.prepareStatement(checkUserSql);
            checkPs.setString(1, enteredUsername);
            ResultSet checkRs = checkPs.executeQuery();

            if (!checkRs.next()) {
                resultLabel.setText("Username not found");
                resultLabel.setStyle("-fx-text-fill: white;");
                System.out.println("Set text: Username not found");
                checkRs.close();
                checkPs.close();
                return;
            }
            checkRs.close();
            checkPs.close();

            String sql = "SELECT id, res_name, phone, address, rphoto, rlat, rlng, password, status FROM restaurant_list WHERE res_name = ? AND password = ?";
            ps = conn.prepareStatement(sql);
            ps.setString(1, enteredUsername);
            ps.setString(2, enteredPassword);
            rs = ps.executeQuery();

            if (rs.next()) {
                String status = rs.getString("status");
                System.out.println("Status: " + status);

                if (!"approved".equals(status)) {
                    if ("pending".equals(status)) {
                        resultLabel.setText("Account pending approval");
                    } else {
                        resultLabel.setText("Account not approved");
                    }
                    resultLabel.setStyle("-fx-text-fill: red;");
                    System.out.println("Set text: Account not approved");
                    return;
                }

                int id = rs.getInt("id");
                String resName = rs.getString("res_name");
                String phone = rs.getString("phone");
                String address = rs.getString("address");
                String rphoto = rs.getString("rphoto");
                double rlat = rs.getDouble("rlat");
                double rlng = rs.getDouble("rlng");

                currentRestaurant = new Restaurant(id, resName, phone, address, rphoto, rlat, rlng);

                resultLabel.setText("Login successful!");
                resultLabel.setStyle("-fx-text-fill: green;");
                System.out.println("Set text: Login successful!");

                openDashboard();

            } else {
                resultLabel.setText("Incorrect password");
                resultLabel.setStyle("-fx-text-fill: red;");
                System.out.println("Set text: Incorrect password");
                password.setText("");
                password.requestFocus();
            }

        } catch (SQLException e) {
            resultLabel.setText("Database error");
            resultLabel.setStyle("-fx-text-fill: red;");
            System.out.println("SQL Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                if (rs != null) rs.close();
                if (ps != null) ps.close();
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void openDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("restaurantMangement.fxml"));
            Parent root = loader.load();

            ResManagement controller = loader.getController();
            if (controller != null && currentRestaurant != null) {
                controller.setRestaurant(currentRestaurant);
            }

            Stage loginStage = (Stage) username.getScene().getWindow();
            Stage dashboardStage = new Stage();
            dashboardStage.setTitle(currentRestaurant.getName() + " Dashboard");
            dashboardStage.setScene(new Scene(root));
            loginStage.close();

            if (homeController != null) {
                homeController.closeHomePage();
            }

            dashboardStage.show();
            dashboardStage.setMaximized(true);

        } catch (IOException e) {
            if (resultLabel != null) {
                resultLabel.setText("Error loading dashboard");
            }
            e.printStackTrace();
        }
    }

    public static void setCurrentRestaurant(Restaurant restaurant) {
        currentRestaurant = restaurant;
    }

    @FXML
    void Signup(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ResRegister.fxml"));
            Parent root = loader.load();

            Stage stage = (Stage) username.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Restaurant Registration");
            stage.show();

        } catch (IOException e) {
            if (resultLabel != null) {
                resultLabel.setText("Error loading registration form");
            }
            e.printStackTrace();
        }
    }
}