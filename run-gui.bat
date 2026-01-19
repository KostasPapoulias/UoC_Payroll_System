@echo off
REM Launch the Swing GUI application

echo ========================================
echo UoC Payroll System - Swing GUI
echo ========================================
echo.

REM Resolve Maven executable (prefer user install path, else PATH)
set "MVN_CMD=C:\Users\kosta\Downloads\apache-maven-3.9.12-bin\apache-maven-3.9.12\bin\mvn.cmd"
if not exist "%MVN_CMD%" (
    set "MVN_CMD=mvn"
    where %MVN_CMD% >nul 2>nul
    if %ERRORLEVEL% NEQ 0 (
        echo ERROR: Maven not found
        echo Install Maven or adjust MVN_CMD path in run-gui.bat
        pause
        exit /b 1
    )
)

REM Resolve Java and ensure JAVA_HOME
set "JAVA_CMD=java"
set "JDK_KNOWN=C:\Program Files\Eclipse Adoptium\jdk-17.0.17.10-hotspot"

if defined JAVA_HOME (
    if not exist "%JAVA_HOME%\bin\java.exe" (
        echo WARNING: JAVA_HOME points to invalid JDK: %JAVA_HOME%
        set "JAVA_HOME="
    )
)

if not defined JAVA_HOME (
    if exist "%JDK_KNOWN%\bin\java.exe" (
        set "JAVA_HOME=%JDK_KNOWN%"
    )
)

where %JAVA_CMD% >nul 2>nul
if %ERRORLEVEL% NEQ 0 (
    if defined JAVA_HOME (
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    ) else if exist "%JDK_KNOWN%\bin\java.exe" (
        set "JAVA_HOME=%JDK_KNOWN%"
        set "JAVA_CMD=%JAVA_HOME%\bin\java.exe"
    ) else (
        echo ERROR: Java not found and no valid JAVA_HOME detected
        pause
        exit /b 1
    )
) else (
    if not defined JAVA_HOME (
        for /f "tokens=*" %%i in ('where java') do set "JAVA_EXE=%%i"
        for %%i in ("%JAVA_EXE%") do set "JAVA_HOME=%%~dpi.."
    )
)

if not exist "%JAVA_HOME%\bin\java.exe" (
    echo ERROR: JAVA_HOME is invalid: %JAVA_HOME%
    pause
    exit /b 1
)

REM Check if already built
if not exist "target\classes\com\uoc\payroll\SwingApp.class" (
    echo ERROR: Application not built yet
    echo Please run z_scripts\build.bat first
    pause
    exit /b 1
)

echo Launching Swing GUI...
echo.
set "EXEC_MAIN=com.uoc.payroll.SwingApp"
call %MVN_CMD% exec:java -Dexec.mainClass="%EXEC_MAIN%" -Dexec.cleanupDaemonThreads=false -Dexec.classpathScope=runtime

pause
