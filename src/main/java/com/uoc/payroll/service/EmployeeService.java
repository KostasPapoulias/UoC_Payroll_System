package com.uoc.payroll.service;

import com.uoc.payroll.Db;
import com.uoc.payroll.dao.ChildDAO;
import com.uoc.payroll.dao.PaymentDAO;
import com.uoc.payroll.model.EmployeeCreateRequest;
import com.uoc.payroll.model.EmployeeSummary;
import com.uoc.payroll.model.PayrollRow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.Collections;
import java.util.ArrayList;
import java.util.List;

public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);
    private final Db db;
    private final PaymentDAO paymentDAO;
    private final ChildDAO childDAO;

    public EmployeeService(Db db) {
        this.db = db;
        this.paymentDAO = new PaymentDAO(db);
        this.childDAO = new ChildDAO(db);
    }

    public static class Option {
        private final int id;
        private final String label;

        public Option(int id, String label) {
            this.id = id;
            this.label = label;
        }

        public int getId() { return id; }
        public String getLabel() { return label; }

        @Override
        public String toString() { return label; }
    }

    public List<Option> loadDepartments() throws SQLException {
        return loadOptions("SELECT department_id AS id, name AS label FROM department ORDER BY name");
    }

    public List<Option> loadStaffCategories() throws SQLException {
        return loadOptions("SELECT staff_category_id AS id, staff_category_name AS label FROM staff_category ORDER BY staff_category_name");
    }

    public List<Option> loadEmploymentTypes() throws SQLException {
        return loadOptions("SELECT employment_type_id AS id, employment_type_name AS label FROM employment_type ORDER BY employment_type_name");
    }

    public List<Option> loadSalaryCategories() throws SQLException {
        return loadOptions("SELECT salary_category_id AS id, name AS label FROM salary_category ORDER BY salary_category_id");
    }

    private List<Option> loadOptions(String sql) throws SQLException {
        List<Option> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) { 
            while (rs.next()) {
                int id = rs.getInt("id");
                String label = rs.getString("label");
                result.add(new Option(id, label));
            }
        }
        return result;
    }

    /**
     * Hire a new employee using the request
     */
    public int hireEmployee(EmployeeCreateRequest request) throws SQLException {
        return hireEmployeeWithChildren(request, Collections.emptyList());
    }

    /**
     * Hire employee and optionally attach children in one transaction.
     */
    public int hireEmployeeWithChildren(EmployeeCreateRequest request, List<LocalDate> childrenBirthDates) throws SQLException {
        request.validate();

        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);
            
            LocalDate realTime = LocalDate.now(), hireDay;
            if (realTime.getDayOfMonth() == 1) {
                hireDay = realTime;
            } else {
                hireDay = realTime.plusMonths(1).withDayOfMonth(1);
            }

            String sql = "INSERT INTO employee (first_name, last_name, address, phone, marital_status, hire_date, is_active, bank_account, bank_name, department_id, staff_category_id, employment_type_id, salary_category_id) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, request.getFirstName());
            stmt.setString(2, request.getLastName());
            stmt.setString(3, request.getAddress());
            stmt.setString(4, request.getPhone());
            stmt.setString(5, request.getMaritalStatus());
            stmt.setDate(6, Date.valueOf(hireDay));
            stmt.setBoolean(7, true);
            stmt.setString(8, request.getBankAccount());
            stmt.setString(9, request.getBankName());
            stmt.setInt(10, request.getDepartmentId());
            stmt.setInt(11, request.getStaffCategoryId());
            stmt.setInt(12, request.getEmploymentTypeId());
            stmt.setInt(13, request.getSalaryCategoryId());

            int rows = stmt.executeUpdate();
            if (rows == 0) {
                throw new SQLException("Insert failed, no rows affected");
            }

            int newId = -1;
            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    newId = keys.getInt(1);
                }
            }

            if (childrenBirthDates != null) {
                for (LocalDate birthDate : childrenBirthDates) {
                    childDAO.insertChild(newId, birthDate, conn);
                }
            }

            conn.commit();
            logger.info("Employee hired with id {} and {} children", newId, childrenBirthDates != null ? childrenBirthDates.size() : 0);
            return newId;
        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    logger.error("Rollback failed", rollbackEx);
                }
            }
            throw ex;
        } finally {
            if (stmt != null) try { stmt.close(); } catch (SQLException ignored) {}
            if (conn != null) try { conn.setAutoCommit(true); conn.close(); } catch (SQLException ignored) {}
        }
    }

    public List<Option> loadActivePermanentEmployees() throws SQLException {
        List<Option> employees = new ArrayList<>();
        String sql = "SELECT employee_id, first_name, last_name FROM view_active_permanent_employees ORDER BY last_name";
        
        try (Connection conn = db.getConnection();
             PreparedStatement statement = conn.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
             
            while (result.next()) {
                int id = result.getInt("employee_id");
                String name = result.getString("first_name") + " " + result.getString("last_name");
                employees.add(new Option(id, name));
            }
        }
        return employees;
    }

    public List<EmployeeSummary> findAllEmployees() throws SQLException {
        List<EmployeeSummary> list = new ArrayList<>();
        String sql = "SELECT employee_id, first_name, last_name, department_name, staff_category_name, employment_type_name FROM full_emp_details ORDER BY last_name";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                list.add(new EmployeeSummary(
                    rs.getInt("employee_id"),
                    rs.getString("first_name"),
                    rs.getString("last_name"),
                    rs.getString("department_name"),
                    rs.getString("staff_category_name"),
                    rs.getString("employment_type_name")
                ));
            }
        }
        return list;
    }

    public void fireEmployee(int employeeId) throws SQLException {
        Connection conn = null;
        PreparedStatement stmtGetInfo = null;
        PreparedStatement stmtDismiss = null;
        ResultSet result = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);

            String sqlInfo = "SELECT e.first_name, e.last_name, e.marital_status, " +
                             "s.base_salary, s.family_allowance_rate, s.research_allowance, s.library_allowance " +
                             "FROM employee e " +
                             "LEFT JOIN salary_category s ON e.salary_category_id = s.salary_category_id " +
                             "WHERE e.employee_id = ?";
            
            stmtGetInfo = conn.prepareStatement(sqlInfo);
            stmtGetInfo.setInt(1, employeeId);
            result = stmtGetInfo.executeQuery();
            
            if (!result.next()) {
                throw new SQLException("EMPLOYEE DATA NOT FOUND ID: " + employeeId);
            }

            String firstName = result.getString("first_name");
            String lastName = result.getString("last_name");
            String maritalStatus = result.getString("marital_status");
            
            BigDecimal baseSalary = result.getBigDecimal("base_salary");
            if (baseSalary == null) baseSalary = BigDecimal.ZERO;

            BigDecimal familyRate = result.getBigDecimal("family_allowance_rate");
            BigDecimal researchAllow = result.getBigDecimal("research_allowance");
            BigDecimal libraryAllow = result.getBigDecimal("library_allowance");

            BigDecimal familyAmount = BigDecimal.ZERO;
            if (("married".equalsIgnoreCase(maritalStatus) || "Married".equalsIgnoreCase(maritalStatus)) && familyRate != null) {
                familyAmount = baseSalary.multiply(familyRate);
            }
            
            if (researchAllow == null) researchAllow = BigDecimal.ZERO;
            if (libraryAllow == null) libraryAllow = BigDecimal.ZERO;
            
            BigDecimal otherAmount = researchAllow.add(libraryAllow);
            
            String fullName = firstName + " " + lastName;
            String categoryLabel = "Standard"; 
            BigDecimal yearsMultiplier = BigDecimal.ONE;

            PayrollRow row = new PayrollRow(
                employeeId,
                fullName,
                categoryLabel,
                baseSalary,
                yearsMultiplier,
                familyAmount,
                otherAmount
            );

            LocalDate payDate = LocalDate.now().with(TemporalAdjusters.lastDayOfMonth());
            paymentDAO.insertPayment(row, payDate, conn);

            // Delete children
            String sqlDeleteChildren = "DELETE FROM child WHERE employee_id = ?";
            PreparedStatement stmtDeleteChildren = conn.prepareStatement(sqlDeleteChildren);
            stmtDeleteChildren.setInt(1, employeeId);
            stmtDeleteChildren.executeUpdate();
            stmtDeleteChildren.close();

            String sqlDismiss = "UPDATE employee SET is_active = false WHERE employee_id = ?";
            stmtDismiss = conn.prepareStatement(sqlDismiss);
            stmtDismiss.setInt(1, employeeId);
            stmtDismiss.executeUpdate();

            conn.commit();
            logger.info("Employee {} paid and dismissed. Children records removed.", employeeId);

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    logger.error("Rollback failed", ex);
                }
            }
            throw e;
        } finally {
            if (result != null) result.close();
            if (stmtGetInfo != null) stmtGetInfo.close();
            if (stmtDismiss != null) stmtDismiss.close();
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.error("Error closing connection", e);
                }
            }
        }
    }

    public Db getDb() {
        return db;
    }
}
