package com.uoc.payroll.service;

import com.uoc.payroll.Db;
import com.uoc.payroll.model.EmployeeCreateRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * hiring employees service
 */
public class EmployeeService {

    private static final Logger logger = LoggerFactory.getLogger(EmployeeService.class);
    private final Db db;

    public EmployeeService(Db db) {
        this.db = db;
    }

    
    public static class Option {
        private final int id;
        private final String label;

        public Option(int id, String label) {
            this.id = id;
            this.label = label;
        }

        public int getId() {
            return id;
        }

        public String getLabel() {
            return label;
        }

        @Override
        public String toString() {
            return label;
        }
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
        return loadOptions("SELECT salary_category_id AS id, base_salary AS label FROM salary_category ORDER BY salary_category_id");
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
        request.validate();

        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);
            
            /*Find and set day of month*/
            LocalDate realTime = LocalDate.now(),hireDay;
            if(realTime.getDayOfMonth() == 1){
                hireDay = realTime;
            }else{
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
            stmt.setDate(6, java.sql.Date.valueOf(hireDay));
            stmt.setBoolean(7, true);
            stmt.setString(8, request.getBankAccount());
            stmt.setString(9, request.getBankName());
            stmt.setInt(10, request.getDepartmentId());
            stmt.setInt(11, request.getStaffCategoryId());
            stmt.setInt(12, 1);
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

            conn.commit();
            logger.info("Employee hired with id {}", newId);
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
            if (stmt != null) {
                try {
                    stmt.close();
                } catch (SQLException ignored) {
                }
            }
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }
    
    /**mono energoi kai monimoi ypallhloi*/
    public List<Option> loadActivePermanentEmployees() throws SQLException{
        List<Option> employees = new ArrayList<>();
        String sql = "SELECT employee_id, first_name,last_name FROM view_active_permanent_employees";
        Connection conn=null;
        PreparedStatement statement=null;
        java.sql.ResultSet result=null;
        try{
            conn=db.getConnection();
            statement=conn.prepareStatement(sql);
            result = statement.executeQuery();
            while(result.next()){
                int id=  result.getInt("employee_id");
                String name = result.getString("first_name")+" "+result.getString("last_name");
                employees.add(new Option(id,name));
            }
        }finally{
            if(result!=null){
                result.close();
            }
            if(statement!=null){
                statement.close();
            }
            if(conn!=null){
                conn.close();
            }
        }
        return employees;
    }
    
    
    public void fireEmployee(int employeeId)throws SQLException{
        db.dismissEmployee(employeeId);
    }
}
    /**
     * Retrieves a list of all employees from the database using the view full_emp_details.
     */
    public java.util.List<com.uoc.payroll.model.EmployeeSummary> findAllEmployees() throws java.sql.SQLException {
        java.util.List<com.uoc.payroll.model.EmployeeSummary> list = new java.util.ArrayList<>();
        
        String sql = "SELECT employee_id, first_name, last_name, department_name, staff_category_name, employment_type_name FROM full_emp_details ORDER BY last_name";
        
        try (java.sql.Connection conn = db.getConnection();
             java.sql.PreparedStatement stmt = conn.prepareStatement(sql);
             java.sql.ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                list.add(new com.uoc.payroll.model.EmployeeSummary(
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
    
    public Db getDb() {
        return db;
    }
}


	
