package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.layout.AnchorPane;
import javafx.scene.text.Text;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class ResListController implements Initializable {


    @FXML
    private TableView<Restaurant> restaurantTable;
    @FXML
    private TableColumn<Restaurant, Integer> idColumn;
    @FXML
    private TableColumn<Restaurant, String> nameColumn;
    @FXML
    private TableColumn<Restaurant, String> phoneColumn;
    @FXML
    private TableColumn<Restaurant, String> addressColumn;
    @FXML
    private TableColumn<Restaurant, String> photoColumn;

    @FXML
    private Button addButton;
    @FXML
    private Button editButton;
    @FXML
    private Button deleteButton;

    // Footer Text Components
    @FXML
    private Text totalCountText;
    @FXML
    private Text totalCount;
    @FXML
    private Text lastUpdateText;
    @FXML
    private Text statusText;


    private ObservableList<Restaurant> restaurantList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("🚀 ResListController initializing...");

        // Setup table columns
        setupTableColumns();

        // Load data from database
        loadRestaurantData();

        // Double-click to edit
        setupDoubleClickEdit();

        System.out.println("✅ ResListController initialized");
    }

    /**
     * Setup table columns with proper sizing
     */
    private void setupTableColumns() {
        // Set column widths
        idColumn.setPrefWidth(60);
        idColumn.setStyle("-fx-alignment: CENTER;");

        nameColumn.setPrefWidth(250);
        nameColumn.setStyle("-fx-alignment: CENTER_LEFT;");

        phoneColumn.setPrefWidth(150);
        phoneColumn.setStyle("-fx-alignment: CENTER;");

        addressColumn.setPrefWidth(350);
        addressColumn.setStyle("-fx-alignment: CENTER_LEFT;");

        photoColumn.setPrefWidth(100);
        photoColumn.setStyle("-fx-alignment: CENTER;");

        // Bind column widths to table width (responsive)
        nameColumn.prefWidthProperty().bind(restaurantTable.widthProperty().multiply(0.30));
        addressColumn.prefWidthProperty().bind(restaurantTable.widthProperty().multiply(0.40));
        phoneColumn.prefWidthProperty().bind(restaurantTable.widthProperty().multiply(0.15));
        idColumn.prefWidthProperty().bind(restaurantTable.widthProperty().multiply(0.07));
        photoColumn.prefWidthProperty().bind(restaurantTable.widthProperty().multiply(0.08));

        // Cell value factories
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        photoColumn.setCellValueFactory(new PropertyValueFactory<>("photoPath"));

        // Set table row height
        restaurantTable.setFixedCellSize(50);
        restaurantTable.setStyle("-fx-font-size: 14px;");

        // ✅ Address Column with Wrap Text (using Cell Factory)
        addressColumn.setCellFactory(tc -> new TableCell<Restaurant, String>() {
            @Override
            protected void updateItem(String address, boolean empty) {
                super.updateItem(address, empty);
                setAlignment(Pos.CENTER_LEFT);
                if (empty || address == null) {
                    setText(null);
                    setGraphic(null);
                } else {
                    setText(address);
                    setWrapText(true);  // ✅ Wrap text here
                    setStyle("-fx-padding: 8 5 8 5; -fx-font-size: 13px;");
                }
            }
        });

        // ✅ Name Column with custom style
        nameColumn.setCellFactory(tc -> new TableCell<Restaurant, String>() {
            @Override
            protected void updateItem(String name, boolean empty) {
                super.updateItem(name, empty);
                setAlignment(Pos.CENTER_LEFT);
                if (empty || name == null) {
                    setText(null);
                } else {
                    setText(name);
                    setStyle("-fx-font-weight: bold; -fx-font-size: 13px; -fx-padding: 8 5 8 5;");
                }
            }
        });

        // ✅ Phone Column with custom style
        phoneColumn.setCellFactory(tc -> new TableCell<Restaurant, String>() {
            @Override
            protected void updateItem(String phone, boolean empty) {
                super.updateItem(phone, empty);
                setAlignment(Pos.CENTER);
                if (empty || phone == null) {
                    setText(null);
                } else {
                    setText(phone);
                    setStyle("-fx-font-size: 13px; -fx-padding: 8 5 8 5;");
                }
            }
        });

        // ✅ ID Column with custom style
        idColumn.setCellFactory(tc -> new TableCell<Restaurant, Integer>() {
            @Override
            protected void updateItem(Integer id, boolean empty) {
                super.updateItem(id, empty);
                setAlignment(Pos.CENTER);
                if (empty || id == null) {
                    setText(null);
                } else {
                    setText(String.valueOf(id));
                    setStyle("-fx-font-size: 13px; -fx-padding: 8 5 8 5;");
                }
            }
        });

        // Photo column custom cell
        photoColumn.setCellFactory(tc -> new TableCell<Restaurant, String>() {
            @Override
            protected void updateItem(String photoPath, boolean empty) {
                super.updateItem(photoPath, empty);
                setAlignment(Pos.CENTER);
                if (empty || photoPath == null || photoPath.isEmpty()) {
                    setText("📷 No photo");
                    setStyle("-fx-text-fill: #a0aec0; -fx-font-size: 12px; -fx-padding: 8 5 8 5;");
                } else {
                    setText("✅ Has photo");
                    setStyle("-fx-text-fill: #48bb78; -fx-font-weight: bold; -fx-font-size: 12px; -fx-padding: 8 5 8 5;");
                }
            }
        });
    }

    /**
     * Double-click on table row to edit
     */
    private void setupDoubleClickEdit() {
        restaurantTable.setRowFactory(tv -> {
            TableRow<Restaurant> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && (!row.isEmpty())) {
                    Restaurant selected = row.getItem();
                    handleEditRestaurant(selected);
                }
            });
            return row;
        });
    }


    private void loadRestaurantData() {
        restaurantList.clear();

        String url = "jdbc:mysql://localhost:3306/deliverysystem";
        String username = "root";
        String password = "Shoon@1322003";

        // ✅ PreparedStatement သုံးပြီး status = 'approved' စစ်မယ်
        String query = "SELECT id, res_name, phone, address, rphoto FROM restaurant_list WHERE status = ? ORDER BY id DESC";

        try (Connection conn = DriverManager.getConnection(url, username, password);
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, "approved");  // ✅ status က approved ဖြစ်တဲ့ဟာတွေပဲ
            ResultSet rs = pstmt.executeQuery();

            int count = 0;
            while (rs.next()) {
                int id = rs.getInt("id");
                String resName = rs.getString("res_name");
                String phone = rs.getString("phone");
                String address = rs.getString("address");
                String photoPath = rs.getString("rphoto");

                Restaurant restaurant = new Restaurant(id, resName, phone, address, photoPath);
                restaurantList.add(restaurant);
                count++;
            }

            restaurantTable.setItems(restaurantList);
            updateFooterInfo(count);

            System.out.println("📊 Loaded " + count + " approved restaurants (status = 'approved')");

        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error",
                    "Failed to load restaurants: " + e.getMessage());
        }
    }

    /**
     * Update footer information
     */
    private void updateFooterInfo(int count) {
        if (totalCountText != null) {
            totalCountText.setText(count + " restaurant" + (count != 1 ? "s" : ""));
        }
        if (totalCount != null) {
            totalCount.setText(String.valueOf(count));
        }
        if (lastUpdateText != null) {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("hh:mm:ss a");
            lastUpdateText.setText(sdf.format(new java.util.Date()));
        }
        if (statusText != null) {
            statusText.setText("✅ Ready");
        }
    }

    /**
     * Handle Add Restaurant button click
     */
    @FXML
    private void handleAddRestaurant(ActionEvent event) {
        openRestaurantForm(null, "Add New Restaurant");
    }

    /**
     * Handle Edit button click
     */
    @FXML
    private void handleEditButton(ActionEvent event) {
        Restaurant selected = restaurantTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            handleEditRestaurant(selected);
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a restaurant to edit.");
        }
    }

    /**
     * Handle Edit Restaurant
     */
    private void handleEditRestaurant(Restaurant restaurant) {
        openRestaurantForm(restaurant, "Edit Restaurant: " + restaurant.getName());
    }

    /**
     * Handle Delete button click
     */
    @FXML
    private void handleDeleteRestaurant(ActionEvent event) {
        Restaurant selected = restaurantTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Delete Restaurant");
            alert.setHeaderText("Delete " + selected.getName());
            alert.setContentText("Are you sure you want to delete this restaurant?");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    boolean deleted = deleteFromDatabase(selected.getId());
                    if (deleted) {
                        restaurantList.remove(selected);
                        updateFooterInfo(restaurantList.size());
                        showAlert(Alert.AlertType.INFORMATION, "Success",
                                "Restaurant deleted successfully!");
                    } else {
                        showAlert(Alert.AlertType.ERROR, "Error",
                                "Failed to delete restaurant.");
                    }
                }
            });
        } else {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a restaurant to delete.");
        }
    }

    /**
     * Delete restaurant from database
     */
    private boolean deleteFromDatabase(int id) {
        String sql = "DELETE FROM restaurant_list WHERE id = ?";

        try (Connection conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/deliverysystem", "root", "Shoon@1322003");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            System.out.println("🗑️ Deleted restaurant ID: " + id + ", affected: " + affected);
            return affected > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Open Restaurant Form (Add/Edit)
     */
    private void openRestaurantForm(Restaurant restaurant, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("ResRegister.fxml"));
            Parent root = loader.load();

            ResRegisterController controller = loader.getController();

            if (restaurant != null) {
                controller.setRestaurantData(restaurant);
            }

            Node source = restaurantTable.getScene().getRoot();
            AnchorPane dashboard = (AnchorPane) source.getScene().lookup("#dashboard");

            if (dashboard != null) {
                dashboard.getChildren().clear();
                dashboard.getChildren().add(root);

                AnchorPane.setTopAnchor(root, 0.0);
                AnchorPane.setBottomAnchor(root, 0.0);
                AnchorPane.setLeftAnchor(root, 0.0);
                AnchorPane.setRightAnchor(root, 0.0);
            } else {
                System.out.println("⚠️ Dashboard not found!");
            }

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Error",
                    "Cannot load form: " + e.getMessage());
        }
    }

    /**
     * Public method to refresh restaurant list
     */
    public void refreshRestaurantList() {
        loadRestaurantData();
    }

    /**
     * Show alert dialog
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}