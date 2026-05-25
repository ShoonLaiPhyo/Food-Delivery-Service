package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.Node;
import java.io.*;
import java.net.URL;
import javafx.scene.Parent;
import javafx.stage.Stage;

import java.util.Optional;
import java.util.ResourceBundle;

public class DeliveryListController implements Initializable {

    @FXML
    private TableView<DeliveryPerson> deliveryTable;

    @FXML
    private TableColumn<DeliveryPerson, Integer> deliPerIdColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> nameColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> phoneColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> profilePhotoColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> emailColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> addressColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> passwordColumn;

    @FXML
    private TableColumn<DeliveryPerson, String> availabilityColumn;

    @FXML
    private Label availableLabel;

    @FXML
    private Label unavailableLabel;

    @FXML
    private Button addBtn;

    @FXML
    private Button editBtn;

    @FXML
    private Button deleteBtn;

    private ObservableList<DeliveryPerson> masterData = FXCollections.observableArrayList();
    private FilteredList<DeliveryPerson> filteredData;
    private boolean isAddressWrapped = false;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        filteredData = new FilteredList<>(masterData, p -> true);

        setupTableColumns();
        loadDataFromDatabase();
        setupAddressColumn();
        setupSelectionListener();
        updateStatusLabels();
    }

    private void setupTableColumns() {
        deliPerIdColumn.setCellValueFactory(new PropertyValueFactory<>("deliPerId"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("phone"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        addressColumn.setCellValueFactory(new PropertyValueFactory<>("address"));
        passwordColumn.setCellValueFactory(new PropertyValueFactory<>("password"));
        profilePhotoColumn.setCellValueFactory(new PropertyValueFactory<>("profilePhoto"));
        profilePhotoColumn.setCellFactory(col -> new TableCell<DeliveryPerson, String>() {
            private final ImageView imageView = new ImageView();

            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                if (item == null || item.isEmpty()) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                try {
                    Image image = null;

                    // Check if it's a resource path (starts with /)
                    if (item.startsWith("/")) {
                        // Load from classpath resources
                        InputStream is = getClass().getResourceAsStream(item);
                        if (is != null) {
                            image = new Image(is, 40, 40, true, true);
                            is.close();
                        }
                    } else {
                        // Load from absolute file path
                        File file = new File(item);
                        if (file.exists()) {
                            image = new Image(file.toURI().toString(), 40, 40, true, true);
                        }
                    }

                    if (image != null && !image.isError()) {
                        imageView.setImage(image);
                        imageView.setFitWidth(40);
                        imageView.setFitHeight(40);
                        imageView.setPreserveRatio(true);

                        javafx.scene.shape.Circle clip = new javafx.scene.shape.Circle(20, 20, 20);
                        imageView.setClip(clip);

                        setGraphic(imageView);
                        setText(null);
                    } else {
                        setGraphic(null);
                        setText(null);
                    }

                } catch (Exception e) {
                    System.err.println("Error loading image: " + e.getMessage());
                    setGraphic(null);
                    setText(null);
                }
            }
        });
        availabilityColumn.setCellValueFactory(cellData ->
                cellData.getValue().isAvaProperty().asString());
        availabilityColumn.setCellFactory(column -> new TableCell<DeliveryPerson, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    if (item.equals("1")) {
                        setText("Available");
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else {
                        setText("Not Available");
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                }
            }
        });
    }

    private void setupAddressColumn() {
        addressColumn.setCellFactory(col -> new TableCell<DeliveryPerson, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setTooltip(null);
                } else {
                    setText(item);
                    setWrapText(isAddressWrapped);

                    if (isAddressWrapped) {
                        setMaxWidth(300);
                        setPrefHeight(60);
                        setStyle("-fx-padding: 5px; -fx-alignment: top-left; -fx-background-color: #f9f9f9;");

                        Tooltip tooltip = new Tooltip(item);
                        tooltip.setWrapText(true);
                        tooltip.setMaxWidth(400);
                        setTooltip(tooltip);
                    } else {
                        setPrefHeight(24);
                        setStyle("-fx-padding: 2px; -fx-alignment: center-left;");

                        if (item.length() > 40) {
                            setText(item.substring(0, 37) + "...");
                            Tooltip tooltip = new Tooltip(item);
                            tooltip.setWrapText(true);
                            tooltip.setMaxWidth(400);
                            setTooltip(tooltip);
                        } else {
                            setTooltip(null);
                        }
                    }
                }
            }
        });
    }

    private void loadDataFromDatabase() {
        try {
            masterData.clear();
            masterData.addAll(DeliveryPersonDAO.getAllDeliveryPersons());
            filteredData = new FilteredList<>(masterData, p -> true);
            deliveryTable.setItems(filteredData);
            updateStatusLabels();
            deliveryTable.refresh();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to load data: " + e.getMessage());
        }
    }

    private void updateStatusLabels() {
        try {
            int available = DeliveryPersonDAO.getAvailableCount();
            int unavailable = DeliveryPersonDAO.getUnavailableCount();

            availableLabel.setText("Available: " + available);
            unavailableLabel.setText("Not Available: " + unavailable);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void setupSelectionListener() {
        deliveryTable.getSelectionModel().selectedItemProperty().addListener(
                (obs, oldSelection, newSelection) -> {
                    if (newSelection != null) {
                        if (editBtn != null) editBtn.setDisable(false);
                        if (deleteBtn != null) deleteBtn.setDisable(false);
                    } else {
                        if (editBtn != null) editBtn.setDisable(true);
                        if (deleteBtn != null) deleteBtn.setDisable(true);
                    }
                });
    }


    @FXML
    private void handleEdit() {
        DeliveryPerson selected = deliveryTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/fooddeliveryservice/DeliPersonAdd.fxml"));
                Parent root = loader.load();

                DeliveryPersonAddController controller = loader.getController();
                controller.setDeliveryPersonData(selected);
                controller.setParentController(this);

                // ✅ Get the current stage (window)
                Stage currentStage = (Stage) deliveryTable.getScene().getWindow();

                // ✅ Create a new stage for the edit form
                Stage editStage = new Stage();
                editStage.setTitle("Edit Delivery Person");
                editStage.setScene(new Scene(root));
                editStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                editStage.initOwner(currentStage);
                editStage.setResizable(false);
                editStage.showAndWait();

                // ✅ After dialog closes, refresh the table
                refreshTable();

            } catch (IOException e) {
                e.printStackTrace();
                showAlert("Error", "Cannot load form: " + e.getMessage());
            }
        }
    }
    @FXML
    private void handleDelete() {
        DeliveryPerson selected = deliveryTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirm Delete");
            alert.setHeaderText("Delete Delivery Person");
            alert.setContentText("Are you sure you want to delete " + selected.getName() + "?");

            Optional<ButtonType> result = alert.showAndWait();
            if (result.isPresent() && result.get() == ButtonType.OK) {
                boolean deleted = DeliveryPersonDAO.deleteDeliveryPerson(selected.getId());
                if (deleted) {
                    masterData.remove(selected);
                    updateStatusLabels();
                    deliveryTable.refresh();
                    showAlert("Success", "Delivery person deleted successfully.");
                } else {
                    showAlert("Error", "Failed to delete delivery person.");
                }
            }
        }
    }


    @FXML
    private void handleRefresh() {
        loadDataFromDatabase();
        showAlert("Success", "Data refreshed successfully.");
    }

    public void refreshTable() {
        loadDataFromDatabase();
    }


    private String[] parseCSVLine(String line) {
        java.util.List<String> result = new java.util.ArrayList<>();
        boolean inQuotes = false;
        StringBuilder field = new StringBuilder();

        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (c == ',' && !inQuotes) {
                result.add(field.toString());
                field = new StringBuilder();
            } else {
                field.append(c);
            }
        }
        result.add(field.toString());

        return result.toArray(new String[0]);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}