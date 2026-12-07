package com.library.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static final Logger logger = LoggerFactory.getLogger(AppConfig.class);
    private static AppConfig instance;
    private final Properties properties;

    private AppConfig() {
        properties = new Properties();
        loadAllProperties();
    }

    public static synchronized AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    private void loadAllProperties() {
        // Load theo thứ tự, file sau có thể ghi đè file trước
        loadPropertiesFile("application.properties");
        loadPropertiesFile("db.properties");
        loadPropertiesFile("ai.properties");

        // Override với biến môi trường (ưu tiên cao nhất)
        loadEnvironmentVariables();

        logger.info("Configuration loaded successfully");
        logger.debug("Loaded properties: {}", properties.keySet());
    }

    private void loadPropertiesFile(String fileName) {
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(fileName)) {
            if (input != null) {
                Properties fileProps = new Properties();
                fileProps.load(input);
                properties.putAll(fileProps);
                logger.debug("Loaded {} properties from {}", fileProps.size(), fileName);
            } else {
                logger.warn("Properties file not found: {}", fileName);
            }
        } catch (IOException e) {
            logger.error("Error loading properties file: " + fileName, e);
        }
    }

    private void loadEnvironmentVariables() {
        // Database
        String dbUrl = System.getenv("DB_URL");
        if (dbUrl != null && !dbUrl.isEmpty()) {
            properties.setProperty("db.url", dbUrl);
        }

        String dbUsername = System.getenv("DB_USERNAME");
        if (dbUsername != null && !dbUsername.isEmpty()) {
            properties.setProperty("db.username", dbUsername);
        }

        String dbPassword = System.getenv("DB_PASSWORD");
        if (dbPassword != null && !dbPassword.isEmpty()) {
            properties.setProperty("db.password", dbPassword);
        }

        // AI
        String aiApiKey = System.getenv("AI_API_KEY");
        if (aiApiKey != null && !aiApiKey.isEmpty()) {
            properties.setProperty("ai.api.key", aiApiKey);
        }

        // Email
        String emailPassword = System.getenv("EMAIL_PASSWORD");
        if (emailPassword != null && !emailPassword.isEmpty()) {
            properties.setProperty("email.password", emailPassword);
        }
    }

    // Các phương thức getter
    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    public int getIntProperty(String key, int defaultValue) {
        String value = properties.getProperty(key);
        if (value != null && !value.isEmpty()) {
            try {
                return Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                logger.warn("Invalid integer value for key: {}", key);
            }
        }
        return defaultValue;
    }

    public double getDoubleProperty(String key, double defaultValue) {
        String value = properties.getProperty(key);
        if (value != null && !value.isEmpty()) {
            try {
                return Double.parseDouble(value.trim());
            } catch (NumberFormatException e) {
                logger.warn("Invalid double value for key: {}", key);
            }
        }
        return defaultValue;
    }

    public boolean getBooleanProperty(String key, boolean defaultValue) {
        String value = properties.getProperty(key);
        if (value != null && !value.isEmpty()) {
            return Boolean.parseBoolean(value.trim());
        }
        return defaultValue;
    }

    // Helper methods cho các cấu hình cụ thể
    public String getDatabaseUrl() {
        return getProperty("db.url");
    }

    public String getDatabaseUsername() {
        return getProperty("db.username");
    }

    public String getDatabasePassword() {
        return getProperty("db.password");
    }

    public String getAIAPIKey() {
        return getProperty("ai.api.key");
    }

    public String getAIEndpoint() {
        return getProperty("ai.api.endpoint");
    }

    public String getAIModel() {
        return getProperty("ai.model");
    }

    public int getMaxBorrowDays() {
        return getIntProperty("app.max.borrow.days", 14);
    }

    public double getFinePerDay() {
        return getDoubleProperty("app.fine.per.day", 5000.0);
    }

    public int getMaxBooksPerUser() {
        return getIntProperty("app.max.books.per.user", 5);
    }
}