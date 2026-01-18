@echo off
REM UoC Payroll System - Run Application Script

echo ========================================
echo UoC Payroll System - Running
echo ========================================
echo.

REM Resolve Maven executable (prefer PATH, else user install)
set "MVN_CMD=mvn"
where %MVN_CMD% >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    if exist "C:\Users\kosta\Downloads\apache-maven-3.9.12-bin\apache-maven-3.9.12\bin\mvn.cmd" (
        set "MVN_CMD=C:\Users\kosta\Downloads\apache-maven-3.9.12-bin\apache-maven-3.9.12\bin\mvn.cmd"
    ) else (
        echo ERROR: Maven not found
        echo Please run build.bat first, or check Maven installation
        pause
        exit /b 1
    )
)

REM Check if already built
if not exist "..\target\classes\com\uoc\payroll\Main.class" (
    echo ERROR: Application not built yet
    echo Please run build.bat first
    pause
    exit /b 1
)

echo Running application...
echo.
cd ..
call %MVN_CMD% exec:java -Dexec.mainClass="com.uoc.payroll.Main"
cd z_scripts

pause
