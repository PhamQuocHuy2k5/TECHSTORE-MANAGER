@echo off
setlocal
cd /d "%~dp0"
echo ========================================================
echo TECHSTORE V4.1.5 - ONLINE PRODUCT METADATA (OPT-IN)
echo ========================================================
echo Chu y: Phai co Internet. Chi doc trang cong khai neu robots.txt cho phep.
echo Khong tu tai anh, khong thay doi database, khong tu tao gia VND.
set /p CONFIRM=Nhap ONLINE de thu thap (bo qua de huy): 
if /I not "%CONFIRM%"=="ONLINE" goto CANCEL
where py >nul 2>nul
if %errorlevel%==0 (
  py -3 "tools\web_catalog\collect_official_products.py" --fetch --out "tools\web_catalog\output"
) else (
  python "tools\web_catalog\collect_official_products.py" --fetch --out "tools\web_catalog\output"
)
if errorlevel 1 echo [FAIL] Xem loi Python va ket noi mang.
goto END
:CANCEL
echo Da huy. Khong thay doi du lieu.
:END
pause
