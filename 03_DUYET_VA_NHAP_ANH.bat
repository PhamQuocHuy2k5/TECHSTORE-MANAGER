@echo off
setlocal
cd /d "%~dp0"
where py >nul 2>&1
if not errorlevel 1 (set "PY=py -3") else (set "PY=python")
%PY% "tools\real_photo_pipeline\approve_reviewed_photos.py"
echo.
echo Neu da tao PHOTO_APPROVALS.csv: mo bang Excel, duyet tung anh, chay lai file nay.
pause
