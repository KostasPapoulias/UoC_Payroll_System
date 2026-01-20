package com.uoc.payroll.service;

import com.uoc.payroll.Db;
import com.uoc.payroll.dao.SalaryCategoryDAO;
import com.uoc.payroll.model.SalaryCategory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 *Update Base Salaries and Allowances.
 */
public class SalaryPolicyService {
    
    private static final Logger logger = LoggerFactory.getLogger(SalaryPolicyService.class);
    private final Db db;
    private final SalaryCategoryDAO dao;

    public SalaryPolicyService(Db db) {
        this.db = db;
        this.dao = new SalaryCategoryDAO(db);
    }

    //Load all salary categories
    public List<SalaryCategory> getAllCategories() throws SQLException {
        return dao.findAll();
    }

    //Load a specific category by ID
    public SalaryCategory getCategoryById(int id) throws SQLException {
        return dao.findById(id);
    }

    //Update a salary category 
    public void updateCategory(SalaryCategory newValues) throws SQLException {
        logger.info("Updating salary category {}", newValues.getSalaryCategoryId());
        
        Connection conn = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);
            
            // Load current values
            SalaryCategory current = dao.findById(newValues.getSalaryCategoryId());
            if (current == null) {
                throw new IllegalArgumentException("Salary category not found: " + newValues.getSalaryCategoryId());
            }
            
            // no decreases allowed
            validateNoDecrease("Base Salary", current.getBaseSalary(), newValues.getBaseSalary());
            validateNoDecrease("Family Allowance Rate", current.getFamilyAllowanceRate(), newValues.getFamilyAllowanceRate());
            validateNoDecrease("Research Allowance", current.getResearchAllowance(), newValues.getResearchAllowance());
            validateNoDecrease("Library Allowance", current.getLibraryAllowance(), newValues.getLibraryAllowance());
            
            // Update
            dao.update(newValues, conn);
            
            conn.commit();
            logger.info("Salary category {} updated successfully", newValues.getSalaryCategoryId());
            
        } catch (SQLException | IllegalArgumentException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.error("Transaction rolled back", ex);
                } catch (SQLException rollbackEx) {
                    logger.error("Rollback failed", rollbackEx);
                }
            }
            throw ex;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ex) {
                    logger.error("Error closing connection", ex);
                }
            }
        }
    }

    // new value is not less than current
    private void validateNoDecrease(String fieldName, BigDecimal current, BigDecimal newValue) {
        if (newValue.compareTo(current) < 0) {
            throw new IllegalArgumentException(
                fieldName + " decrease not allowed (current: " + current + ", new: " + newValue + ")"
            );
        }
    }
}
