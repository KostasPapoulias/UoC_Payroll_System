package com.uoc.payroll.model;

/**
 * DTO for creating a new employee
 */
public class EmployeeCreateRequest {
    private final String fullName;
    private final String address;
    private final String phone;
    private final String maritalStatus;
    private final String bankAccount;
    private final String bankName;
    private final Integer departmentId;
    private final Integer staffCategoryId;
    private final Integer employmentTypeId;
    private final Integer salaryCategoryId;

    public EmployeeCreateRequest(
            String fullName,
            String address,
            String phone,
            String maritalStatus,
            String bankAccount,
            String bankName,
            Integer departmentId,
            Integer staffCategoryId,
            Integer employmentTypeId,
            Integer salaryCategoryId) {
        this.fullName = fullName;
        this.address = address;
        this.phone = phone;
        this.maritalStatus = maritalStatus;
        this.bankAccount = bankAccount;
        this.bankName = bankName;
        this.departmentId = departmentId;
        this.staffCategoryId = staffCategoryId;
        this.employmentTypeId = employmentTypeId;
        this.salaryCategoryId = salaryCategoryId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public String getMaritalStatus() {
        return maritalStatus;
    }

    public String getBankAccount() {
        return bankAccount;
    }

    public String getBankName() {
        return bankName;
    }

    public Integer getDepartmentId() {
        return departmentId;
    }

    public Integer getStaffCategoryId() {
        return staffCategoryId;
    }

    public Integer getEmploymentTypeId() {
        return employmentTypeId;
    }

    public Integer getSalaryCategoryId() {
        return salaryCategoryId;
    }

    /**
     * validations for required fields.
     */
    public void validate() {
        if (isBlank(fullName)) {
            throw new IllegalArgumentException("Full name is required");
        }
        if (maritalStatus == null || (!"single".equalsIgnoreCase(maritalStatus) && !"married".equalsIgnoreCase(maritalStatus))) {
            throw new IllegalArgumentException("Marital status must be single or married");
        }
        requirePositive(departmentId, "Department");
        requirePositive(staffCategoryId, "Staff category");
        requirePositive(employmentTypeId, "Employment type");
        requirePositive(salaryCategoryId, "Salary category");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void requirePositive(Integer value, String field) {
        if (value == null || value <= 0) {
            throw new IllegalArgumentException(field + " is required");
        }
    }
}
