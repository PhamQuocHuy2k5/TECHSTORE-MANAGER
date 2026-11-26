@echo off
setlocal
cd /d "%~dp0"
echo ==== TEST ALL JAVA OFFLINE V4 ====
for %%F in (TEST_OFFLINE.bat TEST_V3.bat TEST_IMPORT_V31.bat TEST_V32.bat TEST_V33.bat TEST_V34.bat TEST_V35.bat TEST_V36.bat) do (
 echo === %%F ===
 call scripts\%%F
 if errorlevel 1 exit /b 1
)
if not exist build\v40-classes mkdir build\v40-classes
javac -encoding UTF-8 -d build\v40-classes src\main\java\vn\techstore\*.java src\test\java\vn\techstore\V40SelfTest.java src\test\java\vn\techstore\V40CopilotBenchmark.java
if errorlevel 1 exit /b 1
java -cp build\v40-classes vn.techstore.V40SelfTest
if errorlevel 1 exit /b 1
java -cp build\v40-classes vn.techstore.V40CopilotBenchmark
if errorlevel 1 exit /b 1
echo [PASS] JAVA OFFLINE TESTS, but NOT SQL Windows integration.
endlocal
