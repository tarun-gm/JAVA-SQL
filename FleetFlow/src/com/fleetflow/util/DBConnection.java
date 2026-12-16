
package com.fleetflow.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static Connection connection;

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            connection = DriverManager.getConnection(
PropertyUtil.getPropertyString(),                PropertyUtil.getProperty("username"),
                PropertyUtil.getProperty("password")
            );

            System.out.println("MySQL Database Connected Successfully!");

        } catch (Exception e) {
            throw new RuntimeException("Database Connection Failed: " + e.getMessage(), e);
        }
    }

    public static Connection getConnection() {
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database Connection Closed.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
