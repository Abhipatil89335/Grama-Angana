# Implementation Guide: Phone Number Authentication

## Quick Start

Your app now has **TWO options** for phone authentication:

### Option 1: Use Built-in FirebaseUI (Easiest)
Already enabled in `MainActivity.kt` - users click "Sign In" and choose "Phone"

### Option 2: Use Custom PhoneAuthActivity (More Control)
New activity with custom UI - use this for specific phone verification flows

---

## Setup Instructions

### Step 1: Add to MainActivity Menu
Modify `MainActivity.kt` to add a button for custom phone auth:

```kotlin
override fun onOptionsItemSelected(item: MenuItem): Boolean {
    return when (item.itemId) {
        R.id.sign_in -> {
            if (user == null) {
                // Original FirebaseUI option
                showSignIn()
            } else {
                FirebaseAuth.getInstance().signOut()
                startOffline()
            }
            true
        }
        R.id.phone_auth_custom -> {
            // Launch custom phone auth
            val intent = Intent(this, PhoneAuthActivity::class.java)
            startActivityForResult(intent, RC_PHONE_AUTH)
            true
        }
        else -> false
    }
}

// Add this at class level
override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    super.onActivityResult(requestCode, resultCode, data)

    when (requestCode) {
        RC_SIGN_IN -> {
            // Existing FirebaseUI handling
            val response = IdpResponse.fromResultIntent(data)
            if (resultCode == Activity.RESULT_OK) {
                onUserLogIn(FirebaseAuth.getInstance().currentUser!!)
            } else {
                showSignInAlertDialog("Sign in failed!")
            }
        }
        RC_PHONE_AUTH -> {
            // Custom phone auth result
            if (resultCode == Activity.RESULT_OK) {
                val user = FirebaseAuth.getInstance().currentUser
                if (user != null) {
                    onUserLogIn(user)
                    Toast.makeText(this, "Phone authentication successful!", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
```

### Step 2: Add Menu Item
Add to `res/menu/menu_main.xml`:

```xml
<item
    android:id="@+id/phone_auth_custom"
    android:title="Phone Auth (Custom)"
    android:orderInCategory="101"
    app:showAsAction="never" />
```

### Step 3: Add Constant
Update `Constants.kt`:

```kotlin
val RC_PHONE_AUTH = 101
```

### Step 4: Update build.gradle (Already Done!)
Required dependencies are already added:
```gradle
implementation 'com.google.firebase:firebase-auth'
```

---

## Usage Examples

### Example 1: Verify Phone in Sign Up
```kotlin
// In your registration flow
val intent = Intent(this, PhoneAuthActivity::class.java)
startActivityForResult(intent, RC_PHONE_AUTH)
```

### Example 2: Get Current User Phone
```kotlin
val user = FirebaseAuth.getInstance().currentUser
if (user != null && user.phoneNumber != null) {
    val phoneNumber = user.phoneNumber
    Log.d("Phone", "User phone: $phoneNumber")
}
```

### Example 3: Check Authentication Method
```kotlin
val user = FirebaseAuth.getInstance().currentUser
if (user != null) {
    for (provider in user.providerData) {
        when (provider.providerId) {
            "phone" -> Log.d("Auth", "Authenticated via phone")
            "password" -> Log.d("Auth", "Authenticated via email")
            else -> Log.d("Auth", "Unknown provider: ${provider.providerId}")
        }
    }
}
```

---

## Testing

### 1. Test Phone Numbers (Firebase Console)
Configure in: Firebase Console → Authentication → Phone Sign-in → Test phone numbers

```
+16505551234 → OTP: 123456
+919876543210 → OTP: 654321
```

### 2. Test in Emulator
- Phone number: +16505551234
- OTP: 123456

### 3. Phone Number Formats Supported
```
+1-650-555-1234           ✓
+1 (650) 555-1234         ✓
+16505551234              ✓
+91 98765 43210           ✓
+49 30 12345678           ✓
```

---

## Security Checklist

- ✅ Phone number validation (international format)
- ✅ OTP timeout (120 seconds)
- ✅ Secure credential storage
- ✅ HTTPS only communication
- ✅ Firebase security rules configured

### Add to Firebase Rules
```json
{
  "rules": {
    "users": {
      "$uid": {
        ".read": "$uid === auth.uid",
        ".write": "$uid === auth.uid"
      }
    }
  }
}
```

---

## Troubleshooting

| Problem | Solution |
|---------|----------|
| No OTP received | Verify phone number format: +CC followed by digits |
| "Too many requests" | Implement rate limiting, wait 1+ minutes |
| Firebase error | Check google-services.json is in app/ folder |
| Activity not found | Ensure PhoneAuthActivity added to AndroidManifest.xml |
| Layout crashes | Check activity_phone_auth.xml exists in res/layout/ |

---

## Files Created

1. `PhoneAuthActivity.kt` - Custom phone auth implementation
2. `activity_phone_auth.xml` - UI layout
3. `edit_text_border.xml` - EditText styling
4. `AndroidManifest.xml` - Updated with new activity

---

## Integration Workflow

```
User taps "Sign In"
    ↓
Choose between:
├─ Email/Password (FirebaseUI)
├─ Phone (FirebaseUI) ← Current
└─ Phone (Custom) ← New Option
    ↓
PhoneAuthActivity launches
    ↓
User enters phone number
    ↓
Send OTP via SMS
    ↓
User enters OTP
    ↓
Firebase verifies credential
    ↓
User authenticated ✓
```

---

## Next Steps

1. Build and test: `./gradlew build`
2. Test with real device or emulator
3. Configure test phone numbers in Firebase Console
4. Add phone verification to your user registration flow
5. Monitor authentication logs in Firebase Console

---

## Support

For issues or questions:
1. Check Firebase Console logs
2. Review Logcat output in Android Studio
3. Verify google-services.json is valid
4. Ensure internet permission in AndroidManifest.xml

