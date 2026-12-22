package com.telehealth.util;

import com.telehealth.exception.DatabaseOperationException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DBConnection {
    private DBConnection() {}

    public static Connection getConnection() {
        Properties properties = new Properties();
        Path external = Path.of("db.properties");
        try (InputStream in = Files.exists(external)
                ? Files.newInputStream(external)
                : DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new DatabaseOperationException(
                        "Database configuration missing. Copy db.properties.example to db.properties and configure it.",
                        null);
            }
            properties.load(in);
            return DriverManager.getConnection(
                    properties.getProperty("db.url"),
                    properties.getProperty("db.username"),
                    properties.getProperty("db.password"));
        } catch (IOException | SQLException e) {
            throw new DatabaseOperationException("Unable to connect to the database.", e);
        }
    }

    public static Connection getConnection(String url, String username, String password) throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }
}
