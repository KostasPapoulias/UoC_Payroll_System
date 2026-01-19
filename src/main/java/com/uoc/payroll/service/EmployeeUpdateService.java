package com.uoc.payroll.service;
import com.uoc.payroll.Db;
import com.uoc.payroll.model.EmployeeUpdateRequest;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class EmployeeUpdateService {

    private final Db db;
    public EmployeeUpdateService(Db db) {
        this.db = db;
    }
    /**
     * Retrieves an employee's details from the database using their id.
     */
    public EmployeeUpdateRequest getEmployeeById(int id) throws SQLException {
        String sql = "SELECT * FROM employee WHERE employee_id = ?";        
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {        
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new EmployeeUpdateRequest(
                        rs.getInt("employee_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("address"),
                        rs.getString("phone"),
                        rs.getString("marital_status"),
                        rs.getString("bank_account"),
                        rs.getString("bank_name"),
                        rs.getInt("department_id"),
                        rs.getInt("staff_category_id"),
                        rs.getInt("employment_type_id"),
                        rs.getInt("salary_category_id")
                    );
                }
            }
        }
        return null; 
    }
    /**
     * Updates an employee record with new information.
     */
    public void updateEmployee(EmployeeUpdateRequest req) throws SQLException {
        req.validate(); 
        String sql = "UPDATE employee SET first_name=?, last_name=?, address=?, phone=?, marital_status=?, " +
                     "bank_account=?, bank_name=?, department_id=?, staff_category_id=?, " +
                     "employment_type_id=?, salary_category_id=? WHERE employee_id=?";
        try (Connection conn = db.getConnection();
            PreparedStatement stmt = conn.prepareStatement(sql)) {            
            stmt.setString(1, req.getFirstName());
            stmt.setString(2, req.getLastName());
            stmt.setString(3, req.getAddress());
            stmt.setString(4, req.getPhone());
            stmt.setString(5, req.getMaritalStatus());
            stmt.setString(6, req.getBankAccount());
            stmt.setString(7, req.getBankName());
            stmt.setInt(8, req.getDepartmentId());
            stmt.setInt(9, req.getStaffCategoryId());
            stmt.setInt(10, req.getEmploymentTypeId());
            stmt.setInt(11, req.getSalaryCategoryId());                   
            stmt.setInt(12, req.getId());
            stmt.executeUpdate();
        }
    }
}