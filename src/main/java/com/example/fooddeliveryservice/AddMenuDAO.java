package com.example.fooddeliveryservice;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.*;

public class AddMenuDAO {


    public static void insert(String dname,  Double dprice,
                              String dphoto, String dtype,
                              int restaurantId) throws Exception {

        String sql = "INSERT INTO addmenu " +
                "(restaurant_id, dname,  dprice,  dtype, dphoto) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn=DBConnection.getConnection();

             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, restaurantId);
            ps.setString(2, dname);
            ps.setDouble(3, dprice);
            ps.setString(4, dtype);
            ps.setString(5, dphoto);

            ps.executeUpdate();
        }
    }


    public static ObservableList<MenuItem> getAll() throws Exception {

        ObservableList<MenuItem> list = FXCollections.observableArrayList();

        // ADD r.rlat, r.rlng TO THE QUERY
        String sql = "SELECT a.*, r.res_name AS restaurant_name, r.rlat, r.rlng " +
                "FROM addmenu a " +
                "LEFT JOIN restaurant_list r ON a.restaurant_id = r.id " +
                "ORDER BY a.did DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                // GET COORDINATES
                double restaurantLat = rs.getDouble("rlat");
                double restaurantLng = rs.getDouble("rlng");

                // FIX: ADD COORDINATES TO CONSTRUCTOR
                MenuItem menu = new MenuItem(
                        rs.getInt("did"),
                        rs.getInt("restaurant_id"),
                        rs.getString("restaurant_name"),
                        rs.getString("dname"),
                        rs.getDouble("dprice"),
                        rs.getString("dtype"),
                        rs.getString("dphoto"),
                        restaurantLat,   // ADD THIS
                        restaurantLng    // ADD THIS
                );

                list.add(menu);
            }
        }

        return list;
    }


    public static ObservableList<MenuItem> getByRestaurantId(int restaurantId) throws Exception {

        ObservableList<MenuItem> list = FXCollections.observableArrayList();

        String sql = "SELECT a.*, r.res_name AS restaurant_name, r.rlat, r.rlng " +
                "FROM addmenu a " +
                "LEFT JOIN restaurant_list r ON a.restaurant_id = r.id " +
                "WHERE a.restaurant_id = ? " +
                "ORDER BY a.did DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, restaurantId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                // GET COORDINATES
                double restaurantLat = rs.getDouble("rlat");
                double restaurantLng = rs.getDouble("rlng");

                // FIX: ADD COORDINATES TO CONSTRUCTOR
                MenuItem menu = new MenuItem(
                        rs.getInt("did"),
                        rs.getInt("restaurant_id"),
                        rs.getString("restaurant_name"),
                        rs.getString("dname"),
//                        rs.getString("category"),
                        rs.getDouble("dprice"),
//                        rs.getString("dregional"),
                        rs.getString("dtype"),
                        rs.getString("dphoto"),
                        restaurantLat,   // ADD THIS
                        restaurantLng    // ADD THIS
                );

                list.add(menu);
            }
        }

        return list;
    }

    //Method Overloading

    public static void update(MenuItem menu) throws Exception {
        update(
                menu.getId(),
                menu.getDishName(),
                menu.getPrice(),
                menu.getPhotoPath(),
                menu.getDishType(),
                menu.getRestaurantId()
        );
    }


    public static void update(int did, String dname,  Double dprice,
                              String dphoto, String dtype,
                              int restaurantId) throws Exception {

        String sql = "UPDATE addmenu SET " +
                "restaurant_id=?, " +
                "dname=?, " +
                "dprice=?, " +
                "dtype=?, " +
                "dphoto=? " +
                "WHERE did=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, restaurantId);
            ps.setString(2, dname);
         //   ps.setString(3, category);
            ps.setDouble(3, dprice);
         //   ps.setString(5, dregional);
            ps.setString(4, dtype);
            ps.setString(5, dphoto);
            ps.setInt(6, did);

            ps.executeUpdate();
        }
    }


    public static void delete(int did) throws Exception {

        String sql = "DELETE FROM addmenu WHERE did=?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, did);
            ps.executeUpdate();
        }
    }
}