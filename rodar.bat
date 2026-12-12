@echo off
REM Compila as classes e liga o site da Xands Burger (Windows)
cd /d "%~dp0"
echo Compilando...
if exist out rmdir /s /q out
javac -encoding UTF-8 -d out src\*.java
if errorlevel 1 pause & exit /b 1
echo Iniciando...
java -cp "out;lib/*" Servidor
pause
