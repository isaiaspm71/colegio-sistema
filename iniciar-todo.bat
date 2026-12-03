@echo off
REM Compila y arranca los 4 servicios (Windows). Requiere MySQL ya iniciado (docker compose up -d).
cd /d "%~dp0"
call mvn -q clean package -DskipTests
if errorlevel 1 exit /b 1
start "academico-service" java -jar academico-service\target\academico-service-1.0.0.jar
start "recintos-service"  java -jar recintos-service\target\recintos-service-1.0.0.jar
start "asistente-service" java -jar asistente-service\target\asistente-service-1.0.0.jar
start "portal-web"        java -jar portal-web\target\portal-web-1.0.0.jar
echo Listo en unos 20 segundos: http://localhost:8080
