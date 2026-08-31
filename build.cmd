@echo off
cd /d "%~dp0"
chcp 65001 >nul 2>nul
title BedrockSkeleton Build

:menu
cls
echo ============================================
echo   BedrockSkeleton Build v1.2.0
echo ============================================
echo.
echo   [1] Server plugin (Bukkit/Paper)
echo   [2] NeoForge mod
echo   [3] Fabric mod
echo   [4] All
echo   [0] Clean
echo   [Q] Quit
echo.
set /p choice="  Select: "

if /i "%choice%"=="Q" goto :exit
if "%choice%"=="0" goto :clean
if "%choice%"=="1" goto :bukkit
if "%choice%"=="2" goto :neoforge
if "%choice%"=="3" goto :fabric
if "%choice%"=="4" goto :all

echo   Invalid choice
timeout /t 1 /nobreak >nul
goto :menu

:bukkit
cls
echo   [*] Building Bukkit plugin...
call gradlew.bat :common:build :bukkit:jar --configure-on-demand
goto :result

:neoforge
cls
echo   [*] Building NeoForge mod...
call gradlew.bat :neoforge:build --configure-on-demand
goto :result

:fabric
cls
echo   [*] Building Fabric mod...
call gradlew.bat :fabric:build --configure-on-demand
goto :result

:all
cls
echo   [*] Building plugin + NeoForge...
call gradlew.bat :common:build :bukkit:jar
if errorlevel 1 goto :result
call gradlew.bat :fabric:build --configure-on-demand
if errorlevel 1 goto :result
call gradlew.bat :neoforge:build --configure-on-demand
goto :result

:clean
cls
echo   [*] Cleaning...
call gradlew.bat clean --configure-on-demand
goto :result

:result
echo.
if %ERRORLEVEL% EQU 0 (
    echo   [OK] Build successful
) else (
    echo   [FAIL] error %ERRORLEVEL%
)
echo.
pause
goto :menu

:exit
endlocal
exit /b 0
