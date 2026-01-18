@echo off
REM UoC Payroll System - Build and Run Script
REM This script builds and runs the application

echo ========================================
echo UoC Payroll System - Maven Build
echo ========================================

REM Resolve Maven executable (prefer PATH, else user install)
set "MVN_CMD=mvn"
where %MVN_CMD% >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    if exist "C:\Users\kosta\Downloads\apache-maven-3.9.12-bin\apache-maven-3.9.12\bin\mvn.cmd" (
        set "MVN_CMD=C:\Users\kosta\Downloads\apache-maven-3.9.12-bin\apache-maven-3.9.12\bin\mvn.cmd"
    ) else (
        echo ERROR: Maven not found
        echo Install Maven 3.8+ and ensure mvn is in PATH
        pause
        exit /b 1
    )
)

REM Resolve Java (prefer PATH, else known Adoptium install); also ensure JAVA_HOME is valid
set "JAVA_CMD=java"
set "JAVAC_CMD=javac"
set "JDK_KNOWN=C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"

REM If JAVA_HOME is set but invalid, clear it
if defined JAVA_HOME (
    if not exist "%JAVA_HOME%\bin\java.exe" (
        echo WARNING: JAVA_HOME points to invalid JDK: %JAVA_HOME%
        set "JAVA_HOME="
    )
)

REM If JAVA_HOME not set, try known Adoptium path
if not defined JAVA_HOME (
    if exist "%JDK_KNOWN%\bin\java.exe" (
        set "JAVA_HOME=%JDK_KNOWN%"
    )
)

REM If still not set, fall back to PATH detection
where %JAVA_CMD% >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    if defined JAVA_HOME (
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
        set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
    ) else if exist "%JDK_KNOWN%\bin\java.exe" (
        set "JAVA_HOME=%JDK_KNOWN%"
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
        set "JAVAC_CMD=%JAVA_HOME%\bin\javac.exe"
    ) else (
        echo ERROR: Java not found in PATH and no valid JAVA_HOME detected
        echo Please install Java 17+ and set JAVA_HOME to the JDK root
        pause
        exit /b 1
    )
) else (
    if not defined JAVA_HOME (
        REM Derive JAVA_HOME from java.exe path
        for /f "tokens=*" %%i in ('where java') do set "JAVA_EXE=%%i"
        for %%i in ("%JAVA_EXE%") do set "JAVA_HOME=%%~dpi.."
    )
)

REM Final check
if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERROR: JAVA_HOME is set but invalid: %JAVA_HOME%
    echo Please set JAVA_HOME to your JDK root (contains bin\java.exe)
    pause
    exit /b 1
)

echo.
echo Maven version:
%MVN_CMD% -version
echo.

REM Go to project root
cd ..

REM Clean and build
echo Building project (this may take 2-3 minutes on first run)...
call %MVN_CMD% clean install

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Build failed. Check error messages above.
    echo.
    echo Common issues:
    echo - MySQL not running (start via XAMPP Control Panel)
    echo - Database not imported (run setup-db.bat from z_scripts folder)
    echo.
    pause
    cd z_scripts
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
cd z_scripts
pause
