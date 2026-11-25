@echo off
setlocal
cd /d "%~dp0"
if not exist "%JAVA_HOME%\bin\java.exe" if exist "%LOCALAPPDATA%\Programs\Wacdo-JDK21\bin\java.exe" set "JAVA_HOME=%LOCALAPPDATA%\Programs\Wacdo-JDK21"
powershell.exe -NoProfile -File "%~dp0lancer-wacdo.ps1"
pause
