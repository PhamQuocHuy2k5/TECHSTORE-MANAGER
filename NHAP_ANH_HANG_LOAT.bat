@echo off
setlocal EnableExtensions
cd /d "%~dp0"
where javac >nul 2>&1 || (echo Can JDK 21, khong tim thay javac. & pause & exit /b 1)
if not exist "build\image-tools" mkdir "build\image-tools"
javac -encoding UTF-8 -d "build\image-tools" "src\main\java\vn\techstore\ProductImages.java" "src\main\java\vn\techstore\BulkPhotoImport.java"
if errorlevel 1 (echo Loi bien dich cong cu. & pause & exit /b 1)
java -cp "build\image-tools" vn.techstore.BulkPhotoImport "bulk_inbox" "assets\products" "docs\SKU_LIST.txt"
set "RC=%errorlevel%"
echo.
echo Kiem tra ket qua tai assets\products va docs\IMAGE_MATCHING_GUIDE.csv
echo Danh sach SKU trong BAT la du lieu mau V2; trong ung dung Nut Nhap anh loat doc SKU tu SQL Server that.
pause
exit /b %RC%
