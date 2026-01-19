package com.uoc.payroll.ui;

import com.uoc.payroll.service.EmployeeService;
import com.uoc.payroll.service.ContractService;
import com.uoc.payroll.service.SalaryPolicyService;
import com.uoc.payroll.service.PayrollService;
import javax.swing.*;
import java.awt.*;

public class MainMenuFrame extends JFrame {

    private final EmployeeService employeeService;
    private final ContractService contractService;
    private final SalaryPolicyService salaryPolicyService;
    private final PayrollService payrollService;

    public MainMenuFrame(EmployeeService employeeService, ContractService contractService, SalaryPolicyService salaryPolicyService, PayrollService payrollService) {
        this.employeeService = employeeService;
        this.contractService = contractService;
        this.salaryPolicyService = salaryPolicyService;
        this.payrollService = payrollService;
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
        btnContract.setFont(new Font("Arial", Font.BOLD, 14));
        btnContract.addActionListener(e -> openContractFrame()); 
        panel.add(btnContract);
        
        JButton btnEdit = new JButton("3. Edit Employee Details");
        btnEdit.addActionListener(e -> showPlaceholder("Edit Employee Details"));
        panel.add(btnEdit);
        
        JButton btnUpdateSalary = new JButton("4. Update Salary Categories");
        btnUpdateSalary.setFont(new Font("Arial", Font.BOLD, 14));
        btnUpdateSalary.addActionListener(e -> openUpdateSalaryCategoryFrame());
        panel.add(btnUpdateSalary);
        

           JButton btnFire = new JButton("5. Dismiss / Retire Employee");
        btnFire.setFont(new Font("Arial", Font.BOLD, 14));
        btnFire.addActionListener(e -> {
             FireEmployeeFrame fireFrame = new FireEmployeeFrame(employeeService);
             fireFrame.setVisible(true);
        });
        panel.add(btnFire);
       
           JButton btnPayroll = new JButton("6. Calculate Payroll");
           btnPayroll.addActionListener(e -> openPayrollFrame());
        panel.add(btnPayroll);

        JButton btnReports = new JButton("7. Reports / Search");
        btnEdit.setFont(new Font("Arial", Font.BOLD, 14));
        btnEdit.addActionListener(e -> openEditListFrame());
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
    
    private void openContractFrame() {
        ContractFrame frame = new ContractFrame(contractService);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    private void openUpdateSalaryCategoryFrame() {
        UpdateSalaryCategoryFrame frame = new UpdateSalaryCategoryFrame(salaryPolicyService);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setVisible(true);
    }

    private void openPayrollFrame() {
        PayrollFrame frame = new PayrollFrame(payrollService);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
    
    private void openEditListFrame() {
        EmployeeListFrame frame = new EmployeeListFrame(employeeService);
        frame.setVisible(true);
    }

    private void showPlaceholder(String title) {
        JOptionPane.showMessageDialog(this, 
            "The feature '" + title + "' will be implemented soon.", 
            "Under Construction", 
            JOptionPane.INFORMATION_MESSAGE);
    }
}