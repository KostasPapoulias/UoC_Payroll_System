package com.uoc.payroll.model;

import java.math.BigDecimal;

/**
 *  Represents a single row in the payroll preview or payment
*/
public class PayrollRow {
    private final int employeeId;
    private final String employeeName;
    private final String categoryName;
    private final BigDecimal baseSalary;
    private final BigDecimal yearsMultiplier;
    private final BigDecimal familyAllowance;
    private final BigDecimal otherAllowance;


    public PayrollRow(int employeeId, String employeeName, String categoryName,
                      BigDecimal baseSalary, BigDecimal yearsMultiplier,
                      BigDecimal familyAllowance, BigDecimal otherAllowance) {
        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.categoryName = categoryName;
        this.baseSalary = baseSalary;
        this.yearsMultiplier = yearsMultiplier;
        this.familyAllowance = familyAllowance;
        this.otherAllowance = otherAllowance;
    }

    public int getEmployeeId() { return employeeId; }
    public String getEmployeeName() { return employeeName; }
    public String getCategoryName() { return categoryName; }
    public BigDecimal getBaseSalary() { return baseSalary; }
    public BigDecimal getYearsMultiplier() { return yearsMultiplier; }
    public BigDecimal getFamilyAllowance() { return familyAllowance; }
    public BigDecimal getOtherAllowance() { return otherAllowance; }
    public BigDecimal getTotalSalary() { return baseSalary.add(familyAllowance).add(otherAllowance); }
}
