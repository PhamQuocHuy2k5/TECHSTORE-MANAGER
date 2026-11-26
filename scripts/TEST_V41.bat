@echo off
setlocal
cd /d "%~dp0\.."
if not exist build\v41-classes mkdir build\v41-classes
javac -encoding UTF-8 -d build\v41-classes src\main\java\vn\techstore\*.java src\test\java\vn\techstore\V41SelfTest.java
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp build\v41-classes vn.techstore.V41SelfTest
if errorlevel 1 exit /b 1
endlocal
