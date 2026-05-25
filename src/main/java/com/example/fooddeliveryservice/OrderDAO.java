package com.example.fooddeliveryservice;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {

//    public int saveCombinedOrderWithPayment(
//            String items, String restaurantName, int itemCount,
//            String address, String phone, double totalAmount,
//            double deliveryFee, String paymentMethod,
//            String paymentRefNo, String paymentStatus,int userid) {
//
//        String sql = "INSERT INTO userorder (itemName, resName, qua, address, phone, total, deli_fee, " +
//                "payment_method, payment_reference_no, payment_status,user_id, order_date,user_id) " +
//                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?,?, NOW())";
//
//        try (Connection conn = DBConnection.getConnection();
//             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
//
//            pstmt.setString(1, items);
//            pstmt.setString(2, restaurantName);
//            pstmt.setInt(3, itemCount);
//            pstmt.setString(4, address);
//            pstmt.setString(5, phone);
//            pstmt.setDouble(6, totalAmount);
//            pstmt.setDouble(7, deliveryFee);
//            pstmt.setString(8, paymentMethod);
//            pstmt.setString(9, paymentRefNo);
//            pstmt.setString(10, paymentStatus);
//            pstmt.setInt(11,userid);
//
//            int affectedRows = pstmt.executeUpdate();
//
//            if (affectedRows > 0) {
//                ResultSet rs = pstmt.getGeneratedKeys();
//                if (rs.next()) {
//                    int orderId = rs.getInt(1);
//                    System.out.println(" Order saved with ID: " + orderId + ", Payment: " + paymentMethod + ", Status: " + paymentStatus);
//                    return orderId;
//                }
//            }
//        } catch (SQLException e) {
//            System.err.println(" SQL Error in saveCombinedOrderWithPayment: " + e.getMessage());
//            e.printStackTrace();
//        }
//        return 0;
//    }

    // OrderDAO.java ထဲက saveCombinedOrderWithPayment method ကို ပြင်ပါ
    public int saveCombinedOrderWithPayment(
            String items, String restaurantName, int quantity,
            String address, String phone, double totalAmount,
            double deliveryFee, String paymentMethod,
            String refNo, String status) {

        // ✅ လက်ရှိ User ID ကိုယူပါ
        int userId = UserSession.getInstance().getUserId();

        if (userId == -1) {
            System.err.println("❌ No user logged in!");
            return -1;
        }

        String query = "INSERT INTO userorder (user_id, itemName, resName, qua, address, phone, total, deli_fee, payment_method, payment_reference_no, status, order_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, userId);          // ✅ user_id ထည့်ပါ
            pstmt.setString(2, items);
            pstmt.setString(3, restaurantName);
            pstmt.setInt(4, quantity);
            pstmt.setString(5, address);
            pstmt.setString(6, phone);
            pstmt.setDouble(7, totalAmount);
            pstmt.setDouble(8, deliveryFee);
            pstmt.setString(9, paymentMethod);
            pstmt.setString(10, refNo);
            pstmt.setString(11, status);

            pstmt.executeUpdate();

            try (ResultSet rs = pstmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    // OrderDAO.java ထဲမှာ ထည့်ပါ
    public int getLatestOrderIdByUserId(int userId) throws SQLException {
        String query = "SELECT id FROM userorder WHERE user_id = ? ORDER BY id DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                return rs.getInt("id");
            }
        }
        return -1;  // Order မရှိရင် -1 ပြန်
    }

    public boolean updatePaymentInfo(int orderId, String paymentMethod, String paymentRefNo, String paymentStatus) {
        String sql = "UPDATE userorder SET payment_method = ?, payment_reference_no = ?, payment_status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, paymentMethod);
            pstmt.setString(2, paymentRefNo);
            pstmt.setString(3, paymentStatus);
            pstmt.setInt(4, orderId);

            int updated = pstmt.executeUpdate();
            if (updated > 0) {
                System.out.println("✅ Updated payment info for order: " + orderId + " - " + paymentMethod);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("❌ Error updating payment info: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public int saveCombinedOrderAndReturnId(String itemName, String restaurantName,
                                            int quantity, String address, String phone,
                                            double totalAmount, double deliveryFee) throws SQLException {
        String sql = "INSERT INTO userorder (itemName, resName, qua, address, phone, total, deli_fee, order_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, itemName);
            stmt.setString(2, restaurantName);
            stmt.setInt(3, quantity);
            stmt.setString(4, address);
            stmt.setString(5, phone);
            stmt.setDouble(6, totalAmount);
            stmt.setDouble(7, deliveryFee);

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int orderId = generatedKeys.getInt(1);
                    System.out.println("✅ Order saved with ID: " + orderId);
                    return orderId;
                }
            }
        }
        return -1;
    }


    public int saveCombinedOrderAndReturnId(String itemName, String restaurantName,
                                            int quantity, String address, String phone,
                                            double totalAmount, double deliveryFee,
                                            int userId) throws SQLException {
        String sql = "INSERT INTO userorder (itemName, resName, qua, address, phone, total, deli_fee, user_id, order_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, itemName);
            stmt.setString(2, restaurantName);
            stmt.setInt(3, quantity);
            stmt.setString(4, address);
            stmt.setString(5, phone);
            stmt.setDouble(6, totalAmount);
            stmt.setDouble(7, deliveryFee);
            stmt.setInt(8, userId);

            stmt.executeUpdate();

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int orderId = generatedKeys.getInt(1);
                    System.out.println("✅ Order saved with ID: " + orderId + " for user: " + userId);
                    return orderId;
                }
            }
        }
        return -1;
    }


    public void saveCombinedOrder(String itemName, String restaurantName,
                                  int quantity, String address, String phone,
                                  double totalAmount, double deliveryFee) throws SQLException {
        String sql = "INSERT INTO userorder (itemName, resName, qua, address, phone, total, deli_fee, order_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, itemName);
            stmt.setString(2, restaurantName);
            stmt.setInt(3, quantity);
            stmt.setString(4, address);
            stmt.setString(5, phone);
            stmt.setDouble(6, totalAmount);
            stmt.setDouble(7, deliveryFee);

            stmt.executeUpdate();
            System.out.println("✅ Order saved successfully");
        }
    }

    // ==================== 6. Multiple orders (batch) ====================
    public void saveOrders(List<CartItem> cartItems, String address, String phone) throws SQLException {
        String query = "INSERT INTO userorder (itemName, resName, qua, address, phone, total, deli_fee, order_date) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            for (CartItem item : cartItems) {
                pstmt.setString(1, item.getName());
                pstmt.setString(2, item.getRestaurantName());
                pstmt.setInt(3, item.getQuantity());
                pstmt.setString(4, address);
                pstmt.setString(5, phone);
                pstmt.setDouble(6, item.getTotal());
                pstmt.setDouble(7, 0);

                pstmt.addBatch();
            }

            int[] results = pstmt.executeBatch();
            System.out.println("✅ " + results.length + " orders saved");
        }
    }

    public int getLatestOrderId() throws SQLException {
        String sql = "SELECT id FROM userorder ORDER BY id DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                int id = rs.getInt("id");
                System.out.println("Latest order ID: " + id);
                return id;
            }
        } catch (SQLException e) {
            System.err.println("Error getting latest order ID: " + e.getMessage());
        }
        return -1;
    }


    public int getLatestOrderIdForUser(int userId) throws SQLException {
        String sql = "SELECT id FROM userorder WHERE user_id = ? ORDER BY order_date DESC LIMIT 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }


    public Order getOrderById(int orderId) throws SQLException {
        String sql = "SELECT id, itemName, resName, qua, address, phone, total, deli_fee, " +
                "payment_method, payment_reference_no, payment_status, status, order_date " +
                "FROM userorder WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, orderId);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getInt("id"));
                    order.setItemName(rs.getString("itemName"));
                    order.setRestaurantName(rs.getString("resName"));
                    order.setQuantity(rs.getInt("qua"));
                    order.setAddress(rs.getString("address"));
                    order.setPhone(rs.getString("phone"));
                    order.setTotalAmount(rs.getDouble("total"));
                    order.setDeliveryFee(rs.getDouble("deli_fee"));
                    order.setPaymentMethod(rs.getString("payment_method"));
                    order.setPaymentReferenceNo(rs.getString("payment_reference_no"));
                    order.setPaymentStatus(rs.getString("payment_status"));
                    order.setStatus(rs.getString("status"));
                    order.setOrderDate(rs.getTimestamp("order_date"));
                    return order;
                }
            }
        }
        return null;
    }


    public boolean updateOrderStatus(int orderId, String status) throws SQLException {
        String sql = "UPDATE userorder SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, orderId);

            int affected = pstmt.executeUpdate();
            return affected > 0;
        }
    }

    // ==================== 11. Payment Status ကို Update လုပ်မယ် ====================
    public boolean updatePaymentStatus(int orderId, String paymentStatus) throws SQLException {
        String sql = "UPDATE userorder SET payment_status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, paymentStatus);
            pstmt.setInt(2, orderId);

            int affected = pstmt.executeUpdate();
            return affected > 0;
        }
    }


    public List<Order> getOrdersByRestaurant(String restaurantName) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, itemName, resName, qua, address, phone, total, deli_fee, " +
                "payment_method, payment_reference_no, payment_status, status, order_date " +
                "FROM userorder WHERE resName = ? ORDER BY order_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, restaurantName);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getInt("id"));
                    order.setItemName(rs.getString("itemName"));
                    order.setRestaurantName(rs.getString("resName"));
                    order.setQuantity(rs.getInt("qua"));
                    order.setAddress(rs.getString("address"));
                    order.setPhone(rs.getString("phone"));
                    order.setTotalAmount(rs.getDouble("total"));
                    order.setDeliveryFee(rs.getDouble("deli_fee"));
                    order.setPaymentMethod(rs.getString("payment_method"));
                    order.setPaymentReferenceNo(rs.getString("payment_reference_no"));
                    order.setPaymentStatus(rs.getString("payment_status"));
                    order.setStatus(rs.getString("status"));
                    order.setOrderDate(rs.getTimestamp("order_date"));
                    orders.add(order);
                }
            }
        }
        return orders;
    }


    public List<Order> getOrdersByUserId(int userId) throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, itemName, resName, qua, address, phone, total, deli_fee, " +
                "payment_method, payment_reference_no, payment_status, status, order_date " +
                "FROM userorder WHERE user_id = ? ORDER BY order_date DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Order order = new Order();
                    order.setId(rs.getInt("id"));
                    order.setItemName(rs.getString("itemName"));
                    order.setRestaurantName(rs.getString("resName"));
                    order.setQuantity(rs.getInt("qua"));
                    order.setAddress(rs.getString("address"));
                    order.setPhone(rs.getString("phone"));
                    order.setTotalAmount(rs.getDouble("total"));
                    order.setDeliveryFee(rs.getDouble("deli_fee"));
                    order.setPaymentMethod(rs.getString("payment_method"));
                    order.setPaymentReferenceNo(rs.getString("payment_reference_no"));
                    order.setPaymentStatus(rs.getString("payment_status"));
                    order.setStatus(rs.getString("status"));
                    order.setOrderDate(rs.getTimestamp("order_date"));
                    orders.add(order);
                }
            }
        }
        return orders;
    }


    public boolean deleteOrder(int orderId) throws SQLException {
        String sql = "DELETE FROM userorder WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, orderId);
            int affected = pstmt.executeUpdate();
            return affected > 0;
        }
    }


    public List<Order> getAllOrders() throws SQLException {
        List<Order> orders = new ArrayList<>();
        String sql = "SELECT id, itemName, resName, qua, address, phone, total, deli_fee, " +
                "payment_method, payment_reference_no, payment_status, status, order_date " +
                "FROM userorder ORDER BY order_date DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Order order = new Order();
                order.setId(rs.getInt("id"));
                order.setItemName(rs.getString("itemName"));
                order.setRestaurantName(rs.getString("resName"));
                order.setQuantity(rs.getInt("qua"));
                order.setAddress(rs.getString("address"));
                order.setPhone(rs.getString("phone"));
                order.setTotalAmount(rs.getDouble("total"));
                order.setDeliveryFee(rs.getDouble("deli_fee"));
                order.setPaymentMethod(rs.getString("payment_method"));
                order.setPaymentReferenceNo(rs.getString("payment_reference_no"));
                order.setPaymentStatus(rs.getString("payment_status"));
                order.setStatus(rs.getString("status"));
                order.setOrderDate(rs.getTimestamp("order_date"));
                orders.add(order);
            }
        }
        return orders;
    }
}
