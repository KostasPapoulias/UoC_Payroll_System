package com.uoc.payroll.ui;

import com.uoc.payroll.model.EmployeeCreateRequest;
import com.uoc.payroll.service.EmployeeService;
import com.uoc.payroll.service.EmployeeService.Option;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Swing UI for hiring a new employee
 */
public class HireEmployeeFrame extends JFrame {

    private final EmployeeService employeeService;

    private JTextField firstNameField;
    private JTextField lastNameField;
    private JTextField addressField;
    private JTextField phoneField;
    private JComboBox<String> maritalStatusCombo;
    private JTextField bankAccountField;
    private JTextField bankNameField;
    private JComboBox<Option> departmentCombo;
    private JComboBox<Option> staffCategoryCombo;
    private JComboBox<Option> employmentTypeCombo;
    private JComboBox<Option> salaryCategoryCombo;
    private JLabel statusLabel;

    public HireEmployeeFrame(EmployeeService employeeService) {
        this.employeeService = employeeService;
        initializeUI();
        loadDropdowns();
    }

    private void initializeUI() {
        setTitle("Hire Employee");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 520);
        setLocationRelativeTo(null);

        //JPanel panel = new JPanel(new GridLayout(12, 2, 10, 10));
        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));


        firstNameField = new JTextField();
        lastNameField = new JTextField();
        addressField = new JTextField();
        phoneField = new JTextField();
        maritalStatusCombo = new JComboBox<>(new String[] {"single", "married"});
        bankAccountField = new JTextField();
        bankNameField = new JTextField();
        departmentCombo = new JComboBox<>();
        staffCategoryCombo = new JComboBox<>();
        employmentTypeCombo = new JComboBox<>();
        salaryCategoryCombo = new JComboBox<>();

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

        panel.add(new JLabel("Employment Type"));
        panel.add(employmentTypeCombo);

        panel.add(new JLabel("Salary Category"));
        panel.add(salaryCategoryCombo);



        JButton hireButton = new JButton("Hire Employee");
        hireButton.addActionListener(e -> handleHire());
        panel.add(new JLabel(""));
        panel.add(hireButton);

        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(Color.BLUE);
        panel.add(new JLabel("Status"));
        panel.add(statusLabel);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16); 
        add(scrollPane);
    }

    private void loadDropdowns() {
        
        try {
            loadOptions(departmentCombo, employeeService.loadDepartments());
            loadOptions(staffCategoryCombo, employeeService.loadStaffCategories());
            loadOptions(employmentTypeCombo, employeeService.loadEmploymentTypes());
            loadOptions(salaryCategoryCombo, employeeService.loadSalaryCategories());
            showSuccess("Reference data loaded");
        } catch (SQLException ex) {
            showError("Failed to load reference data: " + ex.getMessage());
        }
    }


    //
    private void loadOptions(JComboBox<Option> combo, List<Option> options) {
        combo.removeAllItems();
        for (Option opt : options) {
            combo.addItem(opt);
        }
        if (combo.getItemCount() > 0) {
            combo.setSelectedIndex(0);
        }
    }

    private void handleHire() {
        try {
            EmployeeCreateRequest request = new EmployeeCreateRequest(
                    firstNameField.getText(),
                    lastNameField.getText(),
                    addressField.getText(),
                    phoneField.getText(),
                    (String) maritalStatusCombo.getSelectedItem(),
                    bankAccountField.getText(),
                    bankNameField.getText(),
                    getSelectedId(departmentCombo),
                    getSelectedId(staffCategoryCombo),
                    getSelectedId(employmentTypeCombo),
                    getSelectedId(salaryCategoryCombo)
            );

            int newId = employeeService.hireEmployee(request);
            showSuccess("Hired employee ID " + newId);
            clearFields();

        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
        }
    }



    private Integer getSelectedId(JComboBox<Option> combo) {
        Option opt = (Option) combo.getSelectedItem();
        return opt != null ? opt.getId() : null;
    }


    private void clearFields() {
        firstNameField.setText("");
        lastNameField.setText("");
        addressField.setText("");
        phoneField.setText("");
        bankAccountField.setText("");
        bankNameField.setText("");
        maritalStatusCombo.setSelectedIndex(0);
        if (departmentCombo.getItemCount() > 0) departmentCombo.setSelectedIndex(0);
        if (staffCategoryCombo.getItemCount() > 0) staffCategoryCombo.setSelectedIndex(0);
        if (employmentTypeCombo.getItemCount() > 0) employmentTypeCombo.setSelectedIndex(0);
        if (salaryCategoryCombo.getItemCount() > 0) salaryCategoryCombo.setSelectedIndex(0);
    }


    private void showSuccess(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(new Color(0, 128, 0));
    }



    private void showError(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(Color.RED);
    }
}
