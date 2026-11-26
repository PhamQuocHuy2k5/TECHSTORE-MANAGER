@echo off
setlocal EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"
where javac >nul 2>nul || (echo [ERROR] Can JDK 21^&pause^&exit /b 1)
if not exist "build\v531-classes" mkdir "build\v531-classes"
echo [1/2] Compile the ACTUAL Java source and offline tests (no SQL writes)...
javac --release 21 -encoding UTF-8 -d "build\v531-classes" src\main\java\vn\techstore\*.java src\test\java\vn\techstore\*SelfTest.java
if errorlevel 1 (echo [FAIL] Compile failed&pause&exit /b 1)
set "CLASSPATH=build\v531-classes;src\main\resources"
set PASS=0
set FAIL=0
echo [2/2] Offline validations only: SQL Server integration is not covered.
for %%T in (BulkPhotoImportSelfTest ProductBatchImportSelfTest ProductImagesSelfTest SelfTest SqlAutoConnectSelfTest V32SelfTest V33SelfTest V34SelfTest V35SelfTest V36SelfTest V40SelfTest V41SelfTest V51PremiumSelfTest V53CatalogSelfTest V54ArtworkSelfTest V5OperationalGateSelfTest WebCatalogImportSelfTest) do (
  echo ============= %%T
  if "%%T"=="ProductBatchImportSelfTest" (
    java -Djava.awt.headless=true -cp "!CLASSPATH!" vn.techstore.%%T docs\test-fixture-import.xlsx
  ) else (
    java -Djava.awt.headless=true -cp "!CLASSPATH!" vn.techstore.%%T
  )
  if errorlevel 1 (set /a FAIL+=1) else (set /a PASS+=1)
)
echo ============= V3SelfTest
java -Djava.awt.headless=true -cp "!CLASSPATH!" vn.techstore.V3SelfTest "build\v531-smoke.xlsx"
if errorlevel 1 (set /a FAIL+=1) else (set /a PASS+=1)
echo.
echo [RESULT] !PASS! of 18 offline suites passed, !FAIL! failed.
echo [NOT VERIFIED] Windows SQL Server real CRUD/import/restart, Maven shaded jar.
if not "!FAIL!"=="0" (pause&exit /b 1)
pause
endlocal
