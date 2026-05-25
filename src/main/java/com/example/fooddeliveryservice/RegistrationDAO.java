package com.example.fooddeliveryservice;

import java.sql.Connection;
import java.sql.PreparedStatement;


public class RegistrationDAO {

    public static void insert(String name,String phone, String address,
                              String username,String password,
                               String imagePath) throws Exception {

        String sql = "INSERT INTO res_resgisteration (name,phone,address,username, password,image_path) VALUES (?, ?, ?, ?, ?, ?)";

        Connection conn = DBConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);

        ps.setString(1, name);
        ps.setString(2, phone);
        ps.setString(3, address);
        ps.setString(4, username);
        ps.setString(5, password);
        ps.setString(6,imagePath);

        ps.executeUpdate();

        ps.close();
        conn.close();
    }
}