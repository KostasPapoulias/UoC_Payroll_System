package com.uoc.payroll.model;

import java.math.BigDecimal;

/**
 * Model for Salary Category
 */
public class SalaryCategory{
    private final int salaryCategoryId;
    private final String name;
    private final BigDecimal baseSalary;
    private final BigDecimal familyAllowanceRate;
    private final BigDecimal researchAllowance;
    private final BigDecimal libraryAllowance;

    public SalaryCategory(int salaryCategoryId, String name, BigDecimal baseSalary,
                         BigDecimal familyAllowanceRate, BigDecimal researchAllowance,
                         BigDecimal libraryAllowance) {
        this.salaryCategoryId = salaryCategoryId;
        this.name = name;
        this.baseSalary = baseSalary;
        this.familyAllowanceRate = familyAllowanceRate;
        this.researchAllowance = researchAllowance;
        this.libraryAllowance = libraryAllowance;
    }

    public int getSalaryCategoryId() {
        return salaryCategoryId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getBaseSalary() {
        return baseSalary;
    }

    public BigDecimal getFamilyAllowanceRate() {
        return familyAllowanceRate;
    }

    public BigDecimal getResearchAllowance() {
        return researchAllowance;
    }

    public BigDecimal getLibraryAllowance() {
        return libraryAllowance;
    }

    @Override
    public String toString() {
        return name;
    }
}
