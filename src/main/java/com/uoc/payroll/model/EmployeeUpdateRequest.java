package com.uoc.payroll.model;
/**
 * Update an existing employee's information using the specific given id.
 */
public class EmployeeUpdateRequest extends EmployeeCreateRequest {
    private final int id;
    public EmployeeUpdateRequest (int id, String firstName, String lastName, String address, String phone,
                                 String maritalStatus, String bankAccount, String bankName,
                                 int departmentId, int staffCategoryId, int employmentTypeId,
                                 int salaryCategoryId) {
        super(firstName,
                lastName,
                address,
                phone,
                maritalStatus,
                bankAccount,
                bankName,
                departmentId,
                staffCategoryId,
                employmentTypeId,
                salaryCategoryId);
        this.id = id;       
    }
    public int getId(){
        return id;
    }
}
