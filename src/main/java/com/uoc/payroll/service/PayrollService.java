package com.uoc.payroll.service;

import com.uoc.payroll.Db;
import com.uoc.payroll.dao.ChildDAO;
import com.uoc.payroll.dao.ContractDAO;
import com.uoc.payroll.dao.EmployeeDAO;
import com.uoc.payroll.dao.PaymentDAO;
import com.uoc.payroll.dao.SalaryCategoryDAO;
import com.uoc.payroll.model.PayrollRow;
import com.uoc.payroll.model.CategoryKey;
import com.uoc.payroll.model.SalaryCategory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/**
 * Business logic for payroll preview and execution
 */
public class PayrollService {

    private final Db db;
    private final EmployeeDAO employeeDAO;
    private final ChildDAO childDAO;
    private final ContractDAO contractDAO;
    private final SalaryCategoryDAO salaryCategoryDAO;
    private final PaymentDAO paymentDAO;

    public PayrollService(Db db) {
        this.db = db;
        this.employeeDAO = new EmployeeDAO(db);
        this.childDAO = new ChildDAO(db);
        this.contractDAO = new ContractDAO(db);
        this.salaryCategoryDAO = new SalaryCategoryDAO(db);
        this.paymentDAO = new PaymentDAO(db);
    }

    //Preview payroll without persisting
    public List<PayrollRow> previewPayroll(LocalDate paymentDate) throws SQLException {
        return computeRows(paymentDate, null);
    }

    // Overload with category filtering
    public List<PayrollRow> previewPayroll(LocalDate paymentDate, List<CategoryKey> selectedCategories) throws SQLException {
        return computeRows(paymentDate, selectedCategories);
    }

