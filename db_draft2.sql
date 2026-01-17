drop database if exists uoc_payroll;
create database uoc_payroll;
USE uoc_payroll;

CREATE TABLE IF NOT EXISTS department( 
    department_id int auto_increment primary key, 
    name varchar(100)
);

CREATE TABLE IF NOT EXISTS staff_category(	
    staff_category_id int auto_increment primary key,
    staff_category_name varchar(50)
);

CREATE TABLE IF NOT EXISTS employment_type(
    employment_type_id int auto_increment primary key,
    employment_type_name varchar(50)
);

CREATE TABLE IF NOT EXISTS salary_category(
    salary_category_id int auto_increment primary key, 
    base_salary varchar(20), 
    family_allowance_rate varchar(20), 
    research_allowance varchar(20), 
    library_allowance varchar(20)
);

CREATE TABLE IF NOT EXISTS employee (
    employee_id int auto_increment primary key,
    first_name varchar(50), 
    last_name varchar(50), 
    address varchar(150), 
    phone varchar(20), 
    marital_status enum('single', 'married'), 
    hire_date date, 
    bank_account varchar(34), 
    bank_name varchar(50), 
    department_id int, 
    staff_category_id int,
    employment_type_id int, 
    salary_category_id int
);

CREATE TABLE IF NOT EXISTS child (
    child_id int auto_increment primary key, 
    employee_id int, 
    birth_date date
);

CREATE TABLE IF NOT EXISTS payment (
    payment_id int auto_increment primary key, 
    employee_id int, 
    payment_date date, 
    amount varchar(20)
);

CREATE TABLE IF NOT EXISTS contract (
    contract_id int auto_increment primary key, 
    employee_id int, 
    start_date date, 
    end_date date, 
    salary_amount varchar(20)
);

ALTER TABLE child ADD FOREIGN KEY (employee_id) REFERENCES employee(employee_id) ON DELETE CASCADE;
ALTER TABLE payment ADD FOREIGN KEY (employee_id) REFERENCES employee(employee_id);
ALTER TABLE contract ADD FOREIGN KEY (employee_id) REFERENCES employee(employee_id);

ALTER TABLE employee 
ADD FOREIGN KEY (department_id) REFERENCES department(department_id),
ADD FOREIGN KEY (staff_category_id) REFERENCES staff_category(staff_category_id),
ADD FOREIGN KEY (employment_type_id) REFERENCES employment_type(employment_type_id),
ADD FOREIGN KEY (salary_category_id) REFERENCES salary_category(salary_category_id);

INSERT INTO staff_category (staff_category_name) VALUES ('Administrative'), ('Teaching');
INSERT INTO employment_type (employment_type_name) VALUES ('Permanent'), ('Contract');
INSERT INTO department (name) VALUES ('Computer Science'), ('Physics');
INSERT INTO salary_category (base_salary, family_allowance_rate, research_allowance, library_allowance) VALUES ('1200', '0.05', '250', '100');

