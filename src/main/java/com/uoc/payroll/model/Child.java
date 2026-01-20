package com.uoc.payroll.model;

import java.time.LocalDate;

/**
 * Child entity for an employee.
 */
public class Child {
    private final int childId;
    private final int employeeId;
    private final LocalDate birthDate;

    public Child(int childId, int employeeId, LocalDate birthDate) {
        this.childId = childId;
        this.employeeId = employeeId;
        this.birthDate = birthDate;
    }

    public int getChildId() {
        return childId;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }
}
