@echo off
rem start-all.ps1 checks java, mvn, node, pnpm, mysql/docker and writes logs\pids.txt.
rem It starts backend services including api-gateway, then the frontend.
setlocal
set "SCRIPT_DIR=%~dp0"
powershell -NoProfile -ExecutionPolicy Bypass -File "%SCRIPT_DIR%start-all.ps1" %*
exit /b %ERRORLEVEL%
