@echo off
REM Grama-Yatri Android App - Quick Start Script (Batch)
REM Save as: grama-yatri.bat
REM Run: grama-yatri.bat

setlocal enabledelayedexpansion

echo.
echo ════════════════════════════════════════════════════════════════
echo          🌱 Grama-Yatri Android App - Quick Setup 🌱
echo ════════════════════════════════════════════════════════════════
echo.

REM Configuration
set PROJECT_PATH=c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android
set ADB_PATH=%ANDROID_HOME%\platform-tools\adb.exe
set EMULATOR_PATH=%ANDROID_HOME%\emulator\emulator.exe
set EMULATOR_NAME=Pixel_4_API_34
set APP_PACKAGE=com.grama.yatri

echo 📍 Project: %PROJECT_PATH%
echo 📱 Emulator: %EMULATOR_NAME%
echo 🎯 App: %APP_PACKAGE%
echo.

REM ========== CHECK PREREQUISITES ==========
echo 1️⃣  Checking Prerequisites...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

REM Check Java
java -version >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    for /f "tokens=*" %%i in ('java -version 2^>^&1 ^| findstr /I "version"') do (
        echo ✓ Java: %%i
    )
) else (
    echo ✗ Java not found. Install Java 11+
    exit /b 1
)

REM Check Gradle
gradle -v >nul 2>&1
if %ERRORLEVEL% EQU 0 (
    echo ✓ Gradle: Found
) else (
    echo ✗ Gradle not found. Install Gradle 8.1+
    exit /b 1
)

REM Check Android Home
if not "%ANDROID_HOME%"=="" (
    echo ✓ Android Home: %ANDROID_HOME%
) else (
    echo ✗ ANDROID_HOME not set
    exit /b 1
)

REM Check project
if exist "%PROJECT_PATH%\build.gradle" (
    echo ✓ Project: Found
) else (
    echo ✗ Project not found at %PROJECT_PATH%
    exit /b 1
)

REM Check Firebase config
if exist "%PROJECT_PATH%\app\google-services.json" (
    echo ✓ Firebase: google-services.json found
) else (
    echo ⚠ Firebase: google-services.json NOT FOUND
    echo   Download from: https://console.firebase.google.com/
    echo   Place in: %PROJECT_PATH%\app\google-services.json
    set /p CONTINUE="Continue anyway? (y/n): "
    if /i not "!CONTINUE!"=="y" exit /b 0
)

REM ========== NAVIGATE TO PROJECT ==========
cd /d %PROJECT_PATH%
echo ✓ Navigated to: %cd%
echo.

REM ========== START EMULATOR ==========
echo 2️⃣  Starting Emulator...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

"%ADB_PATH%" devices | find "emulator" >nul
if %ERRORLEVEL% EQU 0 (
    echo ✓ Emulator already running
) else (
    echo Starting emulator: %EMULATOR_NAME%...
    start "" "%EMULATOR_PATH%" -avd %EMULATOR_NAME% -no-audio
    
    echo ⏳ Waiting for emulator to boot (60 seconds)...
    timeout /t 60 /nobreak
    echo ✓ Emulator boot completed
)

echo.

REM ========== VERIFY DEVICE CONNECTION ==========
echo 3️⃣  Verifying Device Connection...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

"%ADB_PATH%" devices | find "device" >nul
if %ERRORLEVEL% EQU 0 (
    echo ✓ Device(s) connected:
    "%ADB_PATH%" devices
) else (
    echo ✗ No devices found
    exit /b 1
)

echo.

REM ========== BUILD PROJECT ==========
echo 4️⃣  Building Project...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

echo This may take 2-5 minutes first time...
call gradlew.bat installDebug

if %ERRORLEVEL% EQU 0 (
    echo ✓ Build successful
    echo ✓ APK installed on device
) else (
    echo ✗ Build failed
    exit /b 1
)

echo.

REM ========== LAUNCH APP ==========
echo 5️⃣  Launching App...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

timeout /t 2 /nobreak
"%ADB_PATH%" shell am start -n %APP_PACKAGE%/.MainActivity

if %ERRORLEVEL% EQU 0 (
    echo ✓ App launched successfully!
) else (
    echo ⚠ Launch command sent (check device)
)

echo.

REM ========== SHOW LOGS ==========
echo 6️⃣  Showing Live Logs...
echo ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
echo Press Ctrl+C to stop
echo.

"%ADB_PATH%" logcat | findstr /C:"GramaYatri" /C:"Firebase" /C:"ETA" /C:"Ping"

echo.
echo ═══════════════════════════════════════════════════════════════
echo ✅ Setup Complete!
echo ═══════════════════════════════════════════════════════════════

endlocal
