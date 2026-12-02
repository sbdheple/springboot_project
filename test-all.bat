@echo off
setlocal
cd /d "%~dp0backend"
call mvnw.cmd clean test
if errorlevel 1 exit /b %errorlevel%
echo.
echo JUnit tests passed. JaCoCo report: %~dp0backend\target\site\jacoco\index.html
endlocal
