@echo off
REM Carga las 2 bases de datos (tablas, stored procedures y datos) en un MySQL ya instalado.
chcp 65001 >nul
cd /d "%~dp0"
set "MYSQL=mysql"
where mysql >nul 2>nul || set "MYSQL=C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe"
if not "%MYSQL%"=="mysql" if not exist "%MYSQL%" set "MYSQL=C:\Program Files\MySQL\MySQL Server 8.4\bin\mysql.exe"
if not "%MYSQL%"=="mysql" if not exist "%MYSQL%" goto nomysql

set /p PASS=Contrasena del usuario root de MySQL (Enter = colegio123): 
if "%PASS%"=="" set PASS=colegio123

"%MYSQL%" -u root -p%PASS% --default-character-set=utf8mb4 < database\01_academico.sql
if errorlevel 1 goto fallo
"%MYSQL%" -u root -p%PASS% --default-character-set=utf8mb4 < database\02_recintos.sql
if errorlevel 1 goto fallo

echo.
echo LISTO: se crearon colegio_academico y colegio_recintos.
pause
exit /b 0

:nomysql
echo No encontre mysql.exe. Instala MySQL Server 8 o agrega su carpeta bin al PATH.
pause
exit /b 1

:fallo
echo.
echo ERROR al cargar la base de datos. Revisa que el servicio MySQL este iniciado y que la contrasena sea correcta.
pause
exit /b 1
