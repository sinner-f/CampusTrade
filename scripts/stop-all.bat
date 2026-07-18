@echo off
setlocal
set "ROOT_DIR=%~dp0.."
set "PID_FILE=%ROOT_DIR%\logs\pids.txt"

if not exist "%PID_FILE%" (
  echo No logs\pids.txt found.
  exit /b 0
)

for /f "tokens=1,2*" %%A in (%PID_FILE%) do (
  echo stopping %%B pid=%%A
  taskkill /PID %%A /T /F >nul 2>nul
)

del "%PID_FILE%" >nul 2>nul
echo Stopped services recorded in logs\pids.txt.
