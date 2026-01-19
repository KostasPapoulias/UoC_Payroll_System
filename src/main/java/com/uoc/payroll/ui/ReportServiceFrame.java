package com.uoc.payroll.ui;

import com.uoc.payroll.service.ReportService;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class ReportServiceFrame extends JFrame {

    private final ReportService reportService;
    private JTable resultTable;
    private JTextArea sqlTextArea;
    public ReportServiceFrame(ReportService reportService) {
        this.reportService = reportService;
        initializeUI();
    }

    private void initializeUI() {
        setTitle("Questions / SQL commands");
        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        /*Result panel/table ui*/
        resultTable = new JTable();
        JScrollPane tableScroll = new JScrollPane(resultTable);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        
        String[] reportOptions = {
            "Select a Report...",
            "1. Payroll Status by Staff Category",                 
            "2. Max, Min, Avg Salary by Staff Category",            
            "3. Avg Salary Increase by Period (Hire Year)",        
            "4. Details and Payroll of a Specific Employee",        
            "5. Total Payroll Cost by Staff Category"              
        };
        
        JComboBox<String> comboReports = new JComboBox<>(reportOptions);
        comboReports.setPreferredSize(new Dimension(350, 30));
        
        /*Selection dropdown ui*/
        JButton btnRunReport = new JButton("Run Report");
        btnRunReport.setBackground(new Color(220, 230, 255));
        topPanel.add(new JLabel("Available Reports:"));
        topPanel.add(comboReports);
        topPanel.add(btnRunReport);
        btnRunReport.addActionListener(e -> {
            int index = comboReports.getSelectedIndex();
            try {
                if (index == 1) {                     
                    resultTable.setModel(reportService.getPayStatus_Category());
                
                } else if (index == 2) {                    
                    resultTable.setModel(reportService.getSalary_Category());               
                } else if (index == 3) {                    
                    resultTable.setModel(reportService.getAvgSalary_Period());               
                } else if (index == 4) { 
                    String name = JOptionPane.showInputDialog(this, "Enter Employee Last Name:");
                    if (name != null && !name.trim().isEmpty()) {
                        resultTable.setModel(reportService.getEmpDetailsPL(name.trim()));
                    }               
                } else if (index == 5) {                    
                    resultTable.setModel(reportService.getTotalCost_Category());
                
                } else {
                    JOptionPane.showMessageDialog(this, "Please select a valid report from the list.");
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error executing report: " + ex.getMessage(), "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        });
        /*Sql box ui*/
        JPanel customPanel = new JPanel(new BorderLayout(10, 10));
        customPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        sqlTextArea = new JTextArea(4, 50);
        sqlTextArea.setFont(new Font("Monospaced", Font.PLAIN, 14)); 
        sqlTextArea.setText("SELECT * FROM employee");
        JScrollPane sqlScroll = new JScrollPane(sqlTextArea);
        JButton btnExecuteCustom = new JButton("Execute SQL");
        btnExecuteCustom.setPreferredSize(new Dimension(120, 50));
        customPanel.add(new JLabel("Enter your SQL Query below:"), BorderLayout.NORTH);
        customPanel.add(sqlScroll, BorderLayout.CENTER);
        customPanel.add(btnExecuteCustom, BorderLayout.EAST);
        btnExecuteCustom.addActionListener(e -> {
            String sql = sqlTextArea.getText().trim();
            try {
                resultTable.setModel(reportService.executeCustomQuery(sql));
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "SQL Error: " + ex.getMessage(), "Query Failed", JOptionPane.ERROR_MESSAGE);
            }
        });
        /*Tabs ui*/
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.addTab("Predefined Reports", topPanel);
        tabbedPane.addTab("Custom SQL Console", customPanel);
        add(tabbedPane, BorderLayout.NORTH); 
        add(tableScroll, BorderLayout.CENTER);
    }
}