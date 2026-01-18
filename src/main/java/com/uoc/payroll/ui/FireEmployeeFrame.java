package com.uoc.payroll.ui;

import com.uoc.payroll.service.EmployeeService;
import com.uoc.payroll.service.EmployeeService.Option;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;

public class FireEmployeeFrame extends JFrame {

    private final EmployeeService employeeService;
    private JComboBox<Option> cmbEmployees;
    private JLabel lblDateInfo;
    private JLabel statusLabel;

    public FireEmployeeFrame(EmployeeService employeeService) {
        this.employeeService = employeeService;
        initializeUI();
        loadEmployees();
    }

    private void initializeUI() {
        setTitle("Dismiss / Retire Employee");
        setSize(450, 350);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(0, 1, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        LocalDate lastDayOfMonth = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());
        
        panel.add(new JLabel("Select Permanent Employee:"));
        cmbEmployees = new JComboBox<>();
        panel.add(cmbEmployees);

        lblDateInfo = new JLabel("Termination Date: " + lastDayOfMonth.toString());
        lblDateInfo.setFont(new Font("Arial", Font.BOLD, 14));
        lblDateInfo.setForeground(new Color(128, 0, 0)); // Σκούρο Κόκκινο
        panel.add(lblDateInfo);
        
        panel.add(new JLabel("Reason:"));
        String[] reasons = {"Retirement", "Dismissal"};
        panel.add(new JComboBox<>(reasons));

        JButton btnFire = new JButton("CONFIRM TERMINATION");
        btnFire.setBackground(Color.RED);
        btnFire.setForeground(Color.WHITE);
        btnFire.setFont(new Font("Arial", Font.BOLD, 12));

        btnFire.addActionListener(e -> handleFire());
        panel.add(btnFire);

        statusLabel = new JLabel("Ready");
        panel.add(statusLabel);

        add(panel);
    }

    private void loadEmployees() {
        try {
            List<Option> employees = employeeService.loadActivePermanentEmployees();
            cmbEmployees.removeAllItems();
            for (Option emp : employees) {
                cmbEmployees.addItem(emp);
            }
            
            if (employees.isEmpty()) {
                statusLabel.setText("No active permanent employees found.");
                statusLabel.setForeground(Color.RED);
                cmbEmployees.setEnabled(false);
            } else {
                statusLabel.setText("Ready");
                statusLabel.setForeground(Color.BLACK);
                cmbEmployees.setEnabled(true);
            }
            
        } catch (Exception e) {
            statusLabel.setText("Error loading employees: " + e.getMessage());
            statusLabel.setForeground(Color.RED);
        }
    }

    private void handleFire() {
        Option selected = (Option) cmbEmployees.getSelectedItem();
        if (selected == null) return;

        int response = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to dismiss " + selected.toString() + "?\n" +
            "The employee will be deactivated effectively on " + LocalDate.now().with(TemporalAdjusters.lastDayOfMonth()) + ".\n" +
            "Full salary will be paid for this month.",
            "Confirm Action", JOptionPane.YES_NO_OPTION);

        if (response == JOptionPane.YES_OPTION) {
            try {
                employeeService.fireEmployee(selected.getId());
                
                statusLabel.setText("Success! Employee dismissed.");
                statusLabel.setForeground(new Color(0, 128, 0));
                loadEmployees(); 
            } catch (Exception ex) {
                statusLabel.setText("Error: " + ex.getMessage());
                statusLabel.setForeground(Color.RED);
            }
        }
    }
}