@echo off
setlocal EnableExtensions
cd /d "%~dp0"
where java >nul 2>&1 || (echo Can cai JDK 21 truoc. & pause & exit /b 1)
where javac >nul 2>&1 || (echo Can javac trong PATH. & pause & exit /b 1)
if not exist "build\image-tools" mkdir "build\image-tools"
javac -encoding UTF-8 -d "build\image-tools" "src\main\java\vn\techstore\ProductImages.java"
if errorlevel 1 (echo LOI: Khong bien dich duoc image downloader & pause & exit /b 1)
java -cp "build\image-tools" vn.techstore.ProductImages
set "CODE=%errorlevel%"
echo.
echo Anh duoc luu tai assets\products\. Xem docs\LICENSE_REAL_IMAGES.md.
pause
exit /b %CODE%
