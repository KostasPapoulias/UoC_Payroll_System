package com.uoc.payroll.ui;
import com.uoc.payroll.model.EmployeeUpdateRequest;
import com.uoc.payroll.service.EmployeeService;
import com.uoc.payroll.service.EmployeeService.Option;
import com.uoc.payroll.service.EmployeeUpdateService;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Frame for editing existing employee details.
 */
public class ChangeInfoFrame extends JFrame { 

    private final EmployeeService employeeService;
    private final EmployeeUpdateService updateService;
    private final int employeeId;

    private JTextField firstNameField = new JTextField();
    private JTextField lastNameField = new JTextField();
    private JTextField addressField = new JTextField();
    private JTextField phoneField = new JTextField();
    private JComboBox<String> maritalStatusCombo = new JComboBox<>(new String[]{"single", "married"});
    private JTextField bankAccountField = new JTextField();
    private JTextField bankNameField = new JTextField();
    
    private JComboBox<Option> departmentCombo = new JComboBox<>();
    private JComboBox<Option> staffCategoryCombo = new JComboBox<>();
    private JComboBox<Option> salaryCategoryCombo = new JComboBox<>();
    
    private Integer currentEmploymentTypeId;

    public ChangeInfoFrame(EmployeeService employeeService, EmployeeUpdateService updateService, int employeeId) {
        this.employeeService = employeeService;
        this.updateService = updateService;
        this.employeeId = employeeId;
        
        initializeUI();
        loadDropdowns();
        loadEmployeeData();
    }
    /**
     * Sets up the window layout and adds all UI components.
     */
    private void initializeUI() {
        setTitle("Change Employee Info - ID: " + employeeId); 
        setSize(480, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        panel.add(new JLabel("First Name")); 
        panel.add(firstNameField);
        panel.add(new JLabel("Last Name")); 
        panel.add(lastNameField);
        panel.add(new JLabel("Address")); 
        panel.add(addressField);
        panel.add(new JLabel("Phone")); 
        panel.add(phoneField);
        panel.add(new JLabel("Marital Status")); 
        panel.add(maritalStatusCombo);
        panel.add(new JLabel("Bank Account")); 
        panel.add(bankAccountField);
        panel.add(new JLabel("Bank Name")); 
        panel.add(bankNameField);
        
        panel.add(new JLabel("Department")); 
        panel.add(departmentCombo);
        panel.add(new JLabel("Staff Category")); 
        panel.add(staffCategoryCombo);
        panel.add(new JLabel("Salary Category")); 
        panel.add(salaryCategoryCombo);

        JButton btnSave = new JButton("Save Changes");
        btnSave.addActionListener(e -> handleUpdate());
        btnSave.setBackground(new Color(220, 255, 220));
        
        panel.add(new JLabel("")); 
        panel.add(btnSave);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane);
    }
    /**
     * Makes the dropdown lists with data from the database.
     */
    private void loadDropdowns() {
        try {
            fillCombo(departmentCombo, employeeService.loadDepartments());
            fillCombo(staffCategoryCombo, employeeService.loadStaffCategories());
            fillCombo(salaryCategoryCombo, employeeService.loadSalaryCategories());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading dropdowns: " + ex.getMessage());
        }
    }
    /**
     * Helper for a combo box with options.
     */
    private void fillCombo(JComboBox<Option> box, List<Option> options) {
        box.removeAllItems();
        for(Option o : options) box.addItem(o);
    }
    /**
     * Displays the data for the employee.
     */
    private void loadEmployeeData() {
        try {
            EmployeeUpdateRequest emp = updateService.getEmployeeById(employeeId);
            
            if (emp != null) {
                firstNameField.setText(emp.getFirstName());
                lastNameField.setText(emp.getLastName());
                addressField.setText(emp.getAddress());
                phoneField.setText(emp.getPhone());
                maritalStatusCombo.setSelectedItem(emp.getMaritalStatus());
                bankAccountField.setText(emp.getBankAccount());
                bankNameField.setText(emp.getBankName());

                setSelectedId(departmentCombo, emp.getDepartmentId());
                setSelectedId(staffCategoryCombo, emp.getStaffCategoryId());
                setSelectedId(salaryCategoryCombo, emp.getSalaryCategoryId());
                
                this.currentEmploymentTypeId = emp.getEmploymentTypeId();
            } else {
                JOptionPane.showMessageDialog(this, "Employee not found (ID: " + employeeId + ")");
                dispose();
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }
    /**
     * Collects the data and changes the employee data to the database.
     */
    private void handleUpdate() {
        try {
            EmployeeUpdateRequest req = new EmployeeUpdateRequest(
                employeeId,
                firstNameField.getText(),
                lastNameField.getText(),
                addressField.getText(),
                phoneField.getText(),
                (String) maritalStatusCombo.getSelectedItem(),
                bankAccountField.getText(),
                bankNameField.getText(),
                getSelectedId(departmentCombo),
                getSelectedId(staffCategoryCombo),
                this.currentEmploymentTypeId,
                getSelectedId(salaryCategoryCombo)
            );
            
            updateService.updateEmployee(req);
            
            JOptionPane.showMessageDialog(this, "Employee updated successfully!");
            dispose();

        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Validation Error", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    /**
     * Selects a dropdown item based on the ID.
     */
    private void setSelectedId(JComboBox<Option> combo, Integer id) {
        if (id == null) return;
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getId() == id) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }
    /**
     * Retrieves the ID of  the dropdown item.
     */
    private Integer getSelectedId(JComboBox<Option> combo) {
        Option o = (Option) combo.getSelectedItem();
        return o != null ? o.getId() : null;
    }
}