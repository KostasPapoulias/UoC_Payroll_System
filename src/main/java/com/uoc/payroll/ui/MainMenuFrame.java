package com.uoc.payroll.ui;

import com.uoc.payroll.service.EmployeeService;
import javax.swing.*;
import java.awt.*;

public class MainMenuFrame extends JFrame {

    private final EmployeeService employeeService;

    public MainMenuFrame(EmployeeService employeeService) {
        this.employeeService = employeeService;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("UoC Payroll System - Main Menu");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(400, 500);
        setLocationRelativeTo(null);

       
        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JButton btnHire = new JButton("1. Add Employee (Permanent)");
        btnHire.setFont(new Font("Arial", Font.BOLD, 14));
        btnHire.addActionListener(e -> openHireFrame());
        panel.add(btnHire);
      
        JButton btnContract = new JButton("2. Add Employee (Contract)");
        btnContract.addActionListener(e -> showPlaceholder("Sign Contract"));
        panel.add(btnContract);
        
        JButton btnEdit = new JButton("3. Edit Employee Details");
        btnEdit.addActionListener(e -> showPlaceholder("Edit Employee Details"));
        panel.add(btnEdit);
        
        JButton btnPayroll = new JButton("4. Calculate Payroll");
        btnPayroll.addActionListener(e -> showPlaceholder("Calculate Payroll"));
        panel.add(btnPayroll);

        JButton btnHistory = new JButton("5. Employee History");
        btnHistory.addActionListener(e -> showPlaceholder("Employee History"));
        panel.add(btnHistory);
       
        JButton btnReports = new JButton("6. Reports / Search");
        btnReports.addActionListener(e -> showPlaceholder("Reports"));
        panel.add(btnReports);
       
        JButton btnExit = new JButton("Exit");
        btnExit.setForeground(Color.RED);
        btnExit.addActionListener(e -> System.exit(0));
        panel.add(btnExit);

        add(panel);
    }

    private void openHireFrame() {
        HireEmployeeFrame frame = new HireEmployeeFrame(employeeService);
        
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        frame.setVisible(true);
    }

    private void showPlaceholder(String title) {
        JOptionPane.showMessageDialog(this, 
            "The feature '" + title + "' will be implemented soon.", 
            "Under Construction", 
            JOptionPane.INFORMATION_MESSAGE);
    }
}