# UoC Payroll System Setup Guide

This guide will get you up and running.

## Step 1: Install Prerequisites (One-time Setup)

You need to install three things. If you already have them installed, skip to Step 2.

### A) Install Java 17+

**Windows:**
1. Go to https://www.oracle.com/java/technologies/downloads/
2. Download "Java 17 LTS" for Windows (x64)
3. Run the installer, click "Next" → "Install" → "Finish"
4. **IMPORTANT:** Add Java to PATH:
   - Press `Win + X` → "System"
   - Click "Advanced system settings"
   - Click "Environment Variables"
   - Under "System variables", click "Path" → "Edit"
   - Click "New" and paste: `C:\Program Files\Java\jdk-17\bin`
   - Click OK three times

**Verify installation:**
```bash
java -version
javac -version
```
Both should show version 17 or higher.

### B) Install Maven 3.8+

**Windows:**
1. Go to https://maven.apache.org/download.cgi
2. Click "apache-maven-3.9.x-bin.zip" (latest version)
3. Extract to `C:\Maven` (or any location)
4. **IMPORTANT:** Add Maven to PATH:
   - Press `Win + X` → "System"
   - Click "Advanced system settings"
   - Click "Environment Variables"
   - Under "System variables", click "Path" → "Edit"
   - Click "New" and paste: `C:\Maven\bin`
   - Click OK three times

**Verify installation:**
```bash
mvn -version
```
Should show Maven version 3.8 or higher and Java 17 or higher.

### C) Install XAMPP (Includes MySQL)

**Windows:**
1. Go to https://www.apachefriends.org/
2. Download XAMPP for Windows
3. Run installer, select "Apache" + "MySQL" + "PHP" (Apache optional)
4. Click "Finish" after installation
5. Open XAMPP Control Panel
6. Click **Start** next to MySQL (should turn green)

**Verify installation:**
- MySQL should show as "Running" in XAMPP Control Panel
- Open Command Prompt and type: `mysql -u root -h localhost` 
    or do this if it fails `"C:\xampp\mysql\bin\mysql.exe" -u root -h localhost`
- You should see MySQL command prompt (type `EXIT` to quit)

---

## Step 2: Import Database Schema

Now you need to create the database.

**Windows**
1. Open File Explorer
2. Navigate to your project folder
3. Double-click `setup-db.bat`
4. Wait for "Database Setup Successful!" message
5. Close the window


**Linux/macOS:**
```bash
mysql -u root -h localhost < db/schema.sql
```

**Verify database was created:**
```bash
mysql -u root -h localhost -e "USE uoc_payroll; SHOW TABLES;"
```
or do this if it fails 
"C:\xampp\mysql\bin\mysql.exe" -u root -h localhost -e "USE uoc_payroll; SHOW TABLES;"


You should see these 8 tables:
- child
- contract
- department
- employee
- employment_type
- payment
- salary_category
- staff_category

---

## Step 3: Build and Run the Application

### Build the Project

**Windows:**
1. Double-click `build.bat` in your project folder
2. Wait for "Build Successful!" message
3. First run takes 2-3 minutes to download dependencies
4. Close the window


**Linux/macOS:**
```bash
mvn clean install
```

### Run the Application

**Windows (Easy Way):**
1. Double-click `run.bat` in your project folder
2. You should see output like this:
```
Connected OK

Departments:
--------------------------------------------------
Department ID: 1, Name: Computer Science
Department ID: 2, Name: Physics
--------------------------------------------------
```
3. Close the window


**Linux/macOS:**
```bash
mvn exec:java -Dexec.mainClass="com.uoc.payroll.Main"
```

---

## Success Checklist

After all 3 steps, verify:

- [ ] Java 17+ installed (`java -version`)
- [ ] Maven installed (`mvn -version`)
- [ ] MySQL running (XAMPP Control Panel shows "Running")
- [ ] Database schema imported (can see 8 tables)
- [ ] Project builds successfully (`build.bat` completes)
- [ ] Application runs and shows "Connected OK"

---


The application is now set up and working.

### Run Tests
```bash
test.bat
```
(or `mvn test` on Linux/macOS)
