@echo off
cd /d "%~dp0"
call gradlew.bat build -Dhttp.nonProxyHosts=* -Dhttps.nonProxyHosts=*
