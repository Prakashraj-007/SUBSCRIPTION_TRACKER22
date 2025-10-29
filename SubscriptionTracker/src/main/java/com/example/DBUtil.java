package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {

    // Database credentials
    private static final String URL = "jdbc:mysql://localhost:3306/subscription_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "prakash@20069080128443";

    /**
     * Establish and return a database connection
     * @return Connection object
     * @throws SQLException if connection fails
     */
    public static Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Database connected successfully!");
            return conn;
        } catch (SQLException e) {
            System.err.println("Failed to connect to database!");
            throw e; // re-throw exception for caller to handle
        }
    }

    /**
     * Quick test method to verify database connection
     */
    public static void main(String[] args) {
        try (Connection conn = getConnection()) {
            System.out.println("Connection test: SUCCESS");
        } catch (SQLException e) {
            System.err.println("Connection test: FAILED");
            e.printStackTrace();
        }
    }
}
