package com.uoc.payroll.ui;

import com.uoc.payroll.model.EmployeeSummary;
import com.uoc.payroll.service.EmployeeService;
import com.uoc.payroll.service.EmployeeUpdateService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;
/**
 * Displays a list of all employees and allows selection for editing.
 */
public class EmployeeListFrame extends JFrame {

    private final EmployeeService employeeService;
    private JTable table;
    private DefaultTableModel tableModel;
    /**
     * Initializes the frame and initializes employee list.
     */
    public EmployeeListFrame(EmployeeService employeeService) {
        this.employeeService = employeeService;
        initializeUI();
        loadData();
    }
    /**
     * Sets up the layout , table , and action buttons.
     */
    private void initializeUI() {
        setTitle("Employee List - Select to Edit");
        setSize(800, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {"ID", "First Name", "Last Name", "Department", "Category", "Type"};
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane scrollPane = new JScrollPane(table);
        JPanel buttonPanel = new JPanel();
        
        JButton btnEdit = new JButton("Edit Selected Employee");
        btnEdit.addActionListener(e -> handleEditAction());
        
        JButton btnRefresh = new JButton("Refresh List");
        btnRefresh.addActionListener(e -> loadData());

        buttonPanel.add(btnEdit);
        buttonPanel.add(btnRefresh);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    /**
     * Shows employee list from the database and refreshes the table.
     */
    private void loadData() {
        try {
            tableModel.setRowCount(0);
            List<EmployeeSummary> employees = employeeService.findAllEmployees();
            for (EmployeeSummary emp : employees) {
                Object[] row = {
                    emp.getId(), emp.getFirstName(), emp.getLastName(),
                    emp.getDepartment(), emp.getStaffCategory(), emp.getEmploymentType()
                };
                tableModel.addRow(row);
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
    /**
     * Opens the edit window for the employee.
     */
    private void handleEditAction() {
        int selectedRow = table.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select an employee first!");
            return;
        }

        int employeeId = (int) table.getValueAt(selectedRow, 0);        
        EmployeeUpdateService updateService = new EmployeeUpdateService(employeeService.getDb());
        new ChangeInfoFrame(employeeService, updateService, employeeId).setVisible(true);
    }
}
