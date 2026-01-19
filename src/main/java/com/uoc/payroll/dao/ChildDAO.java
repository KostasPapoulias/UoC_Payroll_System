package com.uoc.payroll.dao;

import com.uoc.payroll.Db;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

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
}
