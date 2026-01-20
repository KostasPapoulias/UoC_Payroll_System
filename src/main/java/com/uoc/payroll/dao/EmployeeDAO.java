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
 * Fetches active employees for payroll
 */
public class EmployeeDAO {

    private final Db db;

    public EmployeeDAO(Db db) {
        this.db = db;
    }

    public List<EmployeeInfo> findAllActiveEmployees() throws SQLException {
        String sql = "SELECT employee_id, first_name, last_name, marital_status, hire_date, " +
                "staff_category_id, employment_type_id, salary_category_id " +
                "FROM employee WHERE is_active = true";

        List<EmployeeInfo> results = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                results.add(new EmployeeInfo(
                        rs.getInt("employee_id"),
                        rs.getString("first_name"),
                        rs.getString("last_name"),
                        rs.getString("marital_status"),
                        rs.getDate("hire_date").toLocalDate(),
                        rs.getInt("staff_category_id"),
                        rs.getInt("employment_type_id"),
                        rs.getInt("salary_category_id")
                ));
            }
        }
        return results;
    }

    public static class EmployeeInfo {
        private final int employeeId;
        private final String firstName;
        private final String lastName;
        private final String maritalStatus;
        private final LocalDate hireDate;
        private final int staffCategoryId;
        private final int employmentTypeId;
        private final int salaryCategoryId;

        public EmployeeInfo(int employeeId, String firstName, String lastName, String maritalStatus,
                            LocalDate hireDate, int staffCategoryId, int employmentTypeId, int salaryCategoryId) {
            this.employeeId = employeeId;
            this.firstName = firstName;
            this.lastName = lastName;
            this.maritalStatus = maritalStatus;
            this.hireDate = hireDate;
            this.staffCategoryId = staffCategoryId;
            this.employmentTypeId = employmentTypeId;
            this.salaryCategoryId = salaryCategoryId;
        }

        public int getEmployeeId() { return employeeId; }
        public String getFullName() { return (firstName + " " + lastName).trim(); }
        public String getMaritalStatus() { return maritalStatus; }
        public LocalDate getHireDate() { return hireDate; }
        public int getStaffCategoryId() { return staffCategoryId; }
        public int getEmploymentTypeId() { return employmentTypeId; }
        public int getSalaryCategoryId() { return salaryCategoryId; }
    }
}
