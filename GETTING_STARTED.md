# 🚀 Grama-Angana - Getting Started Guide

**Your complete guide to building and running the app**

---

## 📋 What You Need

Your project is **ready to build**! You just need to install some tools:

1. ✅ **Project Code** - Already in your folder
2. ✅ **Firebase Config** - Already set up (google-services.json)
3. ✅ **Build Files** - Gradle wrapper exists (gradlew.bat)
4. ❌ **JDK 17** - You need to install this
5. ❌ **Android SDK** - You need to install this (via Android Studio)

---

## 🔧 Installation Steps (5-10 minutes)

### Step 1: Install JDK 17 (Required)

**Option A: Adoptium (Recommended - Free)**
1. Go to: https://adoptium.net/
2. Download JDK 17 (LTS)
3. Run the installer (choose default options)
4. Restart your computer

**Option B: Oracle JDK**
1. Go to: https://www.oracle.com/java/technologies/downloads/
2. Download JDK 17 for Windows
3. Run the installer
4. Restart your computer

**Verify Installation:**
```powershell
# Open PowerShell and run:
java -version

# Should show: openjdk version "17.0.x" or similar
```

---

### Step 2: Install Android Studio (Required for SDK & Emulator)

1. Go to: https://developer.android.com/studio
2. Download Android Studio (Full version)
3. Run the installer
4. During installation:
   - ✅ Choose "Standard" installation
   - ✅ Accept all defaults
   - ✅ Android SDK will auto-install
5. Open Android Studio after installation completes

---

### Step 3: Create Android Virtual Device (Emulator) - OPTIONAL

*Skip this if you have a physical Android phone*

In Android Studio:
1. Click menu: **Tools** → **Device Manager**
2. Click **Create Device**
3. Choose a phone (e.g., "Pixel 5")
4. Download API 35 when prompted
5. Create and test the emulator

**OR use your physical Android phone:**
- Enable USB Debugging in Settings → Developer Options
- Connect via USB cable

---

## ▶️ Build & Run the App

### Method 1: Using the Build Script (Easiest)

1. **Open PowerShell** in the project folder
   - Right-click the folder → "Open PowerShell here"

2. **Run the setup script:**
   ```powershell
   .\SETUP_AND_BUILD.bat
   ```

3. **Wait for build to complete** (takes 2-5 minutes first time)

4. **Check for APK:**
   - Look for: `app\build\outputs\apk\debug\app-debug.apk` ✅

---

### Method 2: Using Android Studio (Recommended)

1. **Open Android Studio**

2. **Open Project:**
   - File → Open
   - Navigate to: `D:\Mindmatrix(Project)\Grama-Angana-main\Grama-Angana-main`
   - Click Open

3. **Wait for Gradle sync** (first time takes 2-3 minutes)

4. **Select Device:**
   - Click device selector (top toolbar)
   - Choose your emulator or physical device
   - Click "Launch emulator" if needed

5. **Click Green Play Button** to run ▶️

6. **App will install and launch automatically** 🎉

---

### Method 3: Manual Gradle Build

```powershell
# Open PowerShell in project folder

# Clean build
.\gradlew.bat clean

# Build debug APK
.\gradlew.bat assembleDebug

# Wait for completion (2-5 minutes)

# Install on device (if connected)
adb install app\build\outputs\apk\debug\app-debug.apk
```

---

## ✅ Once Built - What You Get

**APK File:**
- Location: `app\build\outputs\apk\debug\app-debug.apk`
- Size: ~15-25 MB
- Can be shared with others

**Install on Device:**
```powershell
# If Android device connected via USB:
adb install app\build\outputs\apk\debug\app-debug.apk

# Or drag & drop the APK file onto the emulator window
```

---

## 🎮 Testing the App

### What to Test:

1. **📅 Calendar Tab**
   - See free/booked slots
   - Click a date to see status
   - Try to book an available slot

2. **🔨 Maintenance Tab**
   - See items needing funds
   - Click "Pledge Support"
   - Enter an amount to see progress bar update

3. **📢 Event Board Tab**
   - See community announcements
   - Should show demo data initially

4. **✅ Booked Slots Tab**
   - Shows your booking requests
   - Status indicators (pending/confirmed)

### Firebase Notes:
- 🔐 You'll be prompted to sign in with email or phone
- 📡 Once signed in, bookings sync in real-time
- 💾 Offline mode works (syncs when reconnected)

---

## 🐛 Troubleshooting

