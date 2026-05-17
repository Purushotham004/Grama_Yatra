#!/usr/bin/env pwsh

# Grama-Yatri Android App - Quick Start Script
# Save as: grama-yatri.ps1
# Run: pwsh .\grama-yatri.ps1

Write-Host "
╔════════════════════════════════════════════════════════════════╗
║         🌱 Grama-Yatri Android App - Quick Setup 🌱           ║
╚════════════════════════════════════════════════════════════════╝
" -ForegroundColor Cyan

# Configuration
$PROJECT_PATH = "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
$ANDROID_HOME = $env:ANDROID_HOME
$EMULATOR_NAME = "Pixel_4_API_34"
$APP_PACKAGE = "com.grama.yatri"
$APP_ACTIVITY = "$APP_PACKAGE/.MainActivity"

Write-Host "📍 Project: $PROJECT_PATH" -ForegroundColor Yellow
Write-Host "📱 Emulator: $EMULATOR_NAME" -ForegroundColor Yellow
Write-Host "🎯 App: $APP_PACKAGE" -ForegroundColor Yellow
Write-Host ""

# Check prerequisites
Write-Host "1️⃣  Checking Prerequisites..." -ForegroundColor Cyan
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Gray

# Check Java
try {
    $javaVersion = java -version 2>&1 | Select-Object -First 1
    if ($javaVersion -match "11|17|21") {
        Write-Host "✓ Java: $javaVersion" -ForegroundColor Green
    } else {
        Write-Host "⚠ Java: Check version (need 11+)" -ForegroundColor Yellow
    }
} catch {
    Write-Host "✗ Java not found. Install Java 11+" -ForegroundColor Red
    exit 1
}

# Check Gradle
try {
    $gradleVersion = gradle -v 2>&1 | Select-Object -First 1
    Write-Host "✓ Gradle: $gradleVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Gradle not found. Install Gradle 8.1+" -ForegroundColor Red
    exit 1
}

# Check Android Home
if ($ANDROID_HOME) {
    Write-Host "✓ Android Home: $ANDROID_HOME" -ForegroundColor Green
} else {
    Write-Host "✗ ANDROID_HOME not set" -ForegroundColor Red
    exit 1
}

# Check project
if (Test-Path "$PROJECT_PATH\build.gradle") {
    Write-Host "✓ Project: Found" -ForegroundColor Green
} else {
    Write-Host "✗ Project not found at $PROJECT_PATH" -ForegroundColor Red
    exit 1
}

# Check google-services.json
Write-Host ""
if (Test-Path "$PROJECT_PATH\app\google-services.json") {
    Write-Host "✓ Firebase: google-services.json found" -ForegroundColor Green
} else {
    Write-Host "⚠ Firebase: google-services.json NOT FOUND" -ForegroundColor Yellow
    Write-Host "   Download from: https://console.firebase.google.com/" -ForegroundColor Yellow
    Write-Host "   Place in: $PROJECT_PATH\app\google-services.json" -ForegroundColor Yellow
    $response = Read-Host "Continue anyway? (y/n)"
    if ($response -ne "y") { exit 0 }
}

# Navigate to project
cd $PROJECT_PATH
Write-Host "✓ Navigated to: $(Get-Location)" -ForegroundColor Green

# Start Emulator
Write-Host ""
Write-Host "2️⃣  Starting Emulator..." -ForegroundColor Cyan
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Gray

$adbPath = "$ANDROID_HOME\platform-tools\adb.exe"
$emulatorPath = "$ANDROID_HOME\emulator\emulator.exe"

# Check if emulator already running
$runningDevices = & $adbPath devices | Select-Object -Skip 1
if ($runningDevices -like "*emulator*device*") {
    Write-Host "✓ Emulator already running" -ForegroundColor Green
} else {
    Write-Host "Starting emulator: $EMULATOR_NAME..." -ForegroundColor Yellow
    Start-Process -NoNewWindow -FilePath $emulatorPath -ArgumentList "-avd", "$EMULATOR_NAME", "-no-audio", "-verbose"
    
    # Wait for boot
    Write-Host "⏳ Waiting for emulator to boot (60 seconds)..." -ForegroundColor Yellow
    $bootReady = $false
    for ($i = 0; $i -lt 60; $i++) {
        Start-Sleep -Seconds 1
        try {
            $bootStatus = & $adbPath shell getprop sys.boot_completed 2>$null
            if ($bootStatus -eq "1") {
                $bootReady = $true
                Write-Host "✓ Emulator booted successfully" -ForegroundColor Green
                break
            }
        } catch {
            # Still booting
        }
        Write-Host -NoNewline "."
    }
    
    if (-not $bootReady) {
        Write-Host "⚠ Emulator boot timeout. Continuing anyway..." -ForegroundColor Yellow
    }
}

# Verify device connection
Write-Host ""
Write-Host "3️⃣  Verifying Device Connection..." -ForegroundColor Cyan
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Gray

$devices = & $adbPath devices
if ($devices -like "*device*") {
    Write-Host "✓ Device(s) found:" -ForegroundColor Green
    Write-Host ($devices | Select-Object -Skip 1) -ForegroundColor Green
} else {
    Write-Host "✗ No devices found" -ForegroundColor Red
    Write-Host "   Start emulator manually or connect physical device" -ForegroundColor Yellow
    exit 1
}

# Build project
Write-Host ""
Write-Host "4️⃣  Building Project..." -ForegroundColor Cyan
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Gray

Write-Host "This may take 2-5 minutes first time..." -ForegroundColor Yellow
$buildOutput = & .\gradlew.bat installDebug 2>&1

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ Build successful" -ForegroundColor Green
    Write-Host "✓ APK installed on device" -ForegroundColor Green
} else {
    Write-Host "✗ Build failed" -ForegroundColor Red
    Write-Host $buildOutput
    exit 1
}

# Launch app
Write-Host ""
Write-Host "5️⃣  Launching App..." -ForegroundColor Cyan
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Gray

Start-Sleep -Seconds 2
& $adbPath shell am start -n "$APP_ACTIVITY"

if ($LASTEXITCODE -eq 0) {
    Write-Host "✓ App launched successfully!" -ForegroundColor Green
} else {
    Write-Host "⚠ Launch command sent (check device)" -ForegroundColor Yellow
}

# Show logs
Write-Host ""
Write-Host "6️⃣  Showing Live Logs..." -ForegroundColor Cyan
Write-Host "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━" -ForegroundColor Gray
Write-Host "Press Ctrl+C to stop" -ForegroundColor Yellow
Write-Host ""

# Show app logs only
& $adbPath logcat | Select-String -Pattern "GramaYatri|Firebase|ETA|Ping|Error|Exception" -ErrorAction SilentlyContinue

Write-Host ""
Write-Host "═══════════════════════════════════════════════════════════════" -ForegroundColor Cyan
Write-Host "✅ Setup Complete!" -ForegroundColor Green
Write-Host "═══════════════════════════════════════════════════════════════" -ForegroundColor Cyan
