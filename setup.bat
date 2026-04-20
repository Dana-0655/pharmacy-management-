@echo off
echo Starting Pharmacy DB Setup...
echo.

"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -pDhana -e "CREATE DATABASE IF NOT EXISTS pharmacy_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
if %errorlevel% neq 0 (
    echo ERROR: Could not create database. Check MySQL service/password.
    pause
    exit /b 1
)

echo Database created. Loading schema...
cd database
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" pharmacy_db -u root -pDhana < schema.sql
if %errorlevel% neq 0 (
    echo ERROR: Failed to load schema.sql. Check file/DB.
    pause
    exit /b 1
)

echo.
echo SUCCESS! DB setup complete.
echo Tables created with sample data.
echo.
echo Test connection:
"C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -pDhana pharmacy_db -e "SHOW TABLES;"
echo.
echo Now run: mvn clean spring-boot:run
echo Open: http://localhost:8080
pause
