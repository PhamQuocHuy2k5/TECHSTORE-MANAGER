@echo off
setlocal
cd /d "%~dp0"
python -m pip show pandas numpy scikit-learn joblib matplotlib >nul 2>&1 || (
 echo [BLOCKED] Can cai: python -m pip install -r ml\requirements.txt
 exit /b 1
)
python ml\forecast_pipeline.py --demo-seed database\01-demo-data.sql --allow-demo --output ml\results
if errorlevel 1 (echo [FAIL] Kiem tra du lieu hoac python console. & exit /b 1)
echo [PASS] ML Lab done. Mo TECHSTORE - Kiem dinh mo hinh.
endlocal
