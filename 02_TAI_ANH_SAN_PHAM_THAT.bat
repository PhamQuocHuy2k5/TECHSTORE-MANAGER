@echo off
setlocal
cd /d "%~dp0"
where py >nul 2>&1
if not errorlevel 1 (set "PY=py -3") else (set "PY=python")
echo TECHSTORE - Lay ung vien anh THUC TE tu trang hang, CHUA TU DONG DUYET.
echo Khong doi database, khong xoa anh da co.
%PY% "tools\real_photo_pipeline\get_real_photos.py"
echo.
echo Xem tools\real_photo_pipeline\REVIEW_FIRST va PHOTO_REVIEW.csv
pause
