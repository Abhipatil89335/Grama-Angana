# 📱 Grama-Angana - Deployment & Testing Guide

**How to deploy the app to device or emulator**

---

## ✅ After Build Completes

Once you run the build script successfully, you'll have an APK file:

```
Location: app\build\outputs\apk\debug\app-debug.apk
```

Now you need to **deploy it** to a device.

---

## 🎮 Option 1: Android Emulator (Easiest - No physical device)

### Setup Emulator:

1. **Open Android Studio**
2. **Menu:** Tools → Device Manager
3. **Click:** Create Device
4. **Select:** "Pixel 5" (or any phone)
5. **Download:** API Level 35 (when prompted)
6. **Click:** Create
7. **Launch:** Click the play icon

### Deploy to Emulator:

**Using Android Studio:**
1. Select the emulator from device dropdown
2. Click green Play button ▶️
3. App will auto-build and deploy

**Using Command Line:**
```powershell
# List devices
adb devices

# Install APK
adb install app\build\outputs\apk\debug\app-debug.apk

# Or with specific device
adb -s emulator-5554 install app\build\outputs\apk\debug\app-debug.apk
```

---

## 📱 Option 2: Physical Android Phone

### Prerequisites:

1. **Android Phone** (Android 8.0 or higher)
2. **USB Cable**
3. **USB Debugging Enabled** on phone

### Enable USB Debugging:

**On Your Phone:**
1. Settings → About Phone
2. Tap "Build Number" 7 times until "Developer Options" appears
3. Go back → System → Developer Options
4. Enable "USB Debugging"
5. Connect phone via USB to computer

### Install App:

**Using Android Studio:**
1. Connect phone via USB
2. Android Studio auto-detects device
3. Select phone from device dropdown (top bar)
4. Click green Play button ▶️
5. App installs and launches

**Using Command Line:**
```powershell
# List connected devices
adb devices

# Should show your phone, e.g.:
# emulator-5554 device
# 192168.1.100:5555 device
# ABCDEF123456 device

# Install APK
adb install app\build\outputs\apk\debug\app-debug.apk

# Wait for "Success"
```

---

## 🧪 Testing Checklist

Once app launches, test these features:

### 1. ✅ Authentication
- [ ] Tap menu (3 dots) → Sign In
- [ ] Enter email address
- [ ] Verify email sent
- [ ] Sign in succeeds
- [ ] Menu shows "Sign Out"

### 2. 📅 Calendar Tab
- [ ] Calendar loads
- [ ] See current month
- [ ] Some dates show green (free)
- [ ] Some dates show red (booked)
- [ ] Can navigate to other months
- [ ] Click a free date → can book it
- [ ] Click a booked date → shows "already booked"

### 3. 🔨 Maintenance Tab
- [ ] See list of items (Chairs, Tables, etc.)
- [ ] Each shows progress bar
- [ ] Progress shows: ₹X / ₹Y
- [ ] Click "Pledge Support"
- [ ] Enter amount (e.g., 100)
- [ ] Click Pledge
- [ ] Progress bar increases

### 4. 📢 Event Board Tab
- [ ] See list of announcements
- [ ] Shows demo announcements initially
- [ ] Can scroll through list
- [ ] Shows title and description

### 5. ✅ Booked Slots Tab
- [ ] Shows your bookings (if any)
- [ ] Status shows with color:
  - [ ] Green = Confirmed
  - [ ] Orange = Pending
  - [ ] Red = Rejected
- [ ] Shows date and purpose

### 6. 🗓️ Booking Flow
- [ ] Calendar → Click free date
- [ ] Dialog appears: "Book Now" or "Cancel"
- [ ] Click "Book Now"
- [ ] Fill form: Name, Contact, Purpose
- [ ] Click "Submit Booking Request"
- [ ] Shows success message
- [ ] Appears in "Booked Slots" tab

---

## 🔍 Verifying Firebase Integration

Once signed in:

1. **Bookings stored in Firebase:**
   - Make a booking in the app
   - Go to: https://console.firebase.google.com
   - Project: gramaangana-45366
   - Realtime Database → bookings
   - Your booking should appear

2. **Real-time sync:**
   - Open app on 2 devices (or emulator + phone)
   - User 1: Make a booking
   - User 2: Calendar should update in seconds

