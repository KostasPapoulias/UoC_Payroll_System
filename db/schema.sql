drop database if exists uoc_payroll;
create database uoc_payroll;
USE uoc_payroll;

create table if not exists department( 
    department_id int auto_increment primary key, 
    name varchar(100)
);

create table if not exists staff_category(	
    staff_category_id int auto_increment primary key,
    staff_category_name varchar(50)
);

create table if not exists employment_type(
    employment_type_id int auto_increment primary key,
    employment_type_name varchar(50)
);

create table if not exists salary_category(
    salary_category_id int auto_increment primary key, 
    name varchar(100) not null unique,
    base_salary decimal(10,2), 
    family_allowance_rate decimal(4,2), 
    research_allowance decimal(10,2), 
    library_allowance decimal(10,2)
);

create table if not exists employee(
    employee_id int auto_increment primary key,
    first_name varchar(50),
    last_name varchar(50),
    address varchar(150),
    phone varchar(20), 
    marital_status enum('single', 'married'), 
    hire_date date, 
    is_active boolean default true,
    bank_account varchar(34), 
    bank_name varchar(50), 
    department_id int, 
    staff_category_id int,
    employment_type_id int, 
    salary_category_id int,
    
    foreign key (department_id) references department(department_id),
	foreign key (staff_category_id) references staff_category(staff_category_id),
	foreign key (employment_type_id) references employment_type(employment_type_id),
	foreign key (salary_category_id) references salary_category(salary_category_id)
);

create table if not exists child (
    child_id int auto_increment primary key, 
    employee_id int, 
    birth_date date,
    foreign key (employee_id) references employee(employee_id) on delete cascade
);

create table if not exists payment (
    payment_id int auto_increment primary key, 
    employee_id int, 
    payment_date date, 
    base_amount decimal(10,2),
    family_allowance decimal(10,2),
    other_allowance decimal(10,2),
    total_amount decimal(10,2),
    
    foreign key (employee_id) references employee(employee_id)
);

create table if not exists contract (
    contract_id int auto_increment primary key, 
    employee_id int, 
    start_date date, 
    end_date date, 
    salary_amount decimal(10,2),
    foreign key(employee_id) references employee(employee_id)
);



insert into staff_category (staff_category_name) values ('Administrative'), ('Teaching');
insert into employment_type (employment_type_name)values ('Permanent'), ('Contract');
insert into department (name)values ('Computer Science'), ('Physics'),('Maths'),('Chemistry'),('Biology');


insert into salary_category (name, base_salary, family_allowance_rate, research_allowance, library_allowance)
values 
    ('Administrative Permanent', 1200.00, 0.05, 0.00, 0.00),
    ('Administrative Contract', 0.00, 0.05, 0.00, 0.00),
    ('Teaching Permanent', 1500.00, 0.05, 250.00, 0.00),
    ('Teaching Contract', 0.00, 0.05, 0.00, 100.00)
on duplicate key update 
    name = values(name);

create view view_active_permanent_employees as
select
	e.employee_id,
	e.first_name,
	e.last_name,
	e.department_id,
	e.hire_date
from 
	employee e
join employment_type et on e.employment_type_id = et.employment_type_id
where e.is_active = true 
and et.employment_type_name = 'Permanent';



create view full_emp_details as 
select
	e.employee_id,
	e.first_name,
	e.last_name,
	e.address,
	e.phone,
	e.marital_status,
	e.hire_date,
	e.is_active,
	e.bank_account,
	e.bank_name,
	e.department_id,
    e.staff_category_id,
    e.employment_type_id,
    e.salary_category_id,
    d.name AS department_name,
    sc.staff_category_name,
    et.employment_type_name,
    sl.base_salary
from employee e
left join department d on e.department_id = d.department_id
left join staff_category sc on e.staff_category_id = sc.staff_category_id
left join employment_type et on e.employment_type_id = et.employment_type_id
left join salary_category sl on e.salary_category_id = sl.salary_category_id;


-- H coalesce μετατρέπει τα NULL σε 0 λόγο πραξεων
-- H greattest συγκρινει τον μισθό με τη συμβαση και επιλέγει το μεγαλύτερο
create view based_on_category as 
select
    sc.staff_category_name as category,
    count(e.employee_id) as total_active_employees,
    max(greatest(coalesce(sl.base_salary, 0), coalesce(c.salary_amount, 0))) as max_salary,
    min(greatest(coalesce(sl.base_salary, 0), coalesce(c.salary_amount, 0))) as min_salary,
    avg(greatest(coalesce(sl.base_salary, 0), coalesce(c.salary_amount,  0))) as avg_salary,
    sum(greatest(coalesce(sl.base_salary, 0), coalesce(c.salary_amount, 0))) as total_monthly_cost,
    sum(greatest(coalesce(sl.base_salary * 12, 0),coalesce(c.salary_amount* 12, 0))) as est_yearly_cost
from employee e
join staff_category sc on e.staff_category_id = sc.staff_category_id
left join salary_category sl on e.salary_category_id = sl.salary_category_id
left join contract c on e.employee_id = c.employee_id
where e.is_active = true 
group by sc.staff_category_name;











