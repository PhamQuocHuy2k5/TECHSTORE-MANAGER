@echo off
setlocal
cd /d "%~dp0.."
if not exist "build\test-classes" mkdir "build\test-classes"
javac -encoding UTF-8 -d "build\test-classes" "src\main\java\vn\techstore\DomainRules.java" "src\main\java\vn\techstore\CsvUtil.java" "src\test\java\vn\techstore\SelfTest.java"
if errorlevel 1 exit /b 1
java -cp "build\test-classes" vn.techstore.SelfTest
exit /b %errorlevel%
