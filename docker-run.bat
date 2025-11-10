@echo off
echo Building and starting Online Voting System...
echo.

docker-compose down
docker-compose up --build -d

echo.
echo Waiting for application to start...
timeout /t 15 /nobreak >nul

echo.
echo Application is running at: http://localhost:8080
echo Default admin login: admin / admin123
echo.
echo Opening browser...
start http://localhost:8080

pause