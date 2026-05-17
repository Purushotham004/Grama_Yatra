# 🚀 Grama-Yatri Android App - Terminal Execution Guide

## COMPLETE TERMINAL COMMANDS (Copy & Paste Ready)

---

## PART 1: PREREQUISITES CHECK

### Check Java Installation
```bash
java -version
# Expected output: openjdk version "11.0.x" or higher
```

### Check Android SDK
```bash
# On Windows (PowerShell)
echo $env:ANDROID_HOME

# Should output: C:\Users\[username]\AppData\Local\Android\sdk
# If empty, set it:
$env:ANDROID_HOME = "C:\Users\busha\AppData\Local\Android\sdk"
```

### Check Gradle
```bash
gradle -v
# Expected: Gradle 8.1+
```

---

## PART 2: SETUP ANDROID SDK & EMULATOR

### List Available SDK Versions
```bash
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" --list
```

### Install Required SDK
```bash
# Install API 34 (latest)
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" "platforms;android-34" "build-tools;34.0.0"

# Install system image for emulator
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" "system-images;android-34;default;x86_64"

# Install platform tools
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\sdkmanager.bat" "platform-tools"
```

### Create Virtual Device (Emulator)
```bash
# List existing devices
& "$env:ANDROID_HOME\emulator\emulator.exe" -list-avds

# Create new device (if needed)
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\avdmanager.bat" create avd -n "Pixel_4_API_34" -k "system-images;android-34;default;x86_64" --device "Pixel 4"
```

### Launch Emulator
```bash
# Start emulator in background
Start-Process -NoNewWindow -FilePath "$env:ANDROID_HOME\emulator\emulator.exe" -ArgumentList "-avd", "Pixel_4_API_34", "-no-audio"

# Wait for emulator to boot (takes 30-60 seconds)
# Check status:
& "$env:ANDROID_HOME\platform-tools\adb.exe" devices
# Should show: device (not offline)
```

---

## PART 3: PROJECT SETUP

### Navigate to Project
```bash
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
```

### Verify Project Structure
```bash
# List main directories
ls -la

# Expected:
# - app/
# - build.gradle
# - settings.gradle
# - README_LOWDATA.md
# - EXECUTION_STEPS.md
```

### Download google-services.json
```bash
# Manual step (cannot automate)
# 1. Go to: https://console.firebase.google.com/
# 2. Select project: grama-yatri
# 3. Settings → Project Settings → General
# 4. Download "google-services.json"
# 5. Place file here:
#    c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android\app\google-services.json

# Verify file exists:
Test-Path "app\google-services.json"
# Should output: True
```

---

## PART 4: BUILD PROJECT

### Clean Build (First Time)
```bash
# Windows PowerShell
./gradlew.bat clean
```

### Download Dependencies
```bash
# This may take 5-10 minutes first time
./gradlew.bat build
```

### Build Debug APK
```bash
./gradlew.bat assembleDebug
```

### Expected Output
```
✓ BUILD SUCCESSFUL in XXXms
```

### Locate Built APK
```bash
# APK location after successful build:
ls "app\build\outputs\apk\debug\app-debug.apk"

# Should show file (several MB)
```

---

## PART 5: INSTALL & RUN ON EMULATOR

### Check Connected Devices
```bash
& "$env:ANDROID_HOME\platform-tools\adb.exe" devices
# Expected output:
# List of attached devices
# emulator-5554          device
```

### Wait for Emulator to Boot
```bash
# Check if boot is complete
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell getprop sys.boot_completed
# Should output: 1 (means ready)

# If not ready, wait and retry
Start-Sleep -Seconds 10
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell getprop sys.boot_completed
```

### Install APK on Emulator
```bash
./gradlew.bat installDebug
# Or manually:
& "$env:ANDROID_HOME\platform-tools\adb.exe" install -r "app\build\outputs\apk\debug\app-debug.apk"
```

### Expected Output
```
Success (APK installed)
```

### Launch App
```bash
# Method 1: Via adb
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity

# Method 2: Via Gradle
./gradlew.bat run

# Expected: App appears on emulator screen
```

---

## PART 6: REAL-TIME DEBUGGING

### View App Logs
```bash
# Show all logs
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat

# Show only app logs (filter by tag)
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat | Select-String "GramaYatri"

# Show error logs only
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat | Select-String "E/"

# Save logs to file
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat > logs.txt
```

