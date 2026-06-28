@echo off
title Arnie Booking Service Launcher
echo ===================================================
echo   Arnie Booking Service - Local Starter
echo ===================================================
echo.

:: Ensure we are in the script's directory
cd /d "%~dp0"

:: Check if Java is installed
java -version >nul 2>&1
if %errorlevel% neq 0 goto NoJava

:: Check if Maven is installed
mvn -version >nul 2>&1
if %errorlevel% neq 0 goto NoMaven

:: Check for credentials.properties
if not exist "arnie-booking-service\credentials.properties" goto NoCredentials

:StartServer
echo [INFO] Wechsle in das Projektverzeichnis und starte den Spring Boot Server...
cd arnie-booking-service
mvn spring-boot:run
goto End

:NoJava
echo [ERROR] Java ist nicht in den Systemumgebungs-Variablen (PATH) enthalten!
echo Bitte stelle sicher, dass Java 21 oder neuer installiert ist.
pause
exit /b 1

:NoMaven
echo [ERROR] Maven (mvn) ist nicht in den Systemumgebungs-Variablen (PATH) enthalten!
echo Bitte installiere Maven, um das Projekt zu bauen und auszufuehren.
pause
exit /b 1

:NoCredentials
echo [WARNUNG] Keine credentials.properties in 'arnie-booking-service/' gefunden!
echo Bitte stelle sicher, dass du die credentials.properties nach der Anleitung
echo im README.md erstellst, damit Telegram und Google Kalender funktionieren.
echo.
choice /M "Trotzdem fortfahren"
if errorlevel 2 goto CancelStart
goto StartServer

:CancelStart
pause
exit /b 1

:End
pause
