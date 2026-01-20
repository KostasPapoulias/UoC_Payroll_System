package com.uoc.payroll.ui;

import com.uoc.payroll.model.EmployeeCreateRequest;
import com.uoc.payroll.service.EmployeeService;
import com.uoc.payroll.service.EmployeeService.Option;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

import java.sql.SQLException;

/**
 * Swing UI for hiring a new employee with optional children when married.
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
    private JLabel statusLabel;

    private JButton manageChildrenButton;
    private JLabel childrenSummaryLabel;
    private final List<LocalDate> childrenBirthDates = new ArrayList<>();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public HireEmployeeFrame(EmployeeService employeeService) {
        this.employeeService = employeeService;
        initializeUI();
        loadDropdowns();
    }

    private void initializeUI() {
        setTitle("Hire Employee");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 620);
        setLocationRelativeTo(null);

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

        manageChildrenButton = new JButton("Add / Manage Children");
        manageChildrenButton.setEnabled(false);
        manageChildrenButton.addActionListener(e -> openChildrenDialog());
        childrenSummaryLabel = new JLabel("Children: 0");
        panel.add(manageChildrenButton);
        panel.add(childrenSummaryLabel);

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

        maritalStatusCombo.addItemListener(e -> {
            if (e.getStateChange() == ItemEvent.SELECTED) {
                boolean married = "married".equalsIgnoreCase((String) e.getItem());
                manageChildrenButton.setEnabled(married);
                if (!married) {
                    childrenBirthDates.clear();
                    updateChildrenSummary();
                }
            }
        });
    }

    private void loadDropdowns() {
        try {
            loadOptions(departmentCombo, employeeService.loadDepartments());
            loadOptions(staffCategoryCombo, employeeService.loadStaffCategories());
            showSuccess("Reference data loaded");
        } catch (SQLException ex) {
            showError("Failed to load reference data: " + ex.getMessage());
        }
    }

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
            int permanentTypeId = 1;
            int staffCategoryId = getSelectedId(staffCategoryCombo);
            int salaryCategoryId = (staffCategoryId == 1) ? 1 : 3;
            EmployeeCreateRequest request = new EmployeeCreateRequest(
                    firstNameField.getText(),
                    lastNameField.getText(),
                    addressField.getText(),
                    phoneField.getText(),
                    (String) maritalStatusCombo.getSelectedItem(),
                    bankAccountField.getText(),
                    bankNameField.getText(),
                    getSelectedId(departmentCombo),
                    staffCategoryId,
                    permanentTypeId,
                    salaryCategoryId
            );

            int newId = employeeService.hireEmployeeWithChildren(request, childrenBirthDates);
            showSuccess("Hired employee ID " + newId + " (children: " + childrenBirthDates.size() + ")");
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
        childrenBirthDates.clear();
        updateChildrenSummary();
        manageChildrenButton.setEnabled(false);
    }

    private void showSuccess(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(new Color(0, 128, 0));
    }

    private void showError(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(Color.RED);
    }

    private void openChildrenDialog() {
        ManageChildrenDialog dialog = new ManageChildrenDialog(this, childrenBirthDates);
        dialog.setVisible(true);
        updateChildrenSummary();
    }

    private void updateChildrenSummary() {
        childrenSummaryLabel.setText("Children: " + childrenBirthDates.size());
    }

    private static class ManageChildrenDialog extends JDialog {
        private final List<LocalDate> childrenBirthDates;
        private final DefaultListModel<String> listModel = new DefaultListModel<>();
        private final JTextField nameField = new JTextField();
        private final JTextField birthDateField = new JTextField();

        ManageChildrenDialog(Frame owner, List<LocalDate> childrenBirthDates) {
            super(owner, "Manage Children", true);
            this.childrenBirthDates = childrenBirthDates;
            buildUI();
            loadExisting();
            setSize(360, 320);
            setLocationRelativeTo(owner);
        }

        private void buildUI() {
            setLayout(new BorderLayout(5, 5));
            JPanel top = new JPanel(new GridLayout(0, 1, 4, 4));
            top.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
            top.add(new JLabel("Name"));
            top.add(nameField);
            top.add(new JLabel("Birth date (yyyy-MM-dd)"));
            top.add(birthDateField);
            JButton addBtn = new JButton("Add");
            addBtn.addActionListener(e -> addChild());
            top.add(addBtn);
            add(top, BorderLayout.NORTH);

            JList<String> list = new JList<>(listModel);
            list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            JScrollPane scroll = new JScrollPane(list);
            add(scroll, BorderLayout.CENTER);

            JButton removeBtn = new JButton("Remove Selected");
            removeBtn.addActionListener(e -> {
                int idx = list.getSelectedIndex();
                if (idx >= 0) {
                    childrenBirthDates.remove(idx);
                    listModel.remove(idx);
                }
            });

            JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            bottom.add(removeBtn);
            JButton closeBtn = new JButton("Save & Close");
            closeBtn.addActionListener(e -> dispose());
            bottom.add(closeBtn);
            add(bottom, BorderLayout.SOUTH);
        }

        private void loadExisting() {
            listModel.clear();
            for (LocalDate d : childrenBirthDates) {
                listModel.addElement(d.format(DATE_FORMATTER));
            }
        }

        private void addChild() {
            String name = nameField.getText().trim();
            String dateStr = birthDateField.getText().trim();
            if (name.isEmpty() || dateStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter both name and birth date", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                LocalDate birthDate = LocalDate.parse(dateStr, DATE_FORMATTER);
                if (birthDate.isAfter(LocalDate.now())) {
                    JOptionPane.showMessageDialog(this, "Birth date cannot be in the future", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                childrenBirthDates.add(birthDate);
                listModel.addElement(name + " - " + dateStr);
                nameField.setText("");
                birthDateField.setText("");
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "Invalid date. Use yyyy-MM-dd", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
