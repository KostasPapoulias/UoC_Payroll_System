@echo off
REM UoC Payroll System - Import Database Schema
REM This script imports the database schema into MySQL

echo ========================================
echo UoC Payroll System - Database Setup
echo ========================================
echo.

REM Check if MySQL is installed
where mysql >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: MySQL not found in PATH
    echo Please install XAMPP from https://www.apachefriends.org/
    echo Or install MySQL from https://dev.mysql.com/downloads/
    echo.
    echo Make sure MySQL is started:
    echo 1. Open XAMPP Control Panel
    echo 2. Click "Start" next to MySQL
    echo 3. Run this script again
    echo.
    pause
    exit /b 1
)

REM Check if MySQL is running
mysql -u root -h localhost -e "SELECT 1" >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Cannot connect to MySQL
    echo Please start MySQL:
    echo 1. Open XAMPP Control Panel
    echo 2. Click "Start" next to MySQL
    echo 3. Run this script again
    echo.
    pause
    exit /b 1
)

REM Check if schema file exists
if not exist "..\db\schema.sql" (
    echo ERROR: ..\db\schema.sql not found
    echo Please run this script from the z_scripts directory
    pause
    exit /b 1
)

echo Importing database schema...
echo This will:
echo   - Drop existing uoc_payroll database (if exists)
echo   - Create new database with tables
echo   - Insert seed data
echo.

REM Import the schema
mysql -u root -h localhost < ..\db\schema.sql

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Failed to import schema
    echo Please check:
    echo   - MySQL is running (XAMPP Control Panel)
    echo   - MySQL user 'root' with no password (default XAMPP)
    echo   - ..\db\schema.sql file exists
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Database Setup Successful!
echo ========================================
echo.
echo Verifying...
mysql -u root -h localhost -e "USE uoc_payroll; SELECT COUNT(*) as table_count FROM information_schema.TABLES WHERE TABLE_SCHEMA = 'uoc_payroll';"

echo.
echo Database is ready. You can now:
echo   1. Run: build.bat  (to build the project)
echo   2. Run: run.bat    (to run the application)
echo.
pause
