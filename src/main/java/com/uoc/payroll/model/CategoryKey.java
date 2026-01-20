package com.uoc.payroll.model;

import java.util.Objects;

/**
 * Composite key for staff category and employment type
 */
public class CategoryKey {
    private final int staffCategoryId;
    private final int employmentTypeId;

    public CategoryKey(int staffCategoryId, int employmentTypeId) {
        this.staffCategoryId = staffCategoryId;
        this.employmentTypeId = employmentTypeId;
    }

    public int getStaffCategoryId() {
        return staffCategoryId;
    }

    public int getEmploymentTypeId() {
        return employmentTypeId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CategoryKey that = (CategoryKey) o;
        return staffCategoryId == that.staffCategoryId && employmentTypeId == that.employmentTypeId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(staffCategoryId, employmentTypeId);
    }

    @Override
    public String toString() {
        String staffCat = (staffCategoryId == 1) ? "Administrative" : "Teaching";
        String empType = (employmentTypeId == 1) ? "Permanent" : "Contract";
        return staffCat + " " + empType;
    }
}
