@echo off
chcp 65001 >nul
setlocal
cd /d "%~dp0"
powershell.exe -NoProfile -ExecutionPolicy Bypass -File "%~dp0tools\START_V57_COMPLETE.ps1" -Demo2026
if errorlevel 1 (
 echo.
 echo [LOI] Kiem tra thong bao phia tren; SQL Server khong bi reset.
 pause
)
endlocal
