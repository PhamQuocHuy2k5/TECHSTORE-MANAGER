@echo off
setlocal
chcp 65001 >nul
cd /d "%~dp0"
where ollama >nul 2>&1
if errorlevel 1 (
  echo Ollama chua duoc cai hoac khong nam trong PATH.
  echo Tai tu trang chinh thuc https://ollama.com/download va cai tren Windows.
  echo Khong bat buoc cai Ollama: ban co the dung che do Chi SQL.
  pause
  exit /b 1
)
echo ===== CAC MODEL DA CO =====
ollama list
if errorlevel 1 (
  echo Hay mo Ollama va chay lai.
  pause
  exit /b 1
)
echo.
echo De chay AI Qwen 3B cuc bo: ollama pull qwen2.5:3b
echo Lan dau tai can Internet, khong tu tai khi chua co xac nhan.
set /p ANSWER="Ban co muon tai model qwen2.5:3b (khoang 1.9GB) ngay bay gio? [Y/N]: "
if /i "%ANSWER%"=="Y" (
  ollama pull qwen2.5:3b
  if errorlevel 1 (echo Khong tai duoc model. & pause & exit /b 1)
)
echo Hoan tat. Mo TechStore Manager, vao Tro ly quan ly, bam Kiem tra Ollama.
pause
exit /b 0
