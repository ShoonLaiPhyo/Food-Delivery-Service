package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.Alert;

import java.sql.*;

public class DeliveryPersonDAO {


    public static ObservableList<DeliveryPerson> getAllDeliveryPersons() {
        ObservableList<DeliveryPerson> list = FXCollections.observableArrayList();
        String query = "SELECT id, deliperId, name, phone, email, address,city, password, profile, is_ava, lat, lng, status " +
                "FROM delivery_person WHERE status = 'confirmed' ORDER BY deliperId ASC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                DeliveryPerson person = new DeliveryPerson(
                        rs.getInt("id"),
                        rs.getInt("deliperId"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("city"),
                        rs.getString("password"),
                        rs.getInt("is_ava"),
                        rs.getDouble("lat"),
                        rs.getDouble("lng"),
                        rs.getString("profile"),
                        rs.getString("status")
                );
                list.add(person);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public static ObservableList<DeliveryPerson> searchDeliveryPersons(String keyword) {
        ObservableList<DeliveryPerson> list = FXCollections.observableArrayList();
        String query = "SELECT id, deliperId, name, phone, email, address,city, password, profile, is_ava, lat, lng, status " +
                "FROM delivery_person WHERE status = 'confirmed' AND (name LIKE ? OR phone LIKE ? OR email LIKE ?) " +
                "ORDER BY deliperId ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            String searchPattern = "%" + keyword + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                DeliveryPerson person = new DeliveryPerson(
                        rs.getInt("id"),
                        rs.getInt("deliperId"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("city"),
                        rs.getString("password"),
                        rs.getInt("is_ava"),
                        rs.getDouble("lat"),
                        rs.getDouble("lng"),
                        rs.getString("profile"),
                        rs.getString("status")
                );
                list.add(person);

            }

        } catch (SQLException e) {
            e.printStackTrace();
            showErrorAlert("Database Error", "Failed to search data: " + e.getMessage());
        }

        return list;
    }


    public static int getAvailableCount() {
        String query = "SELECT COUNT(*) FROM delivery_person WHERE status = 'confirmed' AND is_ava = 1";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }


    public static int getUnavailableCount() {
        String query = "SELECT COUNT(*) FROM delivery_person WHERE status = 'confirmed' AND is_ava = 0";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }


    public static boolean confirmDeliveryPerson(int id) {
        String query = "UPDATE delivery_person SET status = 'confirmed', confirmed_date = NOW() WHERE id = ? AND status = 'pending'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            System.out.println("Confirm affected rows: " + affected);
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Confirm Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    public static boolean addDeliveryPerson(DeliveryPerson person) {
        String sql = "INSERT INTO delivery_person (deli_per_id, lat, lng, name, phone, email, address, city, password, profile_photo, is_ava) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, person.getDeliPerId());
            pstmt.setDouble(2, person.getLat());
            pstmt.setDouble(3, person.getLng());
            pstmt.setString(4, person.getName());
            pstmt.setString(5, person.getPhone());
            pstmt.setString(6, person.getEmail());
            pstmt.setString(7, person.getAddress());
            pstmt.setString(8, person.getCity());
            pstmt.setString(9, person.getPassword());
            pstmt.setString(10, person.getProfilePhoto());
            pstmt.setInt(11, person.getIsAva());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public static boolean updateDeliveryPerson(DeliveryPerson person) {
        String sql = "UPDATE delivery_person SET name=?, phone=?, email=?, address=?, city=?, password=?, profile=?, is_ava=? " +
                "WHERE deliperid=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, person.getName());
            pstmt.setString(2, person.getPhone());
            pstmt.setString(3, person.getEmail());
            pstmt.setString(4, person.getAddress());
            pstmt.setString(5, person.getCity());
            pstmt.setString(6, person.getPassword());
            pstmt.setString(7, person.getProfilePhoto());
            pstmt.setInt(8, person.getIsAva());
            pstmt.setInt(9, person.getDeliPerId());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }


    public static DeliveryPerson getDeliveryPersonById(int deliPerId) {
        String sql = "SELECT id, deliperid, lat, lng, name, phone, email, address, city, password, profile, is_ava " +
                "FROM delivery_person WHERE deliperid = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, deliPerId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new DeliveryPerson(
                        rs.getInt("id"),
                        rs.getInt("deli_per_id"),
                        rs.getDouble("lat"),
                        rs.getDouble("lng"),
                        rs.getString("name"),
                        rs.getString("phone"),
                        rs.getString("email"),
                        rs.getString("address"),
                        rs.getString("city"),
                        rs.getString("password"),
                        rs.getString("profile_photo"),
                        rs.getInt("is_ava")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


    public static ObservableList<DeliveryPerson> getAllPendingDeliveryPersons() {
        ObservableList<DeliveryPerson> list = FXCollections.observableArrayList();
        String query = "SELECT id, deliperId, name, phone, email, address,city, password, profile, is_ava, lat, lng, status " +
                "FROM delivery_person WHERE status = 'pending' ";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            while (rs.next()) {
                DeliveryPerson person = new DeliveryPerson(
                        rs.getInt("id"),                    // id
                        rs.getInt("deliperId"),             // deliPerId
                        rs.getString("name"),               // name
                        rs.getString("phone"),              // phone
                        rs.getString("email"),              // email
                        rs.getString("address"),            // address
                        rs.getString("city"),
                        rs.getString("password"),           // password
                        rs.getInt("is_ava"),                // isAva
                        rs.getDouble("lat"),                // lat
                        rs.getDouble("lng"),                // lng
                        rs.getString("profile"),            // profilePhoto
                        rs.getString("status")              // status
                );
                list.add(person);

            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }


    public static boolean deleteDeliveryPerson(int id) {
        String query = "DELETE FROM delivery_person WHERE id = ? AND status = 'pending'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, id);
            int affected = pstmt.executeUpdate();
            System.out.println("Delete affected rows: " + affected);
            return affected > 0;

        } catch (SQLException e) {
            System.out.println("Delete Error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }


    public static int getPendingCount() {
        String query = "SELECT COUNT(*) FROM delivery_person WHERE status = 'pending'";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {

            if (rs.next()) {
                return rs.getInt(1);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return 0;
    }

    private static void showErrorAlert(String title, String message) {
        javafx.application.Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }
}