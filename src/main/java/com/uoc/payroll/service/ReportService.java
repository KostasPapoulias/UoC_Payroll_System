package com.uoc.payroll.service;
import com.uoc.payroll.Db;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.Vector;

public class ReportService {
    
    private final Db db;
    public ReportService(Db db) {
        this.db = db;
    }
    
    /**
     * SQL for pay status by staff category using view based_on_category
     * @return 
     * @throws SQLException 
     */
    public DefaultTableModel getPayStatus_Category() throws SQLException {
        String sql ="SELECT category, total_active_employees FROM based_on_category"; 
        return executeQuery(sql);
    }
    
    /**
     * SQL for maximum, minimum, and average salary by staff category using view based_on_category
     * @return
     * @throws SQLException 
     */
    public DefaultTableModel getSalary_Category() throws SQLException {
        String sql ="SELECT category, max_salary, min_salary, avg_salary FROM based_on_category";
        return executeQuery(sql);
    }
    
    /**
     * SQL for average salary by t ime period 
     * @return
     * @throws SQLException 
     */
    public DefaultTableModel getAvgSalary_Period() throws SQLException {
        String sql = "SELECT YEAR(hire_date) AS 'Hire Year', " +
                     "COUNT(employee_id) AS 'Employees Hired', " +
                     "AVG(sl.base_salary) AS 'Avg Salary for Group' " +
                     "FROM employee e " +
                     "JOIN salary_category sl ON e.salary_category_id = sl.salary_category_id " +
                     "GROUP BY YEAR(hire_date) " +
                     "ORDER BY YEAR(hire_date) DESC";
        return executeQuery(sql);
    }
    
     /**
     * SQL for details and payroll of a employee
     * @return
     * @throws SQLException 
     */
    public DefaultTableModel getEmpDetailsPL(String lastName) throws SQLException {
        String sql = "SELECT employee_id, first_name, last_name, department_name, " +
                     "staff_category_name, base_salary, bank_account " +
                     "FROM full_emp_details " +
                     "WHERE last_name LIKE ?";
        
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, "%" + lastName + "%"); 
            
            try (ResultSet rs = stmt.executeQuery()) {
                return makeTable(rs);
            }
        }
    }
    /**
     * SQL for total pay cost by staff category using view based_on_category
     * @return
     * @throws SQLException 
     */
    public DefaultTableModel getTotalCost_Category() throws SQLException {
        String sql ="SELECT category, total_monthly_cost, est_yearly_cost FROM based_on_category";
        return executeQuery(sql);
    }
    /**
     * Function to execute custom sql queries
     * @param sql 
     * @return 
     * @throws SQLException 
     */
    public DefaultTableModel executeCustomQuery(String sql) throws SQLException {
        return executeQuery(sql);
    }
    /**
     * Function to execute sql queries 
     * @param sql
     * @return
     * @throws SQLException 
     */
    private DefaultTableModel executeQuery(String sql) throws SQLException {
        try (Connection conn = db.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            return makeTable(rs);
        }
    }
    
    private DefaultTableModel makeTable(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();
        
        Vector<String> columnNames = new Vector<>();
        for (int column = 1; column <= columnCount; column++) {
            columnNames.add(metaData.getColumnLabel(column));
        }        
        Vector<Vector<Object>> data = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int columnIndex = 1; columnIndex <= columnCount; columnIndex++) {
                row.add(rs.getObject(columnIndex));
            }
            data.add(row);
        }
        return new DefaultTableModel(data, columnNames);
    }
}
