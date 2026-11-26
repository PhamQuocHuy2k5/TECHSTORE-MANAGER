@echo off
setlocal
cd /d "%~dp0"
call scripts\TEST_OFFLINE.bat
if errorlevel 1 (pause & exit /b 1)
call scripts\TEST_IMAGES.bat
if errorlevel 1 (pause & exit /b 1)
call scripts\TEST_BULK_IMAGES.bat
if errorlevel 1 (pause & exit /b 1)
call scripts\TEST_V3.bat
if errorlevel 1 (pause & exit /b 1)
call scripts\TEST_IMPORT_V31.bat
if errorlevel 1 (pause & exit /b 1)
call scripts\TEST_V32.bat
if errorlevel 1 (pause & exit /b 1)
call scripts\TEST_V33.bat
if errorlevel 1 (pause & exit /b 1)
call scripts\TEST_V34.bat
if errorlevel 1 (pause & exit /b 1)
call scripts\TEST_V35.bat
if errorlevel 1 (pause & exit /b 1)
call scripts\TEST_V36.bat
if errorlevel 1 (pause & exit /b 1)
call TEST_ALL_OFFLINE_V40.bat
if errorlevel 1 (pause & exit /b 1)
where mvn >nul 2>&1
if errorlevel 1 (
 echo Maven not found. Standalone self-test passed; Maven build SKIPPED.
 pause
 exit /b 2
)
call mvn -B clean verify
if errorlevel 1 (pause & exit /b 1)
echo Build and Maven tests passed. Next: SQL Server integration testing.
pause
