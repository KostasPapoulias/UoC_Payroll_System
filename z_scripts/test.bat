@echo off
REM UoC Payroll System - Run Tests Script

echo ========================================
echo UoC Payroll System - Running Tests
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven not found in PATH
    echo Please run build.bat first
    pause
    exit /b 1
)

echo Running JUnit 5 tests...
echo Tests will skip gracefully if MySQL is not available.
echo.

call mvn test

if %ERRORLEVEL% EQU 0 (
    echo.
    echo ========================================
    echo Tests Completed Successfully!
    echo ========================================
) else (
    echo.
    echo Tests completed with warnings or errors
)

echo.
pause
