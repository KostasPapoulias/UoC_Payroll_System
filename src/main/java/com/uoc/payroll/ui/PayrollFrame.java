package com.uoc.payroll.ui;

import com.uoc.payroll.model.PayrollRow;
import com.uoc.payroll.model.CategoryKey;
import com.uoc.payroll.service.PayrollService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * UI for payroll preview and execution
 */
public class PayrollFrame extends JFrame {

    private final PayrollService payrollService;
    private JComboBox<String> monthCombo;
    private JComboBox<Integer> yearCombo;
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextArea summaryArea;
    private JCheckBox adminPerm;
    private JCheckBox adminCont;
    private JCheckBox teachPerm;
    private JCheckBox teachCont;

    public PayrollFrame(PayrollService payrollService) {
        this.payrollService = payrollService;
        initUI();
    }

    private void initUI() {
        setTitle("Payroll Payment");
        setSize(900, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Build header with stacked rows to avoid components being clipped
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new BoxLayout(topPanel, BoxLayout.Y_AXIS));

        // Row 1: Month/Year selectors
        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row1.add(new JLabel("Payment Month:"));
        String[] months = {"January", "February", "March", "April", "May", "June", 
                          "July", "August", "September", "October", "November", "December"};
        monthCombo = new JComboBox<>(months);
        monthCombo.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        row1.add(monthCombo);
        
        row1.add(new JLabel("Year:"));
        Integer[] years = new Integer[31];
        for (int i = 0; i < 31; i++) {
            years[i] = 2020 + i;
        }
        yearCombo = new JComboBox<>(years);
        yearCombo.setSelectedItem(LocalDate.now().getYear());
        row1.add(yearCombo);
        topPanel.add(row1);

        // Category selection panel
        JPanel catPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        catPanel.add(new JLabel("Categories:"));
        adminPerm = new JCheckBox("Administrative Permanent", true);
        adminCont = new JCheckBox("Administrative Contract", true);
        teachPerm = new JCheckBox("Teaching Permanent", true);
        teachCont = new JCheckBox("Teaching Contract", true);
        catPanel.add(adminPerm);
        catPanel.add(adminCont);
        catPanel.add(teachPerm);
        catPanel.add(teachCont);
        topPanel.add(catPanel);

        // Row 3: Action buttons
        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        // JButton previewBtn = new JButton("Preview Payroll");
        // previewBtn.addActionListener(e -> preview(true));
        // row3.add(previewBtn);
        JButton payBtn = new JButton("Pay All Employees");
        payBtn.addActionListener(e -> execute());
        row3.add(payBtn);
        topPanel.add(row3);

        String[] columns = {"Employee Name", "Salary Category", "Base Salary", "Years Multiplier",
                "Family Allowance", "Other Allowance", "Total Salary"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);

        summaryArea = new JTextArea(8, 80);
        summaryArea.setEditable(false);
        summaryArea.setLineWrap(true);
        summaryArea.setWrapStyleWord(true);
        JScrollPane summaryScroll = new JScrollPane(summaryArea);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(topPanel, BorderLayout.NORTH);
        content.add(scrollPane, BorderLayout.CENTER);
        content.add(summaryScroll, BorderLayout.SOUTH);

        setContentPane(content);

        // Auto-refresh preview on control changes (no popup on empty)
        monthCombo.addActionListener(e -> preview(false));
        yearCombo.addActionListener(e -> preview(false));
        adminPerm.addItemListener(e -> preview(false));
        adminCont.addItemListener(e -> preview(false));
        teachPerm.addItemListener(e -> preview(false));
        teachCont.addItemListener(e -> preview(false));

        // Populate initial preview
        SwingUtilities.invokeLater(() -> preview(false));
    }

    private void preview(boolean showEmptyDialog) {
        try {
            LocalDate paymentDate = getLastDayOfMonth();
            List<CategoryKey> selected = getSelectedCategories();
            List<PayrollRow> rows = payrollService.previewPayroll(paymentDate, selected);
            populateTable(rows);
            populateSummary(rows);
            if (showEmptyDialog && rows.isEmpty()) {
                showInfo("Preview returned 0 employees. Check if:\n1. Employees exist in DB (is_active=true)\n2. Salary categories are assigned\n3. Hire dates are before payment date");
            }
        } catch (Exception ex) {
            showError("Preview error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private void execute() {
        try {
            LocalDate paymentDate = getLastDayOfMonth();
            List<CategoryKey> selected = getSelectedCategories();
            payrollService.executePayroll(paymentDate, selected);
            showInfo("Payroll executed successfully for " + paymentDate + ".");
            List<PayrollRow> rows = payrollService.previewPayroll(paymentDate, selected);
            populateTable(rows);
            populateSummary(rows);
        } catch (Exception ex) {
            showError("Payroll execution error: " + ex.getMessage());
            ex.printStackTrace();
        }
    }

    private LocalDate getLastDayOfMonth() {
        int month = monthCombo.getSelectedIndex() + 1; // January = 0, so add 1
        int year = (Integer) yearCombo.getSelectedItem();
        YearMonth yearMonth = YearMonth.of(year, month);
        return yearMonth.atEndOfMonth();
    }

    private List<CategoryKey> getSelectedCategories() {
        java.util.ArrayList<CategoryKey> list = new java.util.ArrayList<>();
        if (adminPerm.isSelected()) list.add(new CategoryKey(1, 1));
        if (adminCont.isSelected()) list.add(new CategoryKey(1, 2));
        if (teachPerm.isSelected()) list.add(new CategoryKey(2, 1));
        if (teachCont.isSelected()) list.add(new CategoryKey(2, 2));
        return list;
    }

    private void populateTable(List<PayrollRow> rows) {
        tableModel.setRowCount(0);
        for (PayrollRow r : rows) {
            tableModel.addRow(new Object[]{
                    r.getEmployeeName(),
                    r.getCategoryName(),
                    r.getBaseSalary(),
                    r.getYearsMultiplier(),
                    r.getFamilyAllowance(),
                    r.getOtherAllowance(),
                    r.getTotalSalary()
            });
        }
    }

    private void populateSummary(List<PayrollRow> rows) {
        Map<String, BigDecimal> totalsByCategory = new HashMap<>();
        BigDecimal grandTotal = BigDecimal.ZERO;
        for (PayrollRow r : rows) {
            totalsByCategory.merge(r.getCategoryName(), r.getTotalSalary(), BigDecimal::add);
            grandTotal = grandTotal.add(r.getTotalSalary());
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Totals per Category:\n");
        
        // Debug: print actual category names
        System.out.println("DEBUG: Actual categories in map: " + totalsByCategory.keySet());
        
        // Display all categories in a fixed order
        String[] categories = {"Administrative Permanent", "Administrative Contract", "Teaching Permanent", "Teaching Contract"};
        for (String category : categories) {
            BigDecimal total = totalsByCategory.getOrDefault(category, BigDecimal.ZERO);
            sb.append(category).append(": ").append(total).append("\n");
        }
        
        sb.append("\nGrand Total: ").append(grandTotal);
        summaryArea.setText(sb.toString());
    }

    private void showError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showInfo(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}