    //Execute payroll with one transaction inserting all payments
    public void executePayroll(LocalDate paymentDate) throws SQLException {
        List<PayrollRow> rows = computeRows(paymentDate, null);
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (PayrollRow row : rows) {
                    paymentDAO.insertPayment(row, paymentDate, conn);
                }
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex instanceof SQLException ? (SQLException) ex : new SQLException("Payroll execution failed", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Overload with category filtering and double-pay guard
    public void executePayroll(LocalDate paymentDate, List<CategoryKey> selectedCategories) throws SQLException {
        // Guard: prevent double-pay per category in same month
        int year = paymentDate.getYear();
        int month = paymentDate.getMonthValue();
        if (selectedCategories != null && !selectedCategories.isEmpty()) {
            List<String> alreadyPaid = new ArrayList<>();
            for (CategoryKey k : selectedCategories) {
                if (paymentDAO.hasPaymentsForMonthCategory(year, month, k.getStaffCategoryId(), k.getEmploymentTypeId())) {
                    alreadyPaid.add(k.toString());
                }
            }
            if (!alreadyPaid.isEmpty()) {
                throw new SQLException("Cannot pay twice in the same month for: " + String.join(", ", alreadyPaid));
            }
        }

        List<PayrollRow> rows = computeRows(paymentDate, selectedCategories);
        try (Connection conn = db.getConnection()) {
            conn.setAutoCommit(false);
            try {
                for (PayrollRow row : rows) {
                    paymentDAO.insertPayment(row, paymentDate, conn);
                }
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                throw ex instanceof SQLException ? (SQLException) ex : new SQLException("Payroll execution failed", ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    // Core calculation shared by preview and execute
    private List<PayrollRow> computeRows(LocalDate paymentDate, List<CategoryKey> filter) throws SQLException {
        List<EmployeeDAO.EmployeeInfo> employees = employeeDAO.findAllActiveEmployees();
        System.out.println("=== PAYROLL DEBUG ===");
        System.out.println("Payment Date: " + paymentDate);
        System.out.println("Found " + employees.size() + " active employees");
        List<PayrollRow> rows = new ArrayList<>();

        for (EmployeeDAO.EmployeeInfo emp : employees) {
            System.out.println("\n--- Employee " + emp.getEmployeeId() + ": " + emp.getFullName() + " ---");
            System.out.println("  Employment Type ID: " + emp.getEmploymentTypeId());
            System.out.println("  Salary Category ID: " + emp.getSalaryCategoryId());
            System.out.println("  Staff Category ID: " + emp.getStaffCategoryId());
            System.out.println("  Hire Date: " + emp.getHireDate());
            
            boolean isPermanent = emp.getEmploymentTypeId() == 1;
            boolean isContract = emp.getEmploymentTypeId() == 2;
            
            // Skip employees not yet hired (hire date is after payment date)
            if (emp.getHireDate().isAfter(paymentDate)) {
                System.out.println("  -> Skipped: Not yet hired (hire date is after payment date)");
                continue;
            }

            // If filter provided, skip employees not in selected categories
            if (filter != null && !filter.isEmpty()) {
                boolean match = false;
                for (CategoryKey k : filter) {
                    if (k.getStaffCategoryId() == emp.getStaffCategoryId() && k.getEmploymentTypeId() == emp.getEmploymentTypeId()) {
                        match = true; break;
                    }
                }
                if (!match) {
                    System.out.println("  -> Skipped by selection filter");
                    continue;
                }
            }
            
            // Salary category is always needed (for allowances and base salary for permanent)
            if (emp.getSalaryCategoryId() == 0 || emp.getSalaryCategoryId() < 1) {
                System.out.println(" SKIPPED: Missing salary_category_id");
                continue;
            }
            
            SalaryCategory category = salaryCategoryDAO.findById(emp.getSalaryCategoryId());
            if (category == null) {
                System.out.println(" WARNING: Salary category " + emp.getSalaryCategoryId() + " not found or missing.");
            } else {
                System.out.println("  Category: " + category.getName());
            }
            
            String categoryLabel = deriveCategoryLabel(emp.getStaffCategoryId(), emp.getEmploymentTypeId());
            System.out.println("  Classification: " + categoryLabel);
            
            BigDecimal base = resolveBaseSalary(emp, category, paymentDate);
            if (base == null) {
                System.out.println(" WARNING: No base salary found (missing contract?). Setting to 0.");
                base = BigDecimal.ZERO;
            }
            System.out.println("  Base Salary: " + base);
            
            BigDecimal yearsMultiplier = calculateYearsMultiplier(emp.getHireDate(), paymentDate, emp.getEmploymentTypeId());
            BigDecimal baseWithYears = base.multiply(yearsMultiplier).setScale(2, RoundingMode.HALF_UP);
            
            BigDecimal familyAllowance = calculateFamilyAllowance(emp, category, baseWithYears, paymentDate);
            BigDecimal otherAllowance = calculateOtherAllowance(emp, category, paymentDate);
            
            PayrollRow row = new PayrollRow(
                    emp.getEmployeeId(),
                    emp.getFullName(),
                    categoryLabel,
                    baseWithYears,
                    yearsMultiplier,
                    familyAllowance,
                    otherAllowance
            );
            rows.add(row);
            System.out.println(" ADDED to payroll: Total = " + row.getTotalSalary());
            
        }
        System.out.println("\n=== TOTAL ROWS: " + rows.size() + " ===\n");
        return rows;
    }

    private BigDecimal resolveBaseSalary(EmployeeDAO.EmployeeInfo emp, SalaryCategory category, LocalDate paymentDate) throws SQLException {
        // employment_type_id: 1=Permanent, 2=Contract
        if (emp.getEmploymentTypeId() == 1) {
            // Permanent: base from salary_category (ID 1 or 3)
            BigDecimal base = category.getBaseSalary();
            System.out.println("  Base salary source: salary_category.base_salary = " + base);
            return base;
        } else if (emp.getEmploymentTypeId() == 2) {
            // Contract: base from contract table, not from salary_category
            // salary_category_id 2 or 4 only used for allowance rates/amounts
            BigDecimal base = contractDAO.findActiveContractSalary(emp.getEmployeeId(), paymentDate);
            if (base != null) {
                System.out.println("  Base salary source: contract.salary_amount = " + base);
            } else {
                System.out.println("  Base salary source: NO ACTIVE CONTRACT");
            }
            return base;
        }
        return null;
    }
    
    private String deriveCategoryLabel(int staffCategoryId, int employmentTypeId) {
        String staff = (staffCategoryId == 1) ? "Administrative" : (staffCategoryId == 2) ? "Teaching" : "Unknown";
        String employment = (employmentTypeId == 1) ? "Permanent" : (employmentTypeId == 2) ? "Contract" : "Unknown";
        return staff + " " + employment;
    }

    private BigDecimal calculateYearsMultiplier(LocalDate hireDate, LocalDate paymentDate, int employmentTypeId) {
        // Contract employees (employment_type_id = 2) have no year multiplier
        if (employmentTypeId == 2) {
            return BigDecimal.ONE.setScale(2, RoundingMode.HALF_UP);
        }
        
        // Permanent employees (employment_type_id = 1): 15% per year of service
        long years = ChronoUnit.YEARS.between(hireDate, paymentDate);
        BigDecimal increment = BigDecimal.valueOf(0.15).multiply(BigDecimal.valueOf(years));
        return BigDecimal.ONE.add(increment).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateFamilyAllowance(EmployeeDAO.EmployeeInfo emp, SalaryCategory category,
                                                BigDecimal baseWithYears, LocalDate paymentDate) throws SQLException {
        if (!"married".equalsIgnoreCase(emp.getMaritalStatus())) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        int minorChildren = childDAO.countMinorChildren(emp.getEmployeeId(), paymentDate);
        // 5% spouse + 5% per child
        BigDecimal rate = (category != null && category.getFamilyAllowanceRate() != null) 
            ? category.getFamilyAllowanceRate() 
            : BigDecimal.valueOf(0.05);
        BigDecimal members = BigDecimal.valueOf(1 + minorChildren); // spouse + children
        return baseWithYears.multiply(rate).multiply(members).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateOtherAllowance(EmployeeDAO.EmployeeInfo emp, SalaryCategory category, LocalDate paymentDate) throws SQLException {
        // staff_category_id: 1=Administrative, 2=Teaching
        // employment_type_id 1=Permanent, 2=Contract
        boolean isTeaching = emp.getStaffCategoryId() == 2;
        boolean isPermanent = emp.getEmploymentTypeId() == 1;
        boolean isContract = emp.getEmploymentTypeId() == 2;
        
        // Skip allowances if employee not yet hired
        if (emp.getHireDate().isAfter(paymentDate)) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        
        // For contract employees, check if contract has ended
        if (isContract) {
            ContractDAO.ContractInfo contract = contractDAO.findActiveContract(emp.getEmployeeId(), paymentDate);
            if (contract == null || (contract.getEndDate() != null && contract.getEndDate().isBefore(paymentDate))) {
                // Contract has ended or doesn't exist
                return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
        }

        if (category == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        if (isTeaching && isPermanent) {
            return category.getResearchAllowance() != null 
                ? category.getResearchAllowance().setScale(2, RoundingMode.HALF_UP) 
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        if (isTeaching && isContract) {
            return category.getResearchAllowance() != null 
                ? category.getResearchAllowance().setScale(2, RoundingMode.HALF_UP) 
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        // Administrative employees (both permanent and contract) get library allowance
        if (!isTeaching) {
            return category.getLibraryAllowance() != null 
                ? category.getLibraryAllowance().setScale(2, RoundingMode.HALF_UP) 
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }
}