### Test with Physical Device

#### Connect Phone via USB
```bash
# Enable Developer Mode on Android phone:
# Settings → About → Tap "Build Number" 7 times → Developer options enabled

# Enable USB Debugging:
# Settings → Developer options → USB Debugging → ON

# Connect via USB and verify:
& "$env:ANDROID_HOME\platform-tools\adb.exe" devices
# Should show: YOUR_DEVICE_ID    device
```

#### Install on Physical Device
```bash
./gradlew.bat installDebug
# App installs on physical phone instead of emulator
```

---

## PART 7: FIREBASE OPERATIONS

### Query Firebase Data (Command Line)
```bash
# Install Firebase CLI
npm install -g firebase-tools

# Login to Firebase
firebase login

# Navigate to project root
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra"

# Connect to Firebase project
firebase use grama-yatri

# View database rules
firebase database:get "/" --pretty

# View specific route data
firebase database:get "routes/demo-route" --pretty

# Write test data
firebase database:set "routes/demo-route" '{
  "id": "demo-route",
  "name": "Village A to City",
  "stops": [...]
}'
```

### Monitor Real-Time Database
```bash
# Watch for changes
firebase database:get "routes/demo-route" --pretty --watch

# Watch pings in real-time
firebase database:get "pings/demo-route" --pretty --watch
```

---

## PART 8: BUILD RELEASE APK (For Distribution)

### Build Release APK
```bash
# Create signing key (one-time)
keytool -genkey -v -keystore gramaytari.keystore -alias release-key -keyalg RSA -keysize 2048 -validity 10000

# Build release APK
./gradlew.bat assembleRelease
```

### Locate Release APK
```bash
ls "app\build\outputs\apk\release\app-release.apk"

# File ready for Play Store upload or direct distribution
```

### Install Release APK
```bash
& "$env:ANDROID_HOME\platform-tools\adb.exe" install -r "app\build\outputs\apk\release\app-release.apk"
```

---

## PART 9: UNIT TESTS

### Run All Tests
```bash
./gradlew.bat test
```

### Run Specific Test
```bash
./gradlew.bat test --tests "com.grama.yatri.*"
```

### Run Instrumented Tests (on device/emulator)
```bash
./gradlew.bat connectedAndroidTest
```

---

## PART 10: CLEANUP & RESET

### Clean Build Directory
```bash
./gradlew.bat clean
```

### Clear App Cache on Device
```bash
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell pm clear com.grama.yatri
```

### Uninstall App from Device
```bash
& "$env:ANDROID_HOME\platform-tools\adb.exe" uninstall com.grama.yatri
```

### Reset Emulator
```bash
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd Pixel_4_API_34 -wipe-data

# Or delete and recreate:
& "$env:ANDROID_HOME\cmdline-tools\latest\bin\avdmanager.bat" delete avd -n "Pixel_4_API_34"
```

---

## PART 11: QUICK START SCRIPT (All-in-One)

### Save as: `run.ps1`
```powershell
# Quick start script for Grama-Yatri Android development

# 1. Navigate to project
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"

# 2. Check prerequisites
Write-Host "Checking prerequisites..." -ForegroundColor Cyan
java -version
gradle -v

# 3. Start emulator
Write-Host "Starting emulator..." -ForegroundColor Cyan
Start-Process -NoNewWindow -FilePath "$env:ANDROID_HOME\emulator\emulator.exe" -ArgumentList "-avd", "Pixel_4_API_34", "-no-audio"
Start-Sleep -Seconds 30

# 4. Wait for boot
Write-Host "Waiting for emulator boot..." -ForegroundColor Cyan
do {
    $bootStatus = & "$env:ANDROID_HOME\platform-tools\adb.exe" shell getprop sys.boot_completed
    if ($bootStatus -eq "1") {
        Write-Host "Emulator ready!" -ForegroundColor Green
        break
    }
    Start-Sleep -Seconds 5
} while ($true)

# 5. Build and run
Write-Host "Building project..." -ForegroundColor Cyan
./gradlew.bat installDebug

# 6. Launch app
Write-Host "Launching app..." -ForegroundColor Cyan
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity

Write-Host "✓ App launched! View logs with: adb logcat" -ForegroundColor Green
```

### Run the Script
```bash
PowerShell -ExecutionPolicy Bypass -File "run.ps1"
```

