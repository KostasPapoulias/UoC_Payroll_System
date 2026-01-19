package com.uoc.payroll.model;
/**
 *Summary model of an employee but with specific fields . Display the employee list for changes. 
 */
public class EmployeeSummary {
    private int id;
    private String firstName;
    private String lastName;
    private String department;
    private String staffCategory;
    private String employmentType;

    public EmployeeSummary(int id, String firstName, String lastName, String department, String staffCategory, String employmentType) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.department = department;
        this.staffCategory = staffCategory;
        this.employmentType = employmentType;
    }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getDepartment() { return department; }
    public String getStaffCategory() { return staffCategory; }
    public String getEmploymentType() { return employmentType; }
}