package com.uoc.payroll.ui;
import com.uoc.payroll.model.EmployeeUpdateRequest;
import com.uoc.payroll.model.Child;
import com.uoc.payroll.service.EmployeeService;
import com.uoc.payroll.service.EmployeeService.Option;
import com.uoc.payroll.service.EmployeeUpdateService;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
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

    // Children management
    private final DefaultListModel<ChildDisplay> childrenListModel = new DefaultListModel<>();
    private JList<ChildDisplay> childrenList;
    private JTextField childBirthDateField = new JTextField();
    private final List<LocalDate> childrenToAdd = new ArrayList<>();
    private final List<Integer> childIdsToDelete = new ArrayList<>();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private final JLabel skullLabel = new JLabel("💀");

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
        setSize(520, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        setLayout(new BorderLayout(5, 5));
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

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

        // Children section
        panel.add(new JSeparator());
        panel.add(new JLabel("Children"));
        panel.add(new JLabel("Birth date (yyyy-MM-dd)"));
        panel.add(childBirthDateField);
        JButton addChildBtn = new JButton("Add Child");
        addChildBtn.addActionListener(e -> handleAddChild());
        panel.add(addChildBtn);

        childrenList = new JList<>(childrenListModel);
        childrenList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        childrenList.setVisibleRowCount(4);
        JScrollPane childScroll = new JScrollPane(childrenList);
        panel.add(new JLabel("Current / Pending Children"));
        Skull(panel);
        panel.add(childScroll);

        JButton removeChildBtn = new JButton("Remove Selected Child");
        removeChildBtn.addActionListener(e -> handleRemoveChild());
        panel.add(removeChildBtn);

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

                // load children
                childrenListModel.clear();
                List<Child> children = updateService.getChildren(employeeId);
                for (Child c : children) {
                    childrenListModel.addElement(new ChildDisplay(c.getChildId(), c.getBirthDate()));
                }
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
            
            updateService.updateEmployeeWithChildren(req, childrenToAdd, childIdsToDelete);
            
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

    private void handleAddChild() {
        String dateStr = childBirthDateField.getText().trim();
        if (dateStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter birth date", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            LocalDate birthDate = LocalDate.parse(dateStr, DATE_FORMATTER);
            if (birthDate.isAfter(LocalDate.now())) {
                JOptionPane.showMessageDialog(this, "Birth date cannot be in the future", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            childrenToAdd.add(birthDate);
            childrenListModel.addElement(new ChildDisplay(-1, birthDate));
            childBirthDateField.setText("");
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date. Use yyyy-MM-dd", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleRemoveChild() {
        int idx = childrenList.getSelectedIndex();
        if (idx < 0) {
            JOptionPane.showMessageDialog(this, "Select a child to remove", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        ChildDisplay cd = childrenListModel.getElementAt(idx);
        if (cd.childId > 0) {
            childIdsToDelete.add(cd.childId);
        } else {
            // was pending add
            childrenToAdd.remove(cd.birthDate);
        }
        childrenListModel.remove(idx);
        flashSkull(300);
    }

    private void Skull(Container parent) {
        skullLabel.setVisible(false);
        skullLabel.setFont(skullLabel.getFont().deriveFont(20f));
        parent.add(skullLabel);
    }

    private void flashSkull(int milliseconds) {
        skullLabel.setVisible(true);

        Timer t = new Timer(milliseconds, e -> skullLabel.setVisible(false));
        t.setRepeats(false);
        t.start();
    }

    private static class ChildDisplay {
        final int childId;
        final LocalDate birthDate;
        ChildDisplay(int childId, LocalDate birthDate) {
            this.childId = childId;
            this.birthDate = birthDate;
        }
        @Override
        public String toString() {
            String suffix = childId > 0 ? (" (id=" + childId + ")") : " (new)";
            return birthDate.format(DATE_FORMATTER) + suffix;
        }
    }
}