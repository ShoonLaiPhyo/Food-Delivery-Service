package com.example.fooddeliveryservice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserRegisterDAO {


    public static void insert(String name, String email, String phone, String city, String password, String profilePath) {
        String sql = "INSERT INTO user_resgister (uname, uemail, uphone, city, upassword, profile_picture) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, phone);
            pstmt.setString(4, city);
            pstmt.setString(5, password);
            pstmt.setString(6, profilePath);

            pstmt.executeUpdate();
            System.out.println("✅ User inserted successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
            throw new RuntimeException("Registration failed: " + e.getMessage());
        }
    }
    // Check if email already exists
    public static boolean isEmailExists(String email) throws Exception {
        String sql = "SELECT COUNT(*) FROM user_resgister WHERE uemail = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        } catch (Exception e) {
            System.err.println("Error checking email: " + e.getMessage());
            throw e;
        }
        return false;
    }

    // Get user by email (for login)
//    public static User getUserByEmail(String email) throws Exception {
//        String sql = "SELECT * FROM user_resgister WHERE uemail = ?";
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement ps = conn.prepareStatement(sql)) {
//
//            ps.setString(1, email);
//
//            try (ResultSet rs = ps.executeQuery()) {
//                if (rs.next()) {
//                    User user = new User();
//                    user.setUid(rs.getInt("uid"));
//                    user.setUname(rs.getString("uname"));
//                    user.setUemail(rs.getString("uemail"));
//                    user.setUphone(rs.getString("uphone"));
//                    user.setUpassword(rs.getString("upassword"));
//                    user.setProfilePicturePath(rs.getString("profile_picture"));
//                    return user;
//                }
//            }
//        } catch (Exception e) {
//            System.err.println("Error getting user: " + e.getMessage());
//            throw e;
//        }
//        return null;
//    }
//
//    // Update user profile
//    public static boolean updateUser(int uid, String name, String email, String phone, String password) throws Exception {
//        StringBuilder sql = new StringBuilder("UPDATE user_resgister SET uname=?, uemail=?, uphone=?");
//
//        // If password is provided, update it too
//        if (password != null && !password.isEmpty()) {
//            sql.append(", upassword=?");
//        }
//
//        sql.append(" WHERE uid=?");
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
//
//            ps.setString(1, name);
//            ps.setString(2, email);
//            ps.setString(3, phone);
//
//            int paramIndex = 4;
//            if (password != null && !password.isEmpty()) {
//                ps.setString(4, password);
//                paramIndex = 5;
//            }
//
//            ps.setInt(paramIndex, uid);
//
//            return ps.executeUpdate() > 0;
//        } catch (Exception e) {
//            System.err.println("Error updating user: " + e.getMessage());
//            throw e;
//        }
//    }
//
//    // Update profile picture path
//    public static boolean updateProfilePicture(int uid, String picturePath) throws Exception {
//        String sql = "UPDATE user_resgister SET profile_picture=? WHERE uid=?";
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement ps = conn.prepareStatement(sql)) {
//
//            ps.setString(1, picturePath);
//            ps.setInt(2, uid);
//
//            return ps.executeUpdate() > 0;
//        } catch (Exception e) {
//            System.err.println("Error updating profile picture: " + e.getMessage());
//            throw e;
//        }

}
