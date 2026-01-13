package com.linkshortener.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class AppConfig {
    private static AppConfig instance;
    private final Properties properties;

    private AppConfig() {
        properties = new Properties();
        loadProperties();
    }

    public static AppConfig getInstance() {
        if (instance == null) {
            instance = new AppConfig();
        }
        return instance;
    }

    private void loadProperties() {
        try (InputStream input = getClass().getClassLoader()
                .getResourceAsStream("application.properties")) {
            if (input == null) {
                throw new RuntimeException("Unable to find application.properties");
            }
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load configuration", e);
        }
    }

    public int getLinkTtlHours() {
        return Integer.parseInt(properties.getProperty("link.ttl.hours", "24"));
    }

    public int getDefaultClickLimit() {
        return Integer.parseInt(properties.getProperty("link.default.click.limit", "100"));
    }

    public int getShortLinkLength() {
        return Integer.parseInt(properties.getProperty("link.short.length", "6"));
    }

    public String getBaseUrl() {
        return properties.getProperty("app.base.url", "clck.ru/");
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }
}