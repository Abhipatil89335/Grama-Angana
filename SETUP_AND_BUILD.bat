@echo off
REM ============================================
REM Grama-Angana Project Setup & Build Script
REM ============================================
REM This script will build the Android app and generate an APK

echo.
echo ========================================
echo  Grama-Angana Project Setup & Build
echo ========================================
echo.

REM Check if JAVA_HOME is set
if "%JAVA_HOME%"=="" (
    echo ERROR: JAVA_HOME is not set!
    echo.
    echo Please install JDK 17 from:
    echo   https://adoptium.net/
    echo   OR
    echo   https://www.oracle.com/java/technologies/downloads/
    echo.
    echo Then add JAVA_HOME to your environment variables:
    echo   JAVA_HOME = C:\Program Files\Eclipse Adoptium\jdk-17.x
    echo.
    echo After installation, run this script again.
    pause
    exit /b 1
)

echo [✓] JAVA_HOME found: %JAVA_HOME%
echo.

REM Check if gradlew exists
if not exist gradlew.bat (
    echo ERROR: gradlew.bat not found!
    echo Make sure you're in the project root directory.
    pause
    exit /b 1
)

echo [✓] gradlew.bat found
echo.

REM Clean build
echo Cleaning previous builds...
call gradlew.bat clean
if errorlevel 1 goto error

echo.
echo Building APK...
REM Build debug APK
call gradlew.bat assembleDebug
if errorlevel 1 goto error

echo.
echo ========================================
echo SUCCESS! APK Generated
echo ========================================
echo.
echo APK Location:
echo   app\build\outputs\apk\debug\app-debug.apk
echo.
echo Next steps:
echo   1. Connect Android device via USB
echo   2. Enable USB Debugging on your device
echo   3. Run: adb install app\build\outputs\apk\debug\app-debug.apk
echo.
echo Or use Android Studio to deploy:
echo   - Open the project in Android Studio
echo   - Select your device from the device list
echo   - Click Run (green play button)
echo.
pause
exit /b 0

:error
echo.
echo ========================================
echo BUILD FAILED!
echo ========================================
echo.
echo Check the errors above. Common issues:
echo   - Java not installed properly
echo   - SDK not installed
echo   - Gradle cache corrupted
echo.
echo Try running:
echo   gradlew.bat clean
echo   gradlew.bat assembleDebug
echo.
pause
exit /b 1

