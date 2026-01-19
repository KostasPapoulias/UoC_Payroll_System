package com.uoc.payroll.dao;

import com.uoc.payroll.Db;
import com.uoc.payroll.model.SalaryCategory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for salary_category table
 */
public class SalaryCategoryDAO {
    
    private final Db db;

    public SalaryCategoryDAO(Db db) {
        this.db = db;
    }

    //Load all salary categories
    public List<SalaryCategory> findAll() throws SQLException {
        List<SalaryCategory> categories = new ArrayList<>();
        String sql = "SELECT salary_category_id, name, base_salary, family_allowance_rate, " +
                    "research_allowance, library_allowance FROM salary_category " +
                    "ORDER BY salary_category_id";
        
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                categories.add(new SalaryCategory(
                    rs.getInt("salary_category_id"),
                    rs.getString("name"),
                    rs.getBigDecimal("base_salary"),
                    rs.getBigDecimal("family_allowance_rate"),
                    rs.getBigDecimal("research_allowance"),
                    rs.getBigDecimal("library_allowance")
                ));
            }
        }
        return categories;
    }

    //Load a salary category by ID
    public SalaryCategory findById(int id) throws SQLException {
        String sql = "SELECT salary_category_id, name, base_salary, family_allowance_rate, " +
                    "research_allowance, library_allowance FROM salary_category " +
                    "WHERE salary_category_id = ?";
        
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new SalaryCategory(
                        rs.getInt("salary_category_id"),
                        rs.getString("name"),
                        rs.getBigDecimal("base_salary"),
                        rs.getBigDecimal("family_allowance_rate"),
                        rs.getBigDecimal("research_allowance"),
                        rs.getBigDecimal("library_allowance")
                    );
                }
            }
        }
        return null;
    }

    //Update salary category with new values
    public void update(SalaryCategory updated, Connection conn) throws SQLException {
        String sql = "UPDATE salary_category SET base_salary = ?, family_allowance_rate = ?, " +
                    "research_allowance = ?, library_allowance = ? " +
                    "WHERE salary_category_id = ?";
        
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBigDecimal(1, updated.getBaseSalary());
            stmt.setBigDecimal(2, updated.getFamilyAllowanceRate());
            stmt.setBigDecimal(3, updated.getResearchAllowance());
            stmt.setBigDecimal(4, updated.getLibraryAllowance());
            stmt.setInt(5, updated.getSalaryCategoryId());
            
            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Update failed - category not found: " + updated.getSalaryCategoryId());
            }
        }
    }
}
