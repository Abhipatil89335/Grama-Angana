#!/usr/bin/env pwsh
<#
.SYNOPSIS
    Grama-Angana Project Build Script (PowerShell)
.DESCRIPTION
    Builds the Android app and generates debug APK
.EXAMPLE
    .\BUILD.ps1
#>

Write-Host ""
Write-Host "========================================"
Write-Host "  Grama-Angana Project Setup & Build" -ForegroundColor Green
Write-Host "========================================"
Write-Host ""

# Check if JAVA_HOME is set
if (-not $env:JAVA_HOME) {
    Write-Host "ERROR: JAVA_HOME is not set!" -ForegroundColor Red
    Write-Host ""
    Write-Host "Please install JDK 17 from:" -ForegroundColor Yellow
    Write-Host "  https://adoptium.net/"
    Write-Host "  OR"
    Write-Host "  https://www.oracle.com/java/technologies/downloads/"
    Write-Host ""
    Write-Host "Then add JAVA_HOME to your environment variables:" -ForegroundColor Yellow
    Write-Host "  JAVA_HOME = C:\Program Files\Eclipse Adoptium\jdk-17.x"
    Write-Host ""
    Write-Host "After installation, run this script again." -ForegroundColor Cyan
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host "[✓] JAVA_HOME found: $env:JAVA_HOME" -ForegroundColor Green
Write-Host ""

# Verify Java
try {
    $javaVersion = & java -version 2>&1 | Select-Object -First 1
    Write-Host "[✓] Java verified: $javaVersion" -ForegroundColor Green
} catch {
    Write-Host "[✗] Java command failed!" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Check if gradlew exists
if (-not (Test-Path "gradlew.bat")) {
    Write-Host "[✗] gradlew.bat not found!" -ForegroundColor Red
    Write-Host "Make sure you're in the project root directory." -ForegroundColor Yellow
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host "[✓] gradlew.bat found" -ForegroundColor Green
Write-Host ""

# Clean build
Write-Host "Cleaning previous builds..." -ForegroundColor Cyan
& .\gradlew.bat clean
if ($LASTEXITCODE -ne 0) {
    Write-Host "[✗] Clean failed!" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "Building APK..." -ForegroundColor Cyan
& .\gradlew.bat assembleDebug
if ($LASTEXITCODE -ne 0) {
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Red
    Write-Host "BUILD FAILED!" -ForegroundColor Red
    Write-Host "========================================" -ForegroundColor Red
    Write-Host ""
    Write-Host "Check the errors above. Common issues:" -ForegroundColor Yellow
    Write-Host "  - Java not installed properly"
    Write-Host "  - SDK not installed"
    Write-Host "  - Gradle cache corrupted"
    Write-Host ""
    Read-Host "Press Enter to exit"
    exit 1
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Green
Write-Host "SUCCESS! APK Generated" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

$apkPath = "app\build\outputs\apk\debug\app-debug.apk"
if (Test-Path $apkPath) {
    $apkSize = (Get-Item $apkPath).Length / 1MB
    Write-Host "APK Location:" -ForegroundColor Cyan
    Write-Host "  $apkPath" -ForegroundColor White
    Write-Host "  Size: $([math]::Round($apkSize, 2)) MB" -ForegroundColor Gray
    Write-Host ""
} else {
    Write-Host "WARNING: APK not found at expected location" -ForegroundColor Yellow
}

Write-Host "Next steps:" -ForegroundColor Cyan
Write-Host "  1. Connect Android device via USB"
Write-Host "  2. Enable USB Debugging on your device"
Write-Host "  3. Run: adb install $apkPath"
Write-Host ""
Write-Host "Or use Android Studio to deploy:" -ForegroundColor Cyan
Write-Host "  - Open the project in Android Studio"
Write-Host "  - Select your device from the device list"
Write-Host "  - Click Run (green play button)"
Write-Host ""

Read-Host "Press Enter to exit"

