@echo off
chcp 65001 >nul
cd /d "%~dp0"
call mvn.cmd clean test
if errorlevel 1 (echo [FAIL] Maven test & pause & exit /b 1)
java -cp "target\classes;target\test-classes" vn.techstore.V54InventorySelfTest
if errorlevel 1 (echo [FAIL] Inventory tests & pause & exit /b 1)
echo [OK] Offline tests passed. SQL Server Windows integration NOT verified.
pause
