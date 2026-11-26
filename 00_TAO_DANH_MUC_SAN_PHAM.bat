@echo off
setlocal
cd /d "%~dp0"
echo ========================================================
echo TECHSTORE V4.1.5 - SAN PHAM CO NGUON CHINH HANG
 echo ========================================================
where py >nul 2>nul
if %errorlevel%==0 (
  py -3 "tools\web_catalog\collect_official_products.py" --out "tools\web_catalog\output"
) else (
  python "tools\web_catalog\collect_official_products.py" --out "tools\web_catalog\output"
)
if errorlevel 1 (
  echo [FAIL] Can Python 3 va duong dan du lieu hop le.
) else (
  echo [OK] Xem SAN_PHAM.csv trong tools\web_catalog\output
  echo [NOTE] KHONG GHI SQL; KHONG TAO DOANH THU/TEN SAN PHAM GIA.
)
pause
