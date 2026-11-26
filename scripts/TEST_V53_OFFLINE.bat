@echo off
chcp 65001 >nul
cd /d "%~dp0.."
call mvn.cmd test
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp "target\classes;target\test-classes" vn.techstore.V53CatalogSelfTest
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp "target\classes;target\test-classes" vn.techstore.ProductBatchImportSelfTest docs\test-fixture-import.xlsx
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp "target\classes;target\test-classes" vn.techstore.V51PremiumSelfTest
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp "target\classes;target\test-classes" vn.techstore.V41SelfTest
exit /b %errorlevel%
