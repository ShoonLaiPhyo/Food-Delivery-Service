package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.text.Text;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class userListController implements Initializable {

    @FXML private TableView<User> userTable;
    @FXML private TableColumn<User, Integer> idColumn;
    @FXML private TableColumn<User, String> nameColumn;
    @FXML private TableColumn<User, String> emailColumn;
    @FXML private TableColumn<User, String> phoneColumn;
    @FXML private TableColumn<User, String> cityColumn;
    @FXML private Text totalUsersText;
    @FXML private Text statusText;

    private ObservableList<User> userList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        System.out.println("=== userListController Initialized ===");

        // Setup text columns
        idColumn.setCellValueFactory(new PropertyValueFactory<>("uid"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("uname"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("uemail"));
        phoneColumn.setCellValueFactory(new PropertyValueFactory<>("uphone"));
        cityColumn.setCellValueFactory(new PropertyValueFactory<>("city"));

        loadUserData();
    }

    private void loadUserData() {
        userList.clear();

        String dbUrl = "jdbc:mysql://localhost:3306/deliverysystem";
        String username = "root";
        String password = "Shoon@1322003";

        // ✅ Query with city column
        String query = "SELECT uid, uname, uemail, uphone, city FROM user_resgister";

        try (Connection conn = DriverManager.getConnection(dbUrl, username, password);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                int id = rs.getInt("uid");
                String userName = rs.getString("uname");
                String uemail = rs.getString("uemail");
                String phone = rs.getString("uphone");
                String city = rs.getString("city");

                System.out.println("👤 User: " + userName + " | Phone: " + phone + " | City: " + city);

                User user = new User(id, userName, uemail, phone, city);
                userList.add(user);
            }

            userTable.setItems(userList);

            if (totalUsersText != null) {
                totalUsersText.setText("📊 Total Users: " + userList.size());
            }

            System.out.println("✅ Loaded " + userList.size() + " users");

        } catch (SQLException e) {
            System.err.println("❌ Database error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}