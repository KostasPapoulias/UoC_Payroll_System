package com.uoc.payroll.service;

import com.uoc.payroll.Db;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.sql.SQLException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
// import com.uoc.payroll.dao.EmployeeDAO;
import com.uoc.payroll.dao.ContractDAO;
import com.uoc.payroll.dao.ChildDAO;
import java.math.BigDecimal;
import java.time.LocalDate;



public class ContractService {

    private static final Logger logger = LoggerFactory.getLogger(ContractService.class);
    private final Db db;
    private final ContractDAO contractDAO;
    private final ChildDAO childDAO;

    public ContractService(Db db) {
        this.db = db;
        this.contractDAO = new ContractDAO(db);
        this.childDAO = new ChildDAO(db);
    }
    
    
    public static class Option{
        private final int id;
        private final String label;
        
        public Option(int id, String label){
            this.id=id;
            this.label=label;
        }
        
        public int getId(){
            return id;
        }
        @Override
        public String toString(){
            return label;
        }
    }
    
    public List<Option> loadDepartments()throws SQLException{
        List<Option> departments=new ArrayList<>();
        String sql="SELECT department_id, name FROM department ORDER BY name";
        Connection conn=null;
        PreparedStatement statement=null;
        ResultSet result=null;
        try{
            conn=db.getConnection();
            statement=conn.prepareStatement(sql);
            result=statement.executeQuery();
            while(result.next()){
                int id=result.getInt("department_id");
                String name = result.getString("name");
                departments.add(new Option(id,name));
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
        return departments;
    }
    
    

    /**
     * Creates a new contract employee using the logic defined in Db.java
     */
    public void createContract(String firstName, String lastName, String address, String phone, String maritalStatus, String bankAccount, 
                               String bankName, int departmentId, double salary, int durationMonths, String staffCategory) throws Exception {
        
        Connection conn= null;
        PreparedStatement stmtEmp = null;
        ResultSet result = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);
            LocalDate today = LocalDate.now();
            LocalDate startDate = today.plusMonths(1).withDayOfMonth(1); 
            LocalDate endDate = startDate.plusMonths(durationMonths);
            
            // Determine salary_category_id based on staff category
            int salaryCategoryId = staffCategory.equalsIgnoreCase("Teaching") ? 4 : 2;
            
            String sqlEmp = "INSERT INTO employee (first_name, last_name, address, phone, marital_status, " +
                            "hire_date, bank_account, bank_name, department_id, is_active, " +
                            "staff_category_id, employment_type_id, salary_category_id) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, true, " +
                            "(SELECT staff_category_id FROM staff_category WHERE staff_category_name = ?), " +
                            "(SELECT employment_type_id FROM employment_type WHERE employment_type_name = 'Contract'), " +
                            "?)"; 

            stmtEmp = conn.prepareStatement(sqlEmp, PreparedStatement.RETURN_GENERATED_KEYS);
            stmtEmp.setString(1, firstName);
            stmtEmp.setString(2, lastName);
            stmtEmp.setString(3, address);
            stmtEmp.setString(4, phone);
            stmtEmp.setString(5, maritalStatus);
            stmtEmp.setDate(6, java.sql.Date.valueOf(startDate));
            stmtEmp.setString(7, bankAccount);
            stmtEmp.setString(8, bankName);
            stmtEmp.setInt(9, departmentId);
            stmtEmp.setString(10, staffCategory);
            stmtEmp.setInt(11, salaryCategoryId);
            
            int rows = stmtEmp.executeUpdate();
            if (rows == 0) throw new SQLException("CREATING EMPLOYEE FAILED");

            int empId = -1;
            result = stmtEmp.getGeneratedKeys();
            if (result.next()) {
                empId = result.getInt(1);
            } else {
                throw new SQLException("CREATING EMPLOYEE FAILED");
            }
            BigDecimal salaryBD = BigDecimal.valueOf(salary);
            
            contractDAO.saveContract(conn, empId, startDate, endDate, salaryBD);
            conn.commit();
            logger.info("CONTRACT CREATED FOR EMPLOYEE WITH ID: {}", empId);
        }catch(Exception e){
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { logger.error("Rollback failed", ex); }
            }
            throw e; // Πέτα το σφάλμα στο UI για να το δει ο χρήστης
        }finally{
            if(result != null){
                result.close();
            }
            if(stmtEmp != null){
                stmtEmp.close();
            }
            if(conn != null){
                try{ 
                    conn.setAutoCommit(true); 
                    conn.close(); 
                }catch (SQLException e){}
            }
        }
    }

    public void createContractWithChildren(String firstName, String lastName, String address, String phone, String maritalStatus, String bankAccount, 
                                           String bankName, int departmentId, double salary, int durationMonths, String staffCategory, List<LocalDate> childrenBirthDates) throws Exception {
        
        Connection conn = null;
        PreparedStatement stmtEmp = null;
        ResultSet result = null;
        try {
            conn = db.getConnection();
            conn.setAutoCommit(false);
            LocalDate today = LocalDate.now();
            LocalDate startDate = today.plusMonths(1).withDayOfMonth(1); 
            LocalDate endDate = startDate.plusMonths(durationMonths);
            
            // Determine salary_category_id based on staff category
            int salaryCategoryId = staffCategory.equalsIgnoreCase("Teaching") ? 4 : 2;
            
            String sqlEmp = "INSERT INTO employee (first_name, last_name, address, phone, marital_status, " +
                            "hire_date, bank_account, bank_name, department_id, is_active, " +
                            "staff_category_id, employment_type_id, salary_category_id) " +
                            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, true, " +
                            "(SELECT staff_category_id FROM staff_category WHERE staff_category_name = ?), " +
                            "(SELECT employment_type_id FROM employment_type WHERE employment_type_name = 'Contract'), " +
                            "?)"; 

            stmtEmp = conn.prepareStatement(sqlEmp, PreparedStatement.RETURN_GENERATED_KEYS);
            stmtEmp.setString(1, firstName);
            stmtEmp.setString(2, lastName);
            stmtEmp.setString(3, address);
            stmtEmp.setString(4, phone);
            stmtEmp.setString(5, maritalStatus);
            stmtEmp.setDate(6, java.sql.Date.valueOf(startDate));
            stmtEmp.setString(7, bankAccount);
            stmtEmp.setString(8, bankName);
            stmtEmp.setInt(9, departmentId);
            stmtEmp.setString(10, staffCategory);
            stmtEmp.setInt(11, salaryCategoryId);
            
            int rows = stmtEmp.executeUpdate();
            if (rows == 0) throw new SQLException("CREATING EMPLOYEE FAILED");

            int empId = -1;
            result = stmtEmp.getGeneratedKeys();
            if (result.next()) {
                empId = result.getInt(1);
            } else {
                throw new SQLException("CREATING EMPLOYEE FAILED");
            }
            BigDecimal salaryBD = BigDecimal.valueOf(salary);
            
            contractDAO.saveContract(conn, empId, startDate, endDate, salaryBD);
            
            // Insert children
            for (LocalDate birthDate : childrenBirthDates) {
                childDAO.insertChild(empId, birthDate, conn);
            }
            
            conn.commit();
            logger.info("CONTRACT CREATED FOR EMPLOYEE WITH ID: {} (children: {})", empId, childrenBirthDates.size());
        }catch(Exception e){
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { logger.error("Rollback failed", ex); }
            }
            throw e;
        }finally{
            if(result != null){
                result.close();
            }
            if(stmtEmp != null){
                stmtEmp.close();
            }
            if(conn != null){
                try{ 
                    conn.setAutoCommit(true); 
                    conn.close(); 
                }catch (SQLException e){}
            }
        }
    }
}