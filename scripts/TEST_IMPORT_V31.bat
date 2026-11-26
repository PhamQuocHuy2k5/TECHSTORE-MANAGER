@echo off
setlocal
cd /d "%~dp0.."
if not exist build\v31-classes mkdir build\v31-classes
javac -encoding UTF-8 -d build\v31-classes src\main\java\vn\techstore\*.java src\test\java\vn\techstore\ProductBatchImportSelfTest.java
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp build\v31-classes vn.techstore.ProductBatchImportSelfTest docs\test-fixture-import.xlsx
endlocal
