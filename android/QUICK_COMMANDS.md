# 🚀 GRAMA-YATRI: QUICK RUN COMMANDS

Copy and paste these commands into PowerShell or Command Prompt.

---

## INSTANT START (3 commands - 10 minutes)

Open **PowerShell** and run these one by one:

### Command 1: Navigate & Build
```powershell
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"; .\gradlew.bat installDebug
```

### Command 2: Launch App
```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity
```

### Command 3: Watch Logs
```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat | Select-String "GramaYatri"
```

**That's it!** App is now running. Press `Ctrl+C` to stop logs.

---

## IF EMULATOR NOT RUNNING (Add this first)

```powershell
Start-Process -NoNewWindow -FilePath "$env:ANDROID_HOME\emulator\emulator.exe" -ArgumentList "-avd", "Pixel_4_API_34", "-no-audio"
Start-Sleep -Seconds 60
```

Then run the 3 commands above.

---

## ALL-IN-ONE SCRIPT (Copy entire block)

```powershell
# Start emulator
Write-Host "Starting emulator..." -ForegroundColor Cyan
Start-Process -NoNewWindow -FilePath "$env:ANDROID_HOME\emulator\emulator.exe" -ArgumentList "-avd", "Pixel_4_API_34", "-no-audio"
Start-Sleep -Seconds 60

# Build and install
Write-Host "Building project..." -ForegroundColor Cyan
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
.\gradlew.bat installDebug

# Launch
Write-Host "Launching app..." -ForegroundColor Cyan
Start-Sleep -Seconds 2
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity

# Show logs
Write-Host "Showing logs (Ctrl+C to stop)..." -ForegroundColor Green
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat | Select-String "GramaYatri"
```

---

## COMMON TASKS

### Build Only
```powershell
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
.\gradlew.bat build
```

### Install Only
```powershell
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
.\gradlew.bat installDebug
```

### Uninstall App
```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" uninstall com.grama.yatri
```

### See All Logs
```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat
```

### See Error Logs Only
```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat | Select-String "E/"
```

### Check Connected Devices
```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" devices
```

### Start Emulator Manually
```powershell
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd Pixel_4_API_34 -no-audio
```

### Clean Build
```powershell
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
.\gradlew.bat clean build
```

### Build Release APK
```powershell
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
.\gradlew.bat assembleRelease
```

---

## BATCH/CMD VERSIONS (For Command Prompt)

### Quick Start (cmd.exe)
```cmd
cd c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android
gradlew.bat installDebug
```

### Launch (cmd.exe)
```cmd
"%ANDROID_HOME%\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity
```

### Logs (cmd.exe)
```cmd
"%ANDROID_HOME%\platform-tools\adb.exe" logcat | findstr "GramaYatri"
```

---

## AUTOMATED SCRIPTS (Copy & Run)

### Option A: PowerShell Script
```powershell
pwsh "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android\grama-yatri.ps1"
```

### Option B: Batch Script
```cmd
c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android\grama-yatri.bat
```

---

## STEP-BY-STEP BEGINNER GUIDE

### Step 1: Check Setup
```powershell
java -version
gradle -v
echo $env:ANDROID_HOME
Test-Path "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android\app\google-services.json"
```

### Step 2: Start Emulator
```powershell
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd Pixel_4_API_34 -no-audio
# Wait 60 seconds for it to boot
```

### Step 3: Verify Device
```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" devices
# Should show: emulator-5554    device
```

### Step 4: Build Project
```powershell
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
.\gradlew.bat installDebug
# Wait for BUILD SUCCESSFUL
```

### Step 5: Run App
```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity
```

### Step 6: Monitor
```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat
```

---

## TROUBLESHOOTING COMMANDS

### If App Crashes
```powershell
# See crash log
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat | Select-String "FATAL\|Exception\|Error"
```

### If Build Fails
```powershell
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
.\gradlew.bat clean
.\gradlew.bat build --refresh-dependencies
```

### If Emulator Won't Start
```powershell
# Kill all emulator processes
Get-Process emulator* | Stop-Process -Force
# Then start fresh
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd Pixel_4_API_34 -no-audio
```

### If APK Installation Fails
```powershell
# Uninstall first
& "$env:ANDROID_HOME\platform-tools\adb.exe" uninstall com.grama.yatri
# Then reinstall
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
.\gradlew.bat installDebug
```

### If Firebase Connection Error
```powershell
# Check internet
ping google.com

# Verify google-services.json
Test-Path "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android\app\google-services.json"
```

---

## 📊 QUICK REFERENCE TABLE

| Task | Command |
|------|---------|
| **Quick Start** | `cd c:\...\android; .\gradlew.bat installDebug` |
| **Launch** | `adb shell am start -n com.grama.yatri/.MainActivity` |
| **Logs** | `adb logcat \| Select-String "GramaYatri"` |
| **Build** | `.\gradlew.bat build` |
| **Install** | `.\gradlew.bat installDebug` |
| **Uninstall** | `adb uninstall com.grama.yatri` |
| **Clean** | `.\gradlew.bat clean` |
| **Devices** | `adb devices` |
| **Emulator** | `emulator -avd Pixel_4_API_34 -no-audio` |
| **Release APK** | `.\gradlew.bat assembleRelease` |

---

## 🎯 RECOMMENDED WORKFLOW

### First Time (20 minutes)
```powershell
# 1. Start emulator
& "$env:ANDROID_HOME\emulator\emulator.exe" -avd Pixel_4_API_34 -no-audio
Start-Sleep -Seconds 60

# 2. Build and install
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
.\gradlew.bat installDebug

# 3. Launch
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity

# 4. Monitor
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat
```

### Subsequent Runs (3 minutes)
```powershell
cd "c:\Users\busha\OneDrive\Desktop\Grama_Yatra\android"
.\gradlew.bat installDebug
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity
& "$env:ANDROID_HOME\platform-tools\adb.exe" logcat
```

### Just Run (if everything already running)
```powershell
& "$env:ANDROID_HOME\platform-tools\adb.exe" shell am start -n com.grama.yatri/.MainActivity
```

---

## 📝 NOTES

- Replace `c:\Users\busha\OneDrive\Desktop\Grama_Yatra` with actual path if different
- `adb` = `$env:ANDROID_HOME\platform-tools\adb.exe`
- Press `Ctrl+C` to stop logcat
- First build takes 5-10 minutes, subsequent builds 1-2 minutes
- Ensure emulator is running before building
- Ensure `google-services.json` is in `app/` folder

---

**Choose the option that works best for you and run!**
