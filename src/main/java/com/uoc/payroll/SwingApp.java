package com.uoc.payroll;

import com.uoc.payroll.service.EmployeeService;
import com.uoc.payroll.service.ContractService;
import com.uoc.payroll.service.SalaryPolicyService;
import com.uoc.payroll.service.PayrollService;
import com.uoc.payroll.ui.MainMenuFrame;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.swing.*;

public class SwingApp {
    
    private static final Logger logger = LoggerFactory.getLogger(SwingApp.class);
    
    public static void main(String[] args) {
        logger.info("Starting UoC Payroll Swing Application...");
        try {
            DbConfig config = new DbConfig();
            Db db = new Db(config);
            db.testConnection();
            logger.info("Database connection successful");
            EmployeeService employeeService = new EmployeeService(db);
            ContractService contractService = new ContractService(db);
            SalaryPolicyService salaryPolicyService = new SalaryPolicyService(db);
            PayrollService payrollService = new PayrollService(db);
            SwingUtilities.invokeLater(() -> {
                MainMenuFrame mainFrame = new MainMenuFrame(employeeService, contractService, salaryPolicyService, payrollService);
                mainFrame.setVisible(true);
                logger.info("Main Menu UI launched successfully");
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