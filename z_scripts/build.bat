@echo off
REM UoC Payroll System - Build and Run Script
REM This script builds and runs the application

echo ========================================
echo UoC Payroll System - Maven Build
echo ========================================

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven not found in PATH
    echo Please install Maven 3.8+ from https://maven.apache.org/
    echo And add Maven bin directory to your System PATH
    pause
    exit /b 1
)

REM Check if Java is installed
where java >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Java not found in PATH
    echo Please install Java 17+ from https://www.oracle.com/java/technologies/downloads/
    echo And add Java bin directory to your System PATH
    pause
    exit /b 1
)

echo.
echo Maven version:
mvn -version
echo.

REM Clean and build
echo Building project (this may take 2-3 minutes on first run)...
call mvn clean install

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Build failed. Check error messages above.
    echo.
    echo Common issues:
    echo - MySQL not running (start via XAMPP Control Panel)
    echo - Database not imported (run: mysql -u root -h localhost less db\schema.sql)
    echo.
    pause
    exit /b 1
)

echo.
echo ========================================
echo Build Successful!
echo ========================================
echo.
echo Run the application with:
echo   mvn exec:java -Dexec.mainClass="com.uoc.payroll.Main"
echo.
echo Run tests with:
echo   mvn test
echo.
pause
