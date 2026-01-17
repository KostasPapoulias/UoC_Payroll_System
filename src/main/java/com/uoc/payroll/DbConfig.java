package com.uoc.payroll;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Database configuration loader.
 * Loads configuration from application.properties with support for environment variable overrides.
 * Environment variables: DB_URL, DB_USER, DB_PASSWORD
 */
public class DbConfig {
    private static final Logger logger = LoggerFactory.getLogger(DbConfig.class);
    private static final String CONFIG_FILE = "application.properties";

    private final String url;
    private final String user;
    private final String password;

    /**
     * Creates a DbConfig instance by loading properties from classpath and environment variables.
     */
    public DbConfig() {
        Properties props = loadProperties();
        this.url = getConfigValue(props, "db.url", "DB_URL");
        this.user = getConfigValue(props, "db.user", "DB_USER");
        this.password = getConfigValue(props, "db.password", "DB_PASSWORD");

        logger.info("Database configuration loaded");
        logger.info("URL: {}", this.url);
        logger.info("User: {}", this.user);
    }

    /**
     * Loads properties from the application.properties file.
     * 
     * @return Properties object containing configuration
     */
    private Properties loadProperties() {
        Properties props = new Properties();
        try (InputStream input = getClass().getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (input != null) {
                props.load(input);
                logger.debug("Properties loaded from {}", CONFIG_FILE);
            } else {
                logger.warn("Could not find {} in classpath", CONFIG_FILE);
            }
        } catch (IOException e) {
            logger.error("Error loading properties: {}", e.getMessage());
        }
        return props;
    }

    /**
     * Gets a configuration value from properties or environment variable.
     * Environment variable takes precedence.
     * 
     * @param props Properties object
     * @param propertyKey Key in properties file
     * @param envVarName Name of environment variable
     * @return Configuration value
     */
    private String getConfigValue(Properties props, String propertyKey, String envVarName) {
        String envValue = System.getenv(envVarName);
        if (envValue != null && !envValue.isBlank()) {
            logger.debug("Using environment variable: {}", envVarName);
            return envValue;
        }

        // Fall back to properties file
        return props.getProperty(propertyKey, "");
    }

    /**
     * Gets the database URL.
     * 
     * @return JDBC connection URL
     */
    public String getUrl() {
        return url;
    }

    /**
     * Gets the database username.
     * 
     * @return Database user
     */
    public String getUser() {
        return user;
    }

    /**
     * Gets the database password.
     * 
     * @return Database password
     */
    public String getPassword() {
        return password;
    }
}
