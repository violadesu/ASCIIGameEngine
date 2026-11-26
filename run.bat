@echo off
cd /d "%~dp0"
chcp 65001 >nul
call gradlew.bat -q installDist -Dhttp.nonProxyHosts=* -Dhttps.nonProxyHosts=*
if errorlevel 1 exit /b 1
call build\install\ascii-engine\bin\ascii-engine.bat %*
