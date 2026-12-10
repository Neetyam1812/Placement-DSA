@echo off
echo ===================================================
echo   Setting Up Project Lombok for Eclipse / STS IDE
echo ===================================================
echo.
set LOMBOK_JAR=C:\Users\HP\.m2\repository\org\projectlombok\lombok\1.18.30\lombok-1.18.30.jar

if not exist "%LOMBOK_JAR%" (
    echo Lombok JAR not found in local Maven repo. Resolving dependencies...
    call "%~dp0mvnw.cmd" dependency:resolve
)

if exist "%LOMBOK_JAR%" (
    echo Launching Lombok Installer GUI...
    echo.
    echo In the Lombok window:
    echo  1. If Eclipse is not auto-detected, click "Specify location..." and select eclipse.exe (or SpringToolSuite4.exe).
    echo  2. Click "Install / Update".
    echo  3. Restart Eclipse and run "Project -> Clean..." in Eclipse.
    echo.
    java -jar "%LOMBOK_JAR%"
) else (
    echo Error: Could not locate lombok.jar.
)
pause
