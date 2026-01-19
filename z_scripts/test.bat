@echo off
REM UoC Payroll System - Run Tests Script

echo ========================================
echo UoC Payroll System - Running Tests
echo ========================================
echo.

REM Resolve Maven executable (prefer PATH, else user install)
set "MVN_CMD=mvn"
where %MVN_CMD% >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    if exist "C:\Users\kosta\Downloads\apache-maven-3.9.12-bin\apache-maven-3.9.12\bin\mvn.cmd" (
        set "MVN_CMD=C:\Users\kosta\Downloads\apache-maven-3.9.12-bin\apache-maven-3.9.12\bin\mvn.cmd"
    ) else (
        echo ERROR: Maven not found in PATH
        echo Please run build.bat first
        pause
        exit /b 1
    )
)

echo Running JUnit 5 tests...
echo Tests will skip gracefully if MySQL is not available.
echo.

cd ..
call %MVN_CMD% test
cd z_scripts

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
