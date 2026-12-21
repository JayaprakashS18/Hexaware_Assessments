package com.travelmate.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {
    private static Connection connection;
    private DBConnection() {}

    public static synchronized Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(
                    PropertyUtil.getPropertyString(),
                    PropertyUtil.getUsername(),
                    PropertyUtil.getPassword());
        }
        return connection;
    }

    public static synchronized void closeConnection() {
        if (connection != null) {
            try { connection.close(); }
            catch (SQLException e) { System.err.println("Connection close failed: " + e.getMessage()); }
            finally { connection = null; }
        }
    }
}
