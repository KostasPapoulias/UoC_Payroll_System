package com.uoc.payroll.ui;

import com.uoc.payroll.model.PayrollRow;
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

    public PayrollFrame(PayrollService payrollService) {
        this.payrollService = payrollService;
        initUI();
    }

    private void initUI() {
        setTitle("Payroll Payment");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        topPanel.add(new JLabel("Payment Month:"));
        String[] months = {"January", "February", "March", "April", "May", "June", 
                          "July", "August", "September", "October", "November", "December"};
        monthCombo = new JComboBox<>(months);
        monthCombo.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        topPanel.add(monthCombo);
        
        topPanel.add(new JLabel("Year:"));
        Integer[] years = new Integer[31];
        for (int i = 0; i < 31; i++) {
            years[i] = 2020 + i;
        }
        yearCombo = new JComboBox<>(years);
        yearCombo.setSelectedItem(LocalDate.now().getYear());
        topPanel.add(yearCombo);

        JButton previewBtn = new JButton("Preview Payroll");
        previewBtn.addActionListener(e -> preview());
        topPanel.add(previewBtn);

        JButton payBtn = new JButton("Pay All Employees");
        payBtn.addActionListener(e -> execute());
        topPanel.add(payBtn);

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

        summaryArea = new JTextArea(5, 80);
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
    }

    private void preview() {
        try {
            LocalDate paymentDate = getLastDayOfMonth();
            List<PayrollRow> rows = payrollService.previewPayroll(paymentDate);
            populateTable(rows);
            populateSummary(rows);
            if (rows.isEmpty()) {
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
            payrollService.executePayroll(paymentDate);
            showInfo("Payroll executed successfully for " + paymentDate + ".");
            List<PayrollRow> rows = payrollService.previewPayroll(paymentDate);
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
        totalsByCategory.forEach((cat, total) -> sb.append(cat).append(": ").append(total).append("\n"));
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
