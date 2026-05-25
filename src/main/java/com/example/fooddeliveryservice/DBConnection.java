package com.example.fooddeliveryservice;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL="jdbc:mysql://localhost:3306/deliverysystem";
    private static final String USER="root";
    private static final String PASSWORD="Shoon@1322003";

    private static Connection connection = null;

    private DBConnection() {}

    public static Connection getConnection() throws SQLException {

                return DriverManager.getConnection(URL, USER, PASSWORD);

        }
}
