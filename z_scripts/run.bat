@echo off
REM UoC Payroll System - Run Application Script

echo ========================================
echo UoC Payroll System - Running
echo ========================================
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    echo ERROR: Maven not found in PATH
    echo Please run build.bat first, or check Maven installation
    pause
    exit /b 1
)

REM Check if already built
if not exist "target\classes\com\uoc\payroll\Main.class" (
    echo ERROR: Application not built yet
    echo Please run build.bat first
    pause
    exit /b 1
)

echo Running application...
echo.
call mvn exec:java -Dexec.mainClass="com.uoc.payroll.Main"

pause
