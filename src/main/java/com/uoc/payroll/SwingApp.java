package com.uoc.payroll;

import com.uoc.payroll.service.EmployeeService;
import com.uoc.payroll.ui.HireEmployeeFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

/**
 * Swing application entry point for UoC Payroll System
 * Initializes database connection and launches the ui
 */
public class SwingApp {
    
    private static final Logger logger = LoggerFactory.getLogger(SwingApp.class);
    
    public static void main(String[] args) {
        logger.info("Starting UoC Payroll Swing Application...");
        
        try {
            // db connection
            DbConfig config = new DbConfig();
            Db db = new Db(config);
            db.testConnection();
            logger.info("Database connection successful");

            EmployeeService employeeService = new EmployeeService(db);

            // launch UI
            SwingUtilities.invokeLater(() -> {
                HireEmployeeFrame frame = new HireEmployeeFrame(employeeService);
                frame.setVisible(true);
                logger.info("Hire Employee UI launched successfully");
            });
            
        } catch (Exception ex) {
            logger.error("Failed to start application", ex);
            JOptionPane.showMessageDialog(null, 
                "Failed to start application:\n" + ex.getMessage(),
                "Startup Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }
}
