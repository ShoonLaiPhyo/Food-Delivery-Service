package com.example.fooddeliveryservice;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.IOException;

public class AdminDashController {

    @FXML
    private AnchorPane dashboard;

    @FXML
    void resList(MouseEvent event) {
        loadFXML("resList.fxml");
    }

    @FXML
    void userList(MouseEvent event) {
        loadFXML("userList.fxml");
    }

    @FXML
    void agentList(MouseEvent mouseEvent) {
        loadFXML("delivery_list.fxml");
    }

    @FXML
    void deliveryAgent(MouseEvent event) {
        loadFXML("DeliveryRequest.fxml");
    }

    // ✅ New method for Restaurant Requests (Pending Approvals)
    @FXML
    void restaurantRequests(MouseEvent event) {
        loadFXML("PendingRestaurants.fxml");
    }

    private void loadFXML(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlFile));
            Parent root = loader.load();

            if (dashboard != null) {
                dashboard.getChildren().clear();
                dashboard.getChildren().add(root);

                AnchorPane.setTopAnchor(root, 0.0);
                AnchorPane.setBottomAnchor(root, 0.0);
                AnchorPane.setLeftAnchor(root, 0.0);
                AnchorPane.setRightAnchor(root, 0.0);

                dashboard.setMaxWidth(Double.MAX_VALUE);
                dashboard.setMaxHeight(Double.MAX_VALUE);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void handleLogout(ActionEvent event) throws IOException {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        Parent root = FXMLLoader.load(getClass().getResource("/com/example/fooddeliveryservice/home.fxml"));

        Rectangle2D screenBounds = Screen.getPrimary().getVisualBounds();

        Scene scene = new Scene(root, screenBounds.getWidth(), screenBounds.getHeight());
        stage.setScene(scene);
        stage.setTitle("Food Delivery Service - Home");
        stage.show();
    }
}
