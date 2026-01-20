// package com.uoc.payroll.ui;

// import com.uoc.payroll.Db;
// import com.uoc.payroll.service.EmployeeService;
// import com.uoc.payroll.service.SalaryPolicyService;

// import javax.swing.*;
// import java.awt.*;

// /**
//  * Main Admin Menu for UoC Payroll System.
//  */
// public class AdminMenuFrame extends JFrame {
    
//     private final Db db;
//     private final EmployeeService employeeService;
//     private final SalaryPolicyService salaryPolicyService;

//     public AdminMenuFrame(Db db) {
//         this.db = db;
//         this.employeeService = new EmployeeService(db);
//         this.salaryPolicyService = new SalaryPolicyService(db);
//         initializeUI();
//     }

//     private void initializeUI() {
//         setTitle("UoC Payroll System - Admin Menu");
//         setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
//         setSize(400, 300);
//         setLocationRelativeTo(null);

//         JPanel panel = new JPanel(new GridLayout(5, 1, 10, 10));
//         panel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));

//         JLabel titleLabel = new JLabel("Admin Menu", SwingConstants.CENTER);
//         titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
//         panel.add(titleLabel);

//         JButton hireButton = new JButton("Hire Employee");
//         hireButton.addActionListener(e -> openHireEmployee());
//         panel.add(hireButton);

//         JButton updateSalariesButton = new JButton("Update Salary Categories");
//         updateSalariesButton.addActionListener(e -> openUpdateSalaryCategories());
//         panel.add(updateSalariesButton);


//         add(panel);
//     }

//     /**
//      * Hire Employee window.
//      */
//     private void openHireEmployee() {
//         HireEmployeeFrame frame = new HireEmployeeFrame(employeeService);
//         frame.setVisible(true);
//     }

//     /**
//      * Update Salary Categories window.
//      */
//     private void openUpdateSalaryCategories() {
//         UpdateSalaryCategoryFrame frame = new UpdateSalaryCategoryFrame(salaryPolicyService);
//         frame.setVisible(true);
//     }

// }
