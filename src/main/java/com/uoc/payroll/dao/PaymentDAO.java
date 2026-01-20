package com.uoc.payroll.dao;

import com.uoc.payroll.Db;
import com.uoc.payroll.model.PayrollRow;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.time.LocalDate;

/**
 * Persists payroll payments
 */
public class PaymentDAO {

    private final Db db;

    public PaymentDAO(Db db) {
        this.db = db;
    }

    public void insertPayment(PayrollRow row, LocalDate paymentDate, Connection conn) throws SQLException {
        String sql = "INSERT INTO payment (employee_id, payment_date, base_amount, family_allowance, other_allowance, total_amount) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, row.getEmployeeId());
            ps.setDate(2, java.sql.Date.valueOf(paymentDate));
            ps.setBigDecimal(3, row.getBaseSalary());
            ps.setBigDecimal(4, row.getFamilyAllowance());
            ps.setBigDecimal(5, row.getOtherAllowance());
            ps.setBigDecimal(6, row.getTotalSalary());
            ps.executeUpdate();
        }
    }

    /**
     * Checks if any payments already exist for the given month and category (staff+employment).
     */
    public boolean hasPaymentsForMonthCategory(int year, int month, int staffCategoryId, int employmentTypeId) throws SQLException {
        String sql = "SELECT 1 FROM payment p " +
                "JOIN employee e ON e.employee_id = p.employee_id " +
                "WHERE YEAR(p.payment_date) = ? AND MONTH(p.payment_date) = ? " +
                "AND e.staff_category_id = ? AND e.employment_type_id = ? LIMIT 1";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            ps.setInt(2, month);
            ps.setInt(3, staffCategoryId);
            ps.setInt(4, employmentTypeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
