@echo off
setlocal
cd /d "%~dp0\.."
python -m unittest discover -s tools\web_catalog -p test_web_catalog.py -v
if errorlevel 1 exit /b 1
if not exist build\v415-classes mkdir build\v415-classes
javac -encoding UTF-8 -d build\v415-classes src\main\java\vn\techstore\*.java src\test\java\vn\techstore\WebCatalogImportSelfTest.java
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp build\v415-classes vn.techstore.WebCatalogImportSelfTest
if errorlevel 1 exit /b 1
echo PASS TECHSTORE WEB CATALOG V4.1.5
