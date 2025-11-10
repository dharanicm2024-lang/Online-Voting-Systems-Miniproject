@echo off
echo Starting JavaFX Online Voting System...
echo.

REM Check if Maven is installed
mvn --version >nul 2>&1
if %errorlevel% neq 0 (
    echo Error: Maven is not installed or not in PATH
    echo Please install Maven and try again
    pause
    exit /b 1
)

echo Compiling and running the application...
mvn clean javafx:run

pause