package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;

import java.io.File;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class EditMenuController {

    @FXML
    private TableView<MenuItem> menuTable;
    @FXML
    private TableColumn<MenuItem, Integer> idColumn;
    @FXML
    private TableColumn<MenuItem, String> nameColumn;
//    @FXML
//    private TableColumn<MenuItem, String> categoryColumn;
    @FXML
    private TableColumn<MenuItem, Double> priceColumn;
//    @FXML
//    private TableColumn<MenuItem, String> regionalColumn;
    @FXML
    private TableColumn<MenuItem, String> typeColumn;
    @FXML
    private TableColumn<MenuItem, Void> actionColumn;

    @FXML
    private TextField dishNameField;
//    @FXML
//    private TextField categoryField;
    @FXML
    private TextField priceField;
//    @FXML
//    private ComboBox<String> regionalCombo;
    @FXML
    private ComboBox<String> typeCombo;
    @FXML
    private TextField imagePathField;
    @FXML
    private Label restaurantNameLabel;

    private ObservableList<MenuItem> menuList = FXCollections.observableArrayList();
    private MenuItem selectedMenuItem;
    private Restaurant currentRestaurant;

    private static final String DB_URL = "jdbc:mysql://localhost:3306/deliverysystem";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "Shoon@1322003";


    public void setRestaurant(Restaurant restaurant) {
        this.currentRestaurant = restaurant;
        if (restaurant != null) {
            if (restaurantNameLabel != null) {
                restaurantNameLabel.setText("Editing Menu for: " + restaurant.getName());
            } else {
                System.out.println("⚠️ restaurantNameLabel is null in EditMenuController");
            }
            setupTable();
            loadMenuData();
        }
    }

    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        //categoryColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        //regionalColumn.setCellValueFactory(new PropertyValueFactory<>("regional"));
        typeColumn.setCellValueFactory(new PropertyValueFactory<>("dishType"));

        addActionButtons();

       // regionalCombo.setItems(FXCollections.observableArrayList("Yangon", "Mandalay", "Naypyidaw", "Other"));
        typeCombo.setItems(FXCollections.observableArrayList("Veg", "Non_Veg"));

        menuTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                selectedMenuItem = newSelection;
                populateForm(newSelection);
            }
        });
    }

    private void loadMenuData() {
        menuList.clear();

        String query = "SELECT a.*, r.rlat, r.rlng FROM addmenu a " +
                "LEFT JOIN restaurant_list r ON a.restaurant_id = r.id " +
                "WHERE a.restaurant_id = ?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, currentRestaurant.getId());
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                MenuItem item = new MenuItem(
                        rs.getInt("did"),
                        currentRestaurant.getId(),
                        currentRestaurant.getName(),
                        rs.getString("dname"),
//                        rs.getString("category"),
                        rs.getDouble("dprice"),
//                        rs.getString("dregional"),
                        rs.getString("dtype"),
                        rs.getString("dphoto"),
                        rs.getDouble("rlat"),
                        rs.getDouble("rlng")
                );
                menuList.add(item);
            }
            menuTable.setItems(menuList);
            System.out.println("✅ Loaded " + menuList.size() + " menu items");

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to load menu data: " + e.getMessage());
        }
    }

    private void addActionButtons() {
        actionColumn.setCellFactory(param -> new TableCell<>() {
            private final Button updateBtn = new Button("✏️ Edit");
            private final Button deleteBtn = new Button("🗑️ Delete");
            private final HBox pane = new HBox(5, updateBtn, deleteBtn);

            {
                updateBtn.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");

                updateBtn.setOnAction(event -> {
                    MenuItem item = getTableView().getItems().get(getIndex());
                    selectedMenuItem = item;
                    populateForm(item);
                });

                deleteBtn.setOnAction(event -> {
                    MenuItem item = getTableView().getItems().get(getIndex());
                    deleteMenuItem(item);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
    }

    private void populateForm(MenuItem item) {
        dishNameField.setText(item.getName());
       // categoryField.setText(item.getCategory());
        priceField.setText(String.valueOf(item.getPrice()));
        //regionalCombo.setValue(item.getRegional());
        typeCombo.setValue(item.getDishType());
        imagePathField.setText(item.getPhotoPath());
    }

    @FXML
    private void clearForm() {
        dishNameField.clear();
       // categoryField.clear();
        priceField.clear();
      //  regionalCombo.setValue(null);
        typeCombo.setValue(null);
        imagePathField.clear();
        selectedMenuItem = null;
        menuTable.getSelectionModel().clearSelection();
    }

    @FXML
    private void browseImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Image");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        File selectedFile = fileChooser.showOpenDialog(null);
        if (selectedFile != null) {
            imagePathField.setText(selectedFile.getAbsolutePath());
        }
    }

    @FXML
    private void updateMenu() {
        if (selectedMenuItem == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection", "Please select a menu item to update.");
            return;
        }

        if (dishNameField.getText().isEmpty() ||
                priceField.getText().isEmpty() ||
                typeCombo.getValue() == null || imagePathField.getText().isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Validation Error", "Please fill all fields.");
            return;
        }

        String query = "UPDATE addmenu SET dname=?,  dprice=?,  dphoto=?, dtype=? WHERE did=?";

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, dishNameField.getText());
           // pstmt.setString(2, categoryField.getText());
            pstmt.setDouble(2, Double.parseDouble(priceField.getText()));
          //  pstmt.setString(4, regionalCombo.getValue());
            pstmt.setString(3, imagePathField.getText());
            pstmt.setString(4, typeCombo.getValue());
            pstmt.setInt(5, selectedMenuItem.getId());

            int rowsAffected = pstmt.executeUpdate();
            if (rowsAffected > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Success", "Menu item updated successfully!");
                loadMenuData();
                clearForm();
            }

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to update: " + e.getMessage());
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Invalid Price", "Please enter a valid number for price.");
        }
    }

    private void deleteMenuItem(MenuItem item) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete " + item.getName() + "?",
                ButtonType.YES, ButtonType.NO);
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                String query = "DELETE FROM addmenu WHERE did=?";

                try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
                     PreparedStatement pstmt = conn.prepareStatement(query)) {

                    pstmt.setInt(1, item.getId());
                    int rowsAffected = pstmt.executeUpdate();

                    if (rowsAffected > 0) {
                        menuList.remove(item);
                        showAlert(Alert.AlertType.INFORMATION, "Success", "Menu item deleted successfully!");
                        clearForm();
                    }

                } catch (SQLException e) {
                    e.printStackTrace();
                    showAlert(Alert.AlertType.ERROR, "Database Error", "Failed to delete: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    private void refreshTable() {
        loadMenuData();
        clearForm();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}