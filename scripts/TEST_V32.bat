@echo off
cd /d "%~dp0.."
if not exist build\v32-classes mkdir build\v32-classes
javac -encoding UTF-8 -d build\v32-classes src\main\java\vn\techstore\*.java src\test\java\vn\techstore\V32SelfTest.java
if errorlevel 1 exit /b 1
java -Djava.awt.headless=true -cp build\v32-classes vn.techstore.V32SelfTest
exit /b %errorlevel%
