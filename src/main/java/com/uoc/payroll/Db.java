package com.uoc.payroll;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Database connection manager.
 * Provides simple methods to obtain database connections.
 * Supports try-with-resources pattern for automatic connection closure.
 */
public class Db {
    private static final Logger logger = LoggerFactory.getLogger(Db.class);
    private final DbConfig config;

    /**
     * Creates a Db instance with configuration.
     * 
     * @param config Database configuration
     */
    public Db(DbConfig config) {
        this.config = config;
    }

    /**
     * Gets a new database connection.
     * The connection should be used in a try-with-resources block to ensure proper closure.
     * 
     * @return A new Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        try {
            logger.debug("Attempting to connect to: {}", config.getUrl());
            Connection conn = DriverManager.getConnection(
                    config.getUrl(),
                    config.getUser(),
                    config.getPassword()
            );
            logger.debug("Connection established successfully");
            return conn;
        } catch (SQLException e) {
            logger.error("Failed to connect to database: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Tests the database connection.
     * 
     * @return true if connection is successful, false otherwise
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            logger.info("Database connection test successful");
            return true;
        } catch (SQLException e) {
            logger.error("Database connection test failed: {}", e.getMessage());
            return false;
        }
    }
}
