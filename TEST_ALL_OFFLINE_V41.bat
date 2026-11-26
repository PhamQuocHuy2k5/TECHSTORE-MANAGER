@echo off
setlocal
cd /d "%~dp0"
call TEST_ALL_OFFLINE_V40.bat
if errorlevel 1 exit /b 1
call scripts\TEST_V41.bat
if errorlevel 1 exit /b 1
echo [PASS] V4.1 OFFLINE. SQL Server and Windows application integration NOT tested here.
endlocal
