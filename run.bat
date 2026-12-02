@echo off
if not exist "%~dp0frontend\node_modules" (
  cd /d "%~dp0frontend"
  call npm install
)
start "BragBoard Backend" cmd /k "cd /d %~dp0backend && mvnw.cmd spring-boot:run"
start "BragBoard Frontend" cmd /k "cd /d %~dp0frontend && npm run dev -- --host 0.0.0.0"
