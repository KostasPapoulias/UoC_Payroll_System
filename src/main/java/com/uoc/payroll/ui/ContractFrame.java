package com.uoc.payroll.ui;

import com.uoc.payroll.service.ContractService;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ItemEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class ContractFrame extends JFrame {

    private final ContractService contractService;

    private JTextField txtFirstName = new JTextField();
    private JTextField txtLastName = new JTextField();
    private JTextField txtAddress = new JTextField();
    private JTextField txtPhone = new JTextField();
    private JComboBox<String> cmbMaritalStatus = new JComboBox<>(new String[]{"single", "married"});
    private JTextField txtBankAccount = new JTextField();
    private JTextField txtBankName = new JTextField();
    private JTextField txtSalary = new JTextField();
    private JTextField txtDuration = new JTextField();
    private JComboBox<ContractService.Option> cmbDepartment;
    private JComboBox<String> cmbStaffCategory = new JComboBox<>(new String[]{"Administrative", "Teaching"});
    
    private JLabel statusLabel = new JLabel("Ready");
    
    // Children management
    private JButton manageChildrenButton;
    private JLabel childrenSummaryLabel;
    private final List<LocalDate> childrenBirthDates = new ArrayList<>();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public ContractFrame(ContractService contractService) {
        this.contractService = contractService;
        initializeUI();
        loadDepartmentsToCombo();
    }

    private void initializeUI() {
        setTitle("Sign New Contract");
        setSize(400, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(new JLabel("First Name"));
        panel.add(txtFirstName);

        panel.add(new JLabel("Last Name"));
        panel.add(txtLastName);

        panel.add(new JLabel("Address"));
        panel.add(txtAddress);

        panel.add(new JLabel("Phone"));
        panel.add(txtPhone);

        panel.add(new JLabel("Marital Status"));
        panel.add(cmbMaritalStatus);

        panel.add(new JLabel("Bank Account"));
        panel.add(txtBankAccount);

        panel.add(new JLabel("Bank Name"));
        panel.add(txtBankName);
        
        panel.add(new JLabel("Department ID")); 
        cmbDepartment = new JComboBox<>();
        panel.add(cmbDepartment);
        
        panel.add(new JLabel("Staff Category"));
        panel.add(cmbStaffCategory);

        panel.add(new JLabel("Contract Salary (€)"));
        panel.add(txtSalary);

        panel.add(new JLabel("Duration (Months)"));
        panel.add(txtDuration);

        manageChildrenButton = new JButton("Add / Manage Children");
        manageChildrenButton.setEnabled(false);
        manageChildrenButton.addActionListener(e -> openChildrenDialog());
        childrenSummaryLabel = new JLabel("Children: 0");
        panel.add(manageChildrenButton);
        panel.add(childrenSummaryLabel);

        JButton btnSave = new JButton("Sign Contract");
        btnSave.addActionListener(e -> handleSave());
        
        panel.add(new JLabel(""));
        panel.add(btnSave);
        
        statusLabel.setForeground(Color.BLUE);
        panel.add(statusLabel);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane);

        cmbMaritalStatus.addItemListener(e -> {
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
    
    private void loadDepartmentsToCombo(){
        try{
            List<ContractService.Option> departments=contractService.loadDepartments();
            cmbDepartment.removeAllItems();
            for(int i=0; i<departments.size();i++){
                ContractService.Option department = departments.get(i);
                cmbDepartment.addItem(department);
            }
        }catch(Exception e){
            showError("ERROR LOADING DEPARTMENTS: "+e.getMessage());
        }
    }

    private void handleSave() {
        try {
            if (txtFirstName.getText().isEmpty() || txtLastName.getText().isEmpty()) {
                showError("Name is required!");
                return;
            }

            double salary = Double.parseDouble(txtSalary.getText());
            int duration = Integer.parseInt(txtDuration.getText());
            
            ContractService.Option selectedDepartment=(ContractService.Option) cmbDepartment.getSelectedItem();
            if(selectedDepartment==null){
                showError("PLEASE SELECT A DEPARTMENT");
                return;
            }
            int deptId=selectedDepartment.getId();
            
            String staffCategory = (String) cmbStaffCategory.getSelectedItem();

            contractService.createContractWithChildren(
                txtFirstName.getText(),
                txtLastName.getText(),
                txtAddress.getText(),
                txtPhone.getText(),
                (String) cmbMaritalStatus.getSelectedItem(),
                txtBankAccount.getText(),
                txtBankName.getText(),
                deptId,
                salary,
                duration,
                staffCategory,
                childrenBirthDates
            );

            showSuccess("Success! Contract Signed. (children: " + childrenBirthDates.size() + ")");
            clearFields();

        } catch (NumberFormatException ex) {
            showError("Invalid Salary or Duration (Numbers only)");
        } catch (Exception ex) {
            showError("Error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void showSuccess(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(new Color(0, 128, 0));
    }

    private void showError(String msg) {
        statusLabel.setText(msg);
        statusLabel.setForeground(Color.RED);
    }
    
    private void clearFields() {
        txtFirstName.setText("");
        txtLastName.setText("");
        txtAddress.setText("");
        txtPhone.setText("");
        txtBankAccount.setText("");
        txtBankName.setText("");
        txtSalary.setText("");
        txtDuration.setText("");
        cmbMaritalStatus.setSelectedIndex(0);
        childrenBirthDates.clear();
        updateChildrenSummary();
        manageChildrenButton.setEnabled(false);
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