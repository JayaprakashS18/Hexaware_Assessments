package com.travelmate.util;

import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

public final class PropertyUtil {
    private PropertyUtil() {}

    public static String getPropertyString() {
        Properties properties = new Properties();
        try (InputStream input = PropertyUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (input == null) {
                throw new IllegalStateException("db.properties was not found in src/main/resources.");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read database properties.", e);
        }

        String host = properties.getProperty("db.host", "localhost");
        String port = properties.getProperty("db.port", "3306");
        String database = properties.getProperty("db.name", "TravelMateDB");
        return "jdbc:mysql://" + host + ":" + port + "/" + database
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    public static String getUsername() {
        return getProperty("db.username");
    }

    public static String getPassword() {
        return getProperty("db.password");
    }

    private static String getProperty(String key) {
        Properties properties = new Properties();
        try (InputStream input = PropertyUtil.class.getClassLoader()
                .getResourceAsStream("db.properties")) {
            if (input == null) throw new IllegalStateException("db.properties not found.");
            properties.load(input);
            return properties.getProperty(key, "");
        } catch (IOException e) {
            throw new IllegalStateException("Unable to read " + key, e);
        }
    }
}
