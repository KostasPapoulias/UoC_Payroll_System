package com.uoc.payroll;

import com.uoc.payroll.ui.AdminMenuFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

/**
 * swing application entry point for UoC Payroll System.
 * launches the Admin Menu.
 */
public class SwingApp {
    
    private static final Logger logger = LoggerFactory.getLogger(SwingApp.class);
    
    public static void main(String[] args) {
        logger.info("Starting UoC Payroll System - Admin Menu...");
        
        try {
            //db connection
            DbConfig config = new DbConfig();
            Db db = new Db(config);
            db.testConnection();
            logger.info("Database connection successful");

            //launch Admin Menu 
            SwingUtilities.invokeLater(() -> {
                AdminMenuFrame frame = new AdminMenuFrame(db);
                frame.setVisible(true);
                logger.info("Admin Menu launched successfully");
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
