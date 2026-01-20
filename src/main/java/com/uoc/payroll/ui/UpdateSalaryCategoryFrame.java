package com.uoc.payroll.ui;

import com.uoc.payroll.model.SalaryCategory;
import com.uoc.payroll.service.SalaryPolicyService;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * UI for updating salary categories.
 */
public class UpdateSalaryCategoryFrame extends JFrame {
    
    private final SalaryPolicyService service;
    
    private JComboBox<SalaryCategory> categoryCombo;
    private JLabel baseSalaryLabel;
    private JTextField baseSalaryField;
    private JTextField familyRateField;
    private JLabel researchLabel;
    private JTextField researchAllowanceField;
    private JLabel libraryLabel;
    private JTextField libraryAllowanceField;
    private JLabel statusLabel;

    public UpdateSalaryCategoryFrame(SalaryPolicyService service) {
        this.service = service;
        initializeUI();
        loadCategories();
    }

    private void initializeUI() {
        setTitle("Update Salary Categories");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 320);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(7, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        categoryCombo = new JComboBox<>();
        categoryCombo.addActionListener(e -> onCategorySelected());
        
        baseSalaryField = new JTextField();
        familyRateField = new JTextField();
        researchAllowanceField = new JTextField();
        libraryAllowanceField = new JTextField();

        panel.add(new JLabel("Salary Category:"));
        panel.add(categoryCombo);

        baseSalaryLabel = new JLabel("Base Salary:");
        panel.add(baseSalaryLabel);
        panel.add(baseSalaryField);

        panel.add(new JLabel("Family Allowance Rate:"));
        panel.add(familyRateField);

        researchLabel = new JLabel("Research Allowance:");
        panel.add(researchLabel);
        panel.add(researchAllowanceField);

        libraryLabel = new JLabel("Library Allowance:");
        panel.add(libraryLabel);
        panel.add(libraryAllowanceField);

        JButton updateButton = new JButton("Update");
        updateButton.addActionListener(e -> handleUpdate());
        panel.add(new JLabel(""));
        panel.add(updateButton);

        statusLabel = new JLabel("Ready");
        statusLabel.setForeground(Color.BLUE);
        panel.add(new JLabel("Status:"));
        panel.add(statusLabel);

        add(panel);
    }

    /**
     * Load all salary categories from database.
     */
    private void loadCategories() {
        try {
            List<SalaryCategory> categories = service.getAllCategories();
            categoryCombo.removeAllItems();
            for (SalaryCategory cat : categories) {
                categoryCombo.addItem(cat);
            }
            if (categoryCombo.getItemCount() > 0) {
                categoryCombo.setSelectedIndex(0);
            }
            showSuccess("Categories loaded");
        } catch (SQLException ex) {
            showError("Failed to load categories: " + ex.getMessage());
        }
    }

    /**
     * When a category is selected, pre-fill fields with current values.
     */
    private void onCategorySelected() {
        SalaryCategory selected = (SalaryCategory) categoryCombo.getSelectedItem();
        if (selected != null) {
            baseSalaryField.setText(selected.getBaseSalary().toString());
            familyRateField.setText(selected.getFamilyAllowanceRate().toString());
            researchAllowanceField.setText(selected.getResearchAllowance().toString());
            libraryAllowanceField.setText(selected.getLibraryAllowance().toString());
            updateAllowanceVisibility(selected);
        }
    }

    private void updateAllowanceVisibility(SalaryCategory selected) {
        String name = selected.getName() != null ? selected.getName().toLowerCase() : "";
        boolean isTeaching = name.contains("teach");
        boolean isAdministrative = name.contains("admin");
        boolean isContract = name.contains("contract");
        boolean isPermanent = name.contains("permanent");

        boolean showResearch = isTeaching&&isPermanent; // hide for administrative
        boolean showLibrary = isTeaching&&isContract;       // hide for teaching
        boolean showBase = isPermanent;          // hide base salary for contracts

        researchLabel.setVisible(showResearch);
        researchAllowanceField.setVisible(showResearch);

        libraryLabel.setVisible(showLibrary);
        libraryAllowanceField.setVisible(showLibrary);

        baseSalaryLabel.setVisible(showBase);
        baseSalaryField.setVisible(showBase);
    }

    /**
     * Handle update button click and call service.
     */
    private void handleUpdate() {
        try {
            SalaryCategory selected = (SalaryCategory) categoryCombo.getSelectedItem();
            if (selected == null) {
                showError("No category selected");
                return;
            }

            BigDecimal newBase = new BigDecimal(baseSalaryField.getText().trim());
            BigDecimal newRate = new BigDecimal(familyRateField.getText().trim());
            BigDecimal newResearch = new BigDecimal(researchAllowanceField.getText().trim());
            BigDecimal newLibrary = new BigDecimal(libraryAllowanceField.getText().trim());

            // Create updated category
            SalaryCategory updated = new SalaryCategory(
                selected.getSalaryCategoryId(),
                selected.getName(),
                newBase,
                newRate,
                newResearch,
                newLibrary
            );

            // Call service
            service.updateCategory(updated);
            
            showSuccess("Category updated successfully!");
            loadCategories(); // Refresh list
            
        } catch (NumberFormatException ex) {
            showError("Invalid number format");
        } catch (IllegalArgumentException ex) {
            showError(ex.getMessage());
        } catch (SQLException ex) {
            showError("Database error: " + ex.getMessage());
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
}