3. **Offline mode:**
   - Airplane mode on
   - Make a booking (should queue)
   - Turn airplane mode off
   - Booking should sync automatically

---

## 🐛 Troubleshooting Deployment

### Issue: "adb: command not found"
**Solution:**
```powershell
# Add adb to PATH
$adbPath = "$env:ANDROID_HOME\platform-tools"
$env:PATH += ";$adbPath"

# Verify
adb --version
```

### Issue: "No devices found"
**Solution:**
- Check USB cable connection
- Verify USB Debugging is enabled
- Try: `adb kill-server` then `adb devices`
- Reinstall phone drivers

### Issue: "App crashes on launch"
**Solution:**
- Check Logcat in Android Studio
- Verify Firebase is reachable
- Check internet connection
- Try: uninstall and reinstall

### Issue: "Install failed - INSTALL_FAILED_INVALID_APK"
**Solution:**
- Rebuild: `gradlew clean assembleDebug`
- Check APK file size (should be 15-25 MB)
- Try installing on different device

---

## 📊 Expected Behavior

### First Launch:
1. Authentication screen appears
2. User signs in with email
3. Calendar shows
4. Dates load from Firebase
5. Other tabs accessible via bottom menu

### Offline Mode:
1. App works without internet
2. Last synced data shows
3. Bookings queue locally
4. Syncs when online

### Performance:
- Calendar renders smoothly
- Bookings sync in < 2 seconds
- No crashes or freezes
- Smooth tab switching

---

## 📱 Device Requirements Met

✅ **Minimum SDK:** Android 8.0 (API 26)  
✅ **Target SDK:** Android 15 (API 35)  
✅ **Minimum RAM:** 2GB  
✅ **Screen Size:** Any (phones and tablets)  
✅ **Permissions Needed:**
  - INTERNET (required)
  - ACCESS_NETWORK_STATE (required)

---

## 🎯 Deployment Workflow

```
1. Install JDK 17
   ↓
2. Install Android Studio + SDK
   ↓
3. Run build script (or Android Studio)
   ↓
4. Generates: app-debug.apk
   ↓
5. Deploy to emulator OR physical device
   ↓
6. App launches and works!
```

---

## 🚀 Distribution (Optional)

**To share with others:**

1. **Keep the APK:**
   - `app\build\outputs\apk\debug\app-debug.apk` (debug version)
   - Same file can be installed on any device

2. **For production release:**
   - Build release APK: `gradlew assembleRelease`
   - Sign with production key
   - Upload to Google Play Store

3. **For testing distribution:**
   - Share APK file via email/cloud
   - Recipients can install directly

---

## 📸 Screenshots & Verification

After deploying, you should see:

**Calendar Tab:**
```
           May 2026
Su Mo Tu We Th Fr Sa
           1  2  3
 4  5  6  7  8  9 10
11 12 13 14 15 16 17  ← Some green, some red
18 19 20 21 22 23 24
25 26 27 28 29 30 31
```

**Maintenance Tab:**
```
Maintenance Jar
Community-funded project tracker

[Progress Bar] Chairs
₹0 / ₹5000
[Pledge Support]

[Progress Bar] Tables
₹0 / ₹3000
[Pledge Support]
```

**Booking Dialog:**
```
Book Your Event
Fill in the details...

[Name input]
[Phone input]
[Purpose input]
[Submit Booking Request]
```

---

## ✨ Success Confirmation

You'll know everything works when:

1. ✅ App installs without errors
2. ✅ Can sign in with email
3. ✅ Calendar displays
4. ✅ Can make a booking
5. ✅ Booking appears in Firebase console
6. ✅ Maintenance jar shows progress
7. ✅ Announcements display
8. ✅ Real-time data syncs
9. ✅ Offline mode works

---

## 📞 Need Help?

**Check these resources:**
- GETTING_STARTED.md - Setup instructions
- QUICK_SUMMARY.md - Project overview
- IMPLEMENTATION_CHECKLIST.md - Technical details
- Android Studio built-in help (Logcat, Device Monitor)

---

**Last Updated:** May 9, 2026  
**Status:** Ready for Deployment ✅

