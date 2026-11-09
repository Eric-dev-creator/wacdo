@echo off
setlocal
cd /d "%~dp0"
if not exist "%JAVA_HOME%\bin\java.exe" if exist "%LOCALAPPDATA%\Programs\Wacdo-JDK21\bin\java.exe" set "JAVA_HOME=%LOCALAPPDATA%\Programs\Wacdo-JDK21"
echo Wacdo - demonstration locale : http://127.0.0.1:8081/restaurants
echo Donnees locales conservees dans data. Aucun acces a Aiven.
call mvnw.cmd -B spring-boot:run -Dspring-boot.run.profiles=demo
pause
