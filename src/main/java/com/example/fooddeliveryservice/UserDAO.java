package com.example.fooddeliveryservice;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public static User getUserById(int userId) {
        String sql = "SELECT uid, uname, uemail, uphone, upassword, city, profile_picture FROM user_resgister WHERE uid = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {

                String profilePicture = rs.getString("profile_picture");
                System.out.println("DEBUG: Found profile picture path: " + profilePicture);

                return new User(
                        rs.getInt("uid"),
                        rs.getString("uname"),
                        rs.getString("uemail"),
                        rs.getString("uphone"),
                        rs.getString("upassword"),
                        rs.getString("city"),
                        profilePicture
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static User getUserByEmail(String email) {
        String sql = "SELECT * FROM user_resgister WHERE uemail = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return new User(
                        rs.getInt("uid"),
                        rs.getString("uname"),
                        rs.getString("uemail"),
                        rs.getString("uphone"),
                        rs.getString("upassword"),
                        rs.getString("profile_picture")  // ဒါကို ထည့်လိုက်ပါ
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }


    public static boolean registerUser(User user) {
        String sql = "INSERT INTO user_resgister(uname, uemail, uphone, upassword) VALUES(?,?,?,?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, user.getUname());
            pstmt.setString(2, user.getUemail());
            pstmt.setString(3, user.getUphone());
            pstmt.setString(4, user.getUpassword());

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Update profile picture path
    public static boolean updateProfilePicture(int userId, String imagePath) {
        String sql = "UPDATE user_resgister SET profile_picture = ? WHERE uid = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, imagePath);
            pstmt.setInt(2, userId);

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // UserDAO.java - Add these methods

    /**
     * Update user WITHOUT changing password
     */
    public static boolean updateUserWithoutPassword(int uid, String name, String email, String phone, String imagePath,String city) {
        String sql = "UPDATE user_resgister SET uname = ?, uemail = ?, uphone = ?, profile_picture = ?,city = ? WHERE uid = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setString(4, imagePath);
            pstmt.setString(5,city);
            pstmt.setInt(6, uid);


            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Update user WITH password change
     */
    public static boolean updateUserWithPictureAndPassword(int uid, String name, String email, String phone,
                                                           String imagePath, String password,String city) {
        String sql = "UPDATE user_resgister SET uname = ?, uemail = ?, uphone = ?, profile_picture = ?, upassword = ?,city =? WHERE uid = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setString(4, imagePath);
            pstmt.setString(5, password);  // In real app, hash this password!
            pstmt.setString(6,city);
            pstmt.setInt(7, uid);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

        public static String getProfilePicturePath(int uid) {
            String sql = "SELECT profile_picture FROM user_resgister WHERE uid = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, uid);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    return rs.getString("profile_picture");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
            return null;
        }

}