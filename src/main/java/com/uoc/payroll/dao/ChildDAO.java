package com.uoc.payroll.dao;

import com.uoc.payroll.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Counts minor children for family allowance
 */
public class ChildDAO {

    private final Db db;

    public ChildDAO(Db db) {
        this.db = db;
    }

    public int countMinorChildren(int employeeId, LocalDate paymentDate) throws SQLException {
        // Minor: birth_date > paymentDate - 18 years
        LocalDate threshold = paymentDate.minusYears(18);
        String sql = "SELECT COUNT(*) AS cnt FROM child WHERE employee_id = ? AND birth_date > ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setDate(2, java.sql.Date.valueOf(threshold));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("cnt");
                }
            }
        }
        return 0;
    }

    /**
     * List children for an employee.
     */
    public List<com.uoc.payroll.model.Child> findByEmployeeId(int employeeId) throws SQLException {
        String sql = "SELECT child_id, employee_id, birth_date FROM child WHERE employee_id = ? ORDER BY birth_date";
        List<com.uoc.payroll.model.Child> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new com.uoc.payroll.model.Child(
                            rs.getInt("child_id"),
                            rs.getInt("employee_id"),
                            rs.getDate("birth_date").toLocalDate()
                    ));
                }
            }
        }
        return list;
    }

    /**
     * Insert child using existing connection/transaction.
     */
    public void insertChild(int employeeId, LocalDate birthDate, Connection conn) throws SQLException {
        String sql = "INSERT INTO child (employee_id, birth_date) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, employeeId);
            ps.setDate(2, java.sql.Date.valueOf(birthDate));
            ps.executeUpdate();
        }
    }

    /**
     * Delete child by id using existing connection/transaction.
     */
    public void deleteChildById(int childId, Connection conn) throws SQLException {
        String sql = "DELETE FROM child WHERE child_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, childId);
            ps.executeUpdate();
        }
    }

    
}
