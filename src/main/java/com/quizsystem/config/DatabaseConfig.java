package com.quizsystem.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseConfig {
    private static final String DEFAULT_URL = "jdbc:mysql://localhost:3306/online_quiz_system?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DEFAULT_USERNAME = "root";
    private static final String DEFAULT_PASSWORD = "Vx!7nQ9$eL#r2@Wf";

    private DatabaseConfig() {
    }

    public static Connection getConnection() throws SQLException {
        String url = readSetting("QUIZ_DB_URL", DEFAULT_URL);
        String username = readSetting("QUIZ_DB_USER", DEFAULT_USERNAME);
        String password = readSetting("QUIZ_DB_PASSWORD", DEFAULT_PASSWORD);
        return DriverManager.getConnection(url, username, password);
    }

    private static String readSetting(String key, String defaultValue) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            value = System.getProperty(key);
        }
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
