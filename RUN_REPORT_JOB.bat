@echo off
setlocal
cd /d "%~dp0"
set "JAR=target\techstore-manager-4.1.1-ui-review.jar"
if not exist "%JAR%" (
  echo [ERROR] Build Maven / NetBeans first.
  exit /b 2
)
if not exist "config.properties" (
  echo [ERROR] Run START_TECHSTORE.bat once to auto-detect local SQL Server.
  exit /b 3
)
if not exist "native\mssql-jdbc_auth-12.8.1.x64.dll" (
  echo [ERROR] Missing official Windows integrated auth DLL.
  exit /b 4
)
where java >nul 2>&1
if errorlevel 1 exit /b 5
if not exist "%USERPROFILE%\TechStoreReports" mkdir "%USERPROFILE%\TechStoreReports"
java -Djava.library.path="%~dp0native" -jar "%JAR%" --report-job >> "%USERPROFILE%\TechStoreReports\job.log" 2>&1
exit /b %errorlevel%
