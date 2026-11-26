@echo off
setlocal
cd /d "%~dp0\.."
if not exist build\v3-classes mkdir build\v3-classes
javac -encoding UTF-8 -d build\v3-classes src\main\java\vn\techstore\*.java src\test\java\vn\techstore\V3SelfTest.java
if errorlevel 1 exit /b 1
java -cp build\v3-classes vn.techstore.V3SelfTest build\test-export.xlsx
exit /b %errorlevel%