---

## PART 12: CONTINUOUS DEVELOPMENT

### Watch Mode (Auto-rebuild on file change)
```bash
# Open in Android Studio
# OR use gradle watch:
./gradlew.bat build --continuous

# Any file change triggers rebuild
```

### Live Reload (Hot Reload)
```bash
# Android Studio handles this automatically
# Just save file (Ctrl+S) and changes appear in running app
```

### Remote Debugging
```bash
# Connect to running app via debugger
./gradlew.bat installDebug
# In Android Studio: Run → Debug (instead of Run)

# Breakpoints work, step through code, inspect variables
```

---

## PART 13: PERFORMANCE MONITORING

### Check Network Usage
```bash
# Enable Android Network Profiler
# Android Studio → Profiler → Network

# Or via command line:
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell "cat /proc/net/dev"
```

### Monitor Battery Usage
```bash
# Android Studio → Profiler → Energy
```

### Check Memory Usage
```bash
# Android Studio → Profiler → Memory
```

---

## PART 14: COMMON ISSUES & FIXES

### Issue: Gradle Sync Fails
```bash
# Solution 1: Clear cache
./gradlew.bat clean

# Solution 2: Invalidate caches
# Android Studio → File → Invalidate Caches → Restart

# Solution 3: Rebuild
./gradlew.bat build --refresh-dependencies
```

### Issue: Emulator Won't Start
```bash
# Kill all emulator processes
Get-Process emulator* | Stop-Process -Force

# Restart
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd Pixel_4_API_34
```

### Issue: APK Installation Fails
```bash
# Uninstall old version first
& "$env:ANDROID_HOME\platform-tools\adb.exe" uninstall com.grama.yatri

# Then reinstall
./gradlew.bat installDebug
```

### Issue: Firebase Connection Error
```bash
# Check internet connection
ping google.com

# Verify google-services.json exists
Test-Path "app\google-services.json"

# Check Firebase console for project status
# https://console.firebase.google.com/
```

### Issue: App Crashes
```bash
# View crash logs
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat | Select-String "FATAL"

# Get full stack trace
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat > crash.log

# Open in Android Studio → Analyze → Analyze Stack Trace
```

---

## PART 15: FULL WORKFLOW (Step-by-Step)

```bash
# ========== FIRST TIME SETUP ==========

# 1. Prerequisites
java -version
gradle -v
echo $env:ANDROID_HOME

# 2. Navigate
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"

# 3. Setup Firebase (manual in browser)
# Go to console.firebase.google.com
# Download google-services.json
# Place in app/ folder

# 4. Start emulator
Start-Process -NoNewWindow -FilePath "$env:ANDROID_HOME\emulator\emulator.exe" -ArgumentList "-avd", "Pixel_4_API_34", "-no-audio"
Start-Sleep -Seconds 60

# 5. Build
./gradlew.bat clean build

# 6. Install
./gradlew.bat installDebug

# 7. Run
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity

# 8. Monitor logs
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat | Select-String "GramaYatri"

# ========== SUBSEQUENT RUNS ==========

# Just 3 commands:
./gradlew.bat installDebug
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat
```

---

## QUICK REFERENCE

| Task | Command |
|------|---------|
| Build | `./gradlew.bat build` |
| Install | `./gradlew.bat installDebug` |
| Run | `adb shell am start -n com.grama.yatri/.MainActivity` |
| Logs | `adb logcat` |
| Clean | `./gradlew.bat clean` |
| Test | `./gradlew.bat test` |
| Release APK | `./gradlew.bat assembleRelease` |
| Uninstall | `adb uninstall com.grama.yatri` |
| Devices | `adb devices` |
| Device Info | `adb shell getprop ro.build.version.release` |

---

## 🎯 QUICKEST PATH (10 minutes)

```bash
# Assume emulator already running and google-services.json in place

# Step 1: Build (2 min)
cd c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android
./gradlew.bat installDebug

# Step 2: Run (1 min)
adb shell am start -n com.grama.yatri/.MainActivity

# Step 3: Watch logs (ongoing)
adb logcat | findstr "GramaYatri"

# ✓ App is now running!
```

---

**Copy these commands into PowerShell and execute line by line or in sequence.**

**Expected total time: 30 minutes (first time), 5 minutes (subsequent runs)**
