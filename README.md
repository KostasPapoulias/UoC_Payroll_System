# UoC Payroll System

A Java 17 + Maven + JDBC project for managing university employee payroll information using MySQL (XAMPP).

## Requirements

- **Java 17+** - Download from [oracle.com](https://www.oracle.com/java/technologies/downloads/)
- **Maven 3.8+** - Download from [maven.apache.org](https://maven.apache.org/download.cgi)
- **XAMPP** - Download from [apachefriends.org](https://www.apachefriends.org/) (includes MySQL)

## Initial Setup

### 1. Install Java 17

Verify Java installation:
```bash
java -version
javac -version
```

### 2. Install Maven

Verify Maven installation:
```bash
mvn -version
```

### 3. Start XAMPP MySQL

1. Open XAMPP Control Panel
2. Click **Start** next to Apache
3. Click **Start** next to MySQL

MySQL will run on `localhost:3306` with:
- Username: `root`
- Password: (empty by default)

Verify MySQL is running:
```bash
mysql -u root -h localhost
```

### 4. Import Database Schema

The `db/schema.sql` file contains the complete database schema and initial seed data.

#### Option A: Using MySQL CLI

```bash
mysql -u root -h localhost < db/schema.sql
```

#### Option B: Using phpMyAdmin (Web Interface)

1. Open browser and go to `http://localhost/phpmyadmin`
2. Click **Import** tab at the top
3. Click **Choose File** and select `db/schema.sql`
4. Click **Import** button
5. You should see success message


### 5. Verify Database Creation

```bash
mysql -u root -h localhost -e "SHOW DATABASES; USE uoc_payroll; SHOW TABLES;"
```

You should see all tables listed (department, employee, child, payment, contract, etc.).

## Building the Project

```bash
mvn clean install
```
