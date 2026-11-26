@echo off
setlocal
cd /d "%~dp0\.."
if not exist "build\v34-classes" mkdir "build\v34-classes"
javac -encoding UTF-8 -d build\v34-classes src\main\java\vn\techstore\*.java src\test\java\vn\techstore\V34SelfTest.java
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp build\v34-classes vn.techstore.V34SelfTest
exit /b %errorlevel%
