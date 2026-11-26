@echo off
setlocal
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0AUTO_SQL_SETUP.ps1" -NoBuild
set "RC=%ERRORLEVEL%"
if not "%RC%"=="0" pause
exit /b %RC%
