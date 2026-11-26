@echo off
setlocal
cd /d "%~dp0\.."
if not exist "build\v35-classes" mkdir "build\v35-classes"
javac -encoding UTF-8 -d build\v35-classes src\main\java\vn\techstore\*.java src\test\java\vn\techstore\V35SelfTest.java
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp build\v35-classes vn.techstore.V35SelfTest
exit /b %errorlevel%
