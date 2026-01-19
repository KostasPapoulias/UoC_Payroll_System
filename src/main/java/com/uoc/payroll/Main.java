package com.uoc.payroll;



import java.sql.Connection;

import java.sql.PreparedStatement;

import java.sql.ResultSet;

import java.sql.SQLException;

import org.slf4j.Logger;

import org.slf4j.LoggerFactory;



/**

 * Main application entry point for UoC Payroll System.

 * Connects to the database, tests the connection, and retrieves department data.

 */

public class Main {

    private static final Logger logger = LoggerFactory.getLogger(Main.class);



    public static void main(String[] args) {

        logger.info("Starting UoC Payroll System");



        DbConfig config = new DbConfig();

        Db db = new Db(config);



        if (!testConnection(db)) {

            logger.error("Failed to establish database connection. Exiting.");

            System.exit(1);

        }



        System.out.println("Connected OK");



        // Retrieve and display departments

        displayDepartments(db);
        displayEmployees(db);



        logger.info("Application finished successfully");

    }



    /**

     * Tests the database connection with a simple SELECT query.

     * 

     * @param db Database manager

     * @return true if connection is successful

     */

    private static boolean testConnection(Db db) {

        try (Connection conn = db.getConnection();

             PreparedStatement stmt = conn.prepareStatement("SELECT 1")) {

            

            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {

                logger.info("Connection test successful");

                return true;

            }

        } catch (SQLException e) {

            logger.error("Connection test failed: {}", e.getMessage());

        }

        return false;

    }



    /**

     * Retrieves and displays all departments from the database.

     * Uses PreparedStatement for safe query execution.

     * 

     * @param db Database manager

     */

    private static void displayDepartments(Db db) {

        String query = "SELECT department_id, name FROM department";



        try (Connection conn = db.getConnection();

             PreparedStatement stmt = conn.prepareStatement(query)) {

            

            logger.debug("Executing query: {}", query);

            ResultSet rs = stmt.executeQuery();



            System.out.println("\nDepartments:");

            System.out.println("-".repeat(50));



            boolean hasResults = false;

            while (rs.next()) {

                hasResults = true;

                int departmentId = rs.getInt("department_id");

                String name = rs.getString("name");

                System.out.printf("Department ID: %d, Name: %s%n", departmentId, name);

            }



            if (!hasResults) {

                System.out.println("No departments found.");

            }

            System.out.println("-".repeat(50));



        } catch (SQLException e) {

            logger.error("Error retrieving departments: {}", e.getMessage());

            e.printStackTrace();

        }

    }
    public static void displayEmployees(Db db) {
        String query = "SELECT employee_id, first_name, last_name, hire_date FROM employee";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            System.out.println("\n--- EMPLOYEE LIST ---");
            System.out.printf("%-5s | %-20s | %-20s | %-15s%n", "ID", "First Name", "Last Name", "Hire Date");
            System.out.println("-----------------------------------------------------------------------");

            boolean found = false;
            while (rs.next()) {
                found = true;
                int id = rs.getInt("employee_id");
                String fName = rs.getString("first_name");
                String lName = rs.getString("last_name");
                java.sql.Date hDate = rs.getDate("hire_date");

                System.out.printf("%-5d | %-20s | %-20s | %-15s%n", id, fName, lName, hDate);
            }

            if (!found) {
                System.out.println("(!) Ο πίνακας employee είναι άδειος.");
            }
            System.out.println("-----------------------------------------------------------------------\n");

        } catch (SQLException e) {
            logger.error("Σφάλμα κατά την ανάκτηση υπαλλήλων: {}", e.getMessage());
        }
    }

}