### Issue: "JAVA_HOME not set"
**Solution:**
```powershell
# Find your Java installation
ls "C:\Program Files\Eclipse Adoptium\"

# Set JAVA_HOME (replace with your actual path)
[Environment]::SetEnvironmentVariable("JAVA_HOME", "C:\Program Files\Eclipse Adoptium\jdk-17.0.13.11-hotspot", "Machine")

# Restart PowerShell and try again
```

### Issue: "Gradle sync failed"
**Solution:**
```powershell
# Clean gradle cache
rm -r .\.gradle
rm -r .\app\build

# Try again
.\gradlew.bat clean
.\gradlew.bat assembleDebug
```

### Issue: "SDK not found"
**Solution:**
- Open Android Studio
- It will prompt you to install SDK
- Choose API level 35 (Android 15)
- Wait for download to complete

### Issue: "No device found"
**Solution:**
- Check USB cable connection
- Enable USB Debugging on phone (Settings → Developer Options)
- Or create an emulator in Android Studio

---

## 📊 Build Times (First Run)

| Step | Time |
|------|------|
| JDK Download | 5 min |
| Android Studio Install | 10 min |
| Android SDK Download | 5-10 min |
| First Gradle Build | 3-5 min |
| **Total** | **25-35 min** |

*Subsequent builds: 30-60 seconds*

---

## 🎯 Quick Checklist

Before starting, make sure you have:

- [ ] JDK 17 installed
- [ ] Android Studio installed
- [ ] Android SDK auto-installed
- [ ] Android Virtual Device created (OR phone with USB debugging)
- [ ] Project folder accessible
- [ ] Internet connection

---

## 📱 Device Requirements

**Minimum:**
- Android 8.0 (API 26)

**Tested On:**
- Android 8.0 - 15
- Pixel emulator
- Real phones (Samsung, OnePlus, etc.)

**Camera & Sensors:**
- Not required
- GPS optional

---

## 🔑 Firebase Configuration

Good news! The Firebase configuration is ready:

✅ `google-services.json` - Already in `app/` folder  
✅ Firebase project ID: `gramaangana-45366`  
✅ Database: Asia Southeast region  
✅ Authentication: Email + Phone

**No additional setup needed!**

Once you sign in, you can:
- Submit bookings (stored in Firebase)
- View real-time updates
- See maintenance items
- Pledge donations

---

## 🚀 Next Steps After Installation

1. **Install everything** (JDK + Android Studio)
2. **Run the build script** OR open in Android Studio
3. **Wait for APK to build**
4. **Launch on emulator or device**
5. **Sign in with email**
6. **Test the app** (calendar, bookings, maintenance)

---

## 📞 Still Having Issues?

**Common Problems:**

1. **Build fails** → Clean cache: `gradlew clean`
2. **Gradle can't find Java** → Set JAVA_HOME environment variable
3. **Out of storage** → Need ~2GB free space for SDK + builds
4. **SDK download fails** → Check internet, try again later
5. **Device not detected** → Enable USB debugging, check cable

---

## 📚 Useful Links

| Resource | Link |
|----------|------|
| JDK Download | https://adoptium.net/ |
| Android Studio | https://developer.android.com/studio |
| Firebase Console | https://console.firebase.google.com |
| Android Docs | https://developer.android.com/docs |
| Kotlin Docs | https://kotlinlang.org/docs |

---

## ✨ What's Included in Your Project

✅ **10 Core Features:**
- Calendar with booking status
- Booking form system
- Maintenance jar tracker
- Event announcements board
- Booked slots viewer
- Firebase real-time sync
- Room database
- Authentication
- Material Design UI
- Bottom navigation

⚠️ **Known Issues to Fix (See QUICK_SUMMARY.md):**
- Double booking prevention (needs transaction)
- User-specific booking filtering
- Admin approval panel

---

## 🎉 Success Criteria

You'll know it's working when:

1. ✅ App launches on device/emulator
2. ✅ Calendar shows with green/red dates
3. ✅ Can sign in with email
4. ✅ Can click to book a date
5. ✅ Can see maintenance items
6. ✅ Can pledge donations
7. ✅ Can see announcements

---

**Ready to get started?**

### Quick Start (if everything installed):
```powershell
# 1. Go to project folder
cd "D:\Mindmatrix(Project)\Grama-Angana-main\Grama-Angana-main"

# 2. Run build script
.\SETUP_AND_BUILD.bat

# 3. Wait for completion

# 4. Open in Android Studio or deploy to device
```

**Questions?** Refer to QUICK_SUMMARY.md for project status and IMPLEMENTATION_CHECKLIST.md for technical details.

---

**Last Updated:** May 9, 2026  
**Project Status:** ✅ Ready to Build  
**Estimated Setup Time:** 30 minutes

