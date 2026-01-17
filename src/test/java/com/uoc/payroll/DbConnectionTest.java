package com.uoc.payroll;

import java.sql.Connection;
import java.sql.SQLException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static org.junit.jupiter.api.Assertions.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Integration tests for database connectivity.
 * Tests are skipped if database is not available.
 */
@DisplayName("Database Connection Tests")
public class DbConnectionTest {
    private static final Logger logger = LoggerFactory.getLogger(DbConnectionTest.class);
    private DbConfig config;
    private Db db;

    @BeforeEach
    void setUp() {
        config = new DbConfig();
        db = new Db(config);
    }

    @Test
    @DisplayName("Should successfully establish a database connection")
    void testDatabaseConnection() {
        boolean connected = db.testConnection();
        assumeTrue(connected, "Database is not available - skipping test");

        // Verify connection works
        try (Connection conn = db.getConnection()) {
            assertNotNull(conn, "Connection should not be null");
            assertFalse(conn.isClosed(), "Connection should be open");
            logger.info("Database connection test passed");
        } catch (SQLException e) {
            fail("Failed to establish connection: " + e.getMessage());
        }
    }

    @Test
    @DisplayName("Should load database configuration")
    void testConfigurationLoading() {
        assertNotNull(config.getUrl(), "Database URL should be configured");
        assertNotNull(config.getUser(), "Database user should be configured");
        assertFalse(config.getUrl().isBlank(), "Database URL should not be empty");
        logger.info("Configuration loading test passed");
    }

    @Test
    @DisplayName("Should handle connection gracefully when database is unavailable")
    void testConnectionFailureHandling() {

        DbConfig failConfig = new DbConfig();
        Db failDb = new Db(failConfig);

        if (failDb.testConnection()) {
            logger.info("Database is available - skipping failure handling test");
            return;
        }

        // Verify that calling getConnection throws SQLException
        assertThrows(SQLException.class, failDb::getConnection,
                "getConnection should throw SQLException when database is unavailable");
    }
}
