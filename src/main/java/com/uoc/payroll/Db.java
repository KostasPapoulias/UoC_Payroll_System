package com.uoc.payroll;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Database connection manager.
 * Provides simple methods to obtain database connections.
 * Supports try-with-resources pattern for automatic connection closure.
 */
public class Db {
    private static final Logger logger = LoggerFactory.getLogger(Db.class);
    private final DbConfig config;

    /**
     * Creates a Db instance with configuration.
     * 
     * @param config Database configuration
     */
    public Db(DbConfig config) {
        this.config = config;
    }

    /**
     * Gets a new database connection.
     * The connection should be used in a try-with-resources block to ensure proper closure.
     * 
     * @return A new Connection object
     * @throws SQLException if connection fails
     */
    public Connection getConnection() throws SQLException {
        try {
            logger.debug("Attempting to connect to: {}", config.getUrl());
            Connection conn = DriverManager.getConnection(
                    config.getUrl(),
                    config.getUser(),
                    config.getPassword()
            );
            logger.debug("Connection established successfully");
            return conn;
        } catch (SQLException e) {
            logger.error("Failed to connect to database: {}", e.getMessage());
            throw e;
        }
    }

    /**
     * Tests the database connection.
     * 
     * @return true if connection is successful, false otherwise
     */
    public boolean testConnection() {
        try (Connection conn = getConnection()) {
            logger.info("Database connection test successful");
            return true;
        } catch (SQLException e) {
            logger.error("Database connection test failed: {}", e.getMessage());
            return false;
        }
    }
    
    public void signContract(String first_name, String last_name, String address, String phone, String marital_status, String bank_account, String bank_name, int department_id, double contract_salary_amount, int durationMonths, String staffCategory) throws SQLException {
        Connection conn=null;
        PreparedStatement Emp=null;
        PreparedStatement Contr=null;
        try{
            conn=getConnection();
            conn.setAutoCommit(false);
            LocalDate today = LocalDate.now();
            LocalDate startDate = today.plusMonths(1).withDayOfMonth(1);
            LocalDate endDate = startDate.plusMonths(durationMonths);
            
            // Determine salary_category_id based on staff category
            int salaryCategoryId = staffCategory.equalsIgnoreCase("Teaching") ? 4 : 2;
            
            String sqlEmp="INSERT INTO employee " +
                    "(first_name, last_name, address, phone, marital_status, " +
                    "hire_date, bank_account, bank_name, department_id, " +
                    "staff_category_id, employment_type_id, salary_category_id, is_active) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, " +
                    "(SELECT staff_category_id FROM staff_category WHERE staff_category_name = ?), " +
                    "(SELECT employment_type_id FROM employment_type WHERE employment_type_name = 'Contract'), " +
                    "?, true)";
            Emp=conn.prepareStatement(sqlEmp, PreparedStatement.RETURN_GENERATED_KEYS);
            Emp.setString(1,first_name);
            Emp.setString(2,last_name);
            Emp.setString(3,address);
            Emp.setString(4,phone);
            Emp.setString(5,marital_status);
            Emp.setDate(6,java.sql.Date.valueOf(startDate));
            Emp.setString(7,bank_account);
            Emp.setString(8,bank_name);
            Emp.setInt(9,department_id);
            Emp.setString(10,staffCategory);
            Emp.setInt(11,salaryCategoryId);
            Emp.executeUpdate();

            int newEmployeeId=-1;
            try(java.sql.ResultSet generatedKeys = Emp.getGeneratedKeys()){
                if(generatedKeys.next()){
                    newEmployeeId=generatedKeys.getInt(1);
                }
            }
            if(newEmployeeId==-1){
                throw new SQLException("FAILED TO CREATE EMPLOYEE");

            }
            String sqlContr = "INSERT INTO contract (employee_id,start_date,end_date,salary_amount)VALUES(?,?,?,?)";
            Contr=conn.prepareStatement(sqlContr);
            Contr.setInt(1,newEmployeeId);
            Contr.setDate(2,java.sql.Date.valueOf(startDate));
            Contr.setDate(3,java.sql.Date.valueOf(endDate));
            Contr.setBigDecimal(4,java.math.BigDecimal.valueOf(contract_salary_amount));
            Contr.executeUpdate();
            conn.commit();
            logger.info("NEW CONTRACT: {} {}",first_name,last_name);
        } catch(SQLException e){
            if(conn!=null){
                conn.rollback();
            }
            logger.error("FAILED CONTRACT: {}",e.getMessage());
            throw e;
        }finally{
            if(Emp!=null){
                Emp.close();
            }
            if(Contr!=null){
                Contr.close();
            }
            if(conn!=null){
                conn.setAutoCommit(true);
                conn.close();
            }
        }
    }
    
    
    
    public void dismissEmployee(int employeeId)throws SQLException{
        String sql = "UPDATE employee SET is_active = false WHERE employee_id = ?";
        Connection conn =null;
        PreparedStatement statement = null;
        try{
            conn=getConnection();
            statement=conn.prepareStatement(sql);
            statement.setInt(1,employeeId);
            int temp = statement.executeUpdate();
            if(temp==0){
                throw new SQLException("EMPLOYEE NOT FOUND");
            }
            logger.info("EMPLOYEE WITH ID [{}] HAS BEEN DISMISSED", employeeId);
        }finally{
            if(statement!=null){
                statement.close();
            }
            if(conn!=null){
                conn.close();
            }
        }
    }
}
