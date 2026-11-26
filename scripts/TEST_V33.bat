@echo off
setlocal
cd /d "%~dp0\.."
if not exist build\v33-classes mkdir build\v33-classes
javac -encoding UTF-8 -d build\v33-classes src\main\java\vn\techstore\*.java src\test\java\vn\techstore\V33SelfTest.java
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp build\v33-classes vn.techstore.V33SelfTest
exit /b %errorlevel%
