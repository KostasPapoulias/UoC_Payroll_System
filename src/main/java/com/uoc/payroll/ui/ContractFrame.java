package com.uoc.payroll.ui;

import com.uoc.payroll.service.ContractService;
import javax.swing.*;
import java.awt.*;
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

        JButton btnSave = new JButton("Sign Contract");
        btnSave.addActionListener(e -> handleSave());
        
        panel.add(new JLabel(""));
        panel.add(btnSave);
        
        statusLabel.setForeground(Color.BLUE);
        panel.add(statusLabel);

        JScrollPane scrollPane = new JScrollPane(panel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane);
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

            contractService.createContract(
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
                staffCategory
            );

            showSuccess("Success! Contract Signed.");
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
    }
}