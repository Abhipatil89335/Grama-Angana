# Phone Number Authentication Guide

## Overview
Your app uses **Firebase Authentication** with FirebaseUI, which supports phone number authentication out of the box.

## Current Implementation

### Step 1: FirebaseUI Phone Auth (Already Enabled)
Located in `MainActivity.kt` lines 95-98:
```kotlin
val providers = arrayListOf(
    AuthUI.IdpConfig.EmailBuilder().build(),
    AuthUI.IdpConfig.PhoneBuilder().build()  // Phone provider enabled
)
```

### Step 2: How Users Sign in with Phone
1. User taps "Sign In" button
2. Chooses phone authentication from options
3. Enters phone number (e.g., +1234567890)
4. Receives OTP via SMS
5. Enters OTP to verify
6. Successfully authenticated

## Implementation Steps

### Basic Setup (Already Done)
✅ Firebase added to `build.gradle`
✅ FirebaseUI Auth dependency added
✅ Phone provider configured in MainActivity
✅ google-services.json configured

### To Verify Credentials in Code
Use this to get the currently authenticated user:

```kotlin
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser

val auth = FirebaseAuth.getInstance()
val currentUser: FirebaseUser? = auth.currentUser

if (currentUser != null) {
    val phoneNumber = currentUser.phoneNumber
    val uid = currentUser.uid
    
    currentUser.phoneAuthCredential?.let {
        // User authenticated with phone
        Log.d("PhoneAuth", "Phone number: $phoneNumber")
    }
}
```

## Advanced: Direct Phone Verification (Without Sign-In UI)

If you want custom phone verification without the full sign-in flow:

### 1. Create PhoneAuthActivity.kt
```kotlin
package com.github.sazid1462.simpleeventcalendar.ui

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.github.sazid1462.simpleeventcalendar.R
import java.util.concurrent.TimeUnit

class PhoneAuthActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private var verificationId: String? = null
    private lateinit var phoneInput: EditText
    private lateinit var otpInput: EditText
    private lateinit var sendOtpBtn: Button
    private lateinit var verifyOtpBtn: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_phone_auth)

        auth = FirebaseAuth.getInstance()
        phoneInput = findViewById(R.id.phoneInput)
        otpInput = findViewById(R.id.otpInput)
        sendOtpBtn = findViewById(R.id.sendOtpBtn)
        verifyOtpBtn = findViewById(R.id.verifyOtpBtn)

        sendOtpBtn.setOnClickListener { sendOTP() }
        verifyOtpBtn.setOnClickListener { verifyOTP() }
    }

    private fun sendOTP() {
        val phoneNumber = phoneInput.text.toString()
        if (phoneNumber.isEmpty()) {
            Toast.makeText(this, "Enter phone number", Toast.LENGTH_SHORT).show()
            return
        }

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    signInWithPhoneAuthCredential(credential)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    Toast.makeText(
                        this@PhoneAuthActivity,
                        "Verification failed: ${e.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    this@PhoneAuthActivity.verificationId = verificationId
                    Toast.makeText(
                        this@PhoneAuthActivity,
                        "OTP sent to your phone",
                        Toast.LENGTH_SHORT
                    ).show()
                    otpInput.isEnabled = true
                }
            })
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun verifyOTP() {
        val otp = otpInput.text.toString()
        if (otp.isEmpty() || verificationId == null) {
            Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show()
            return
        }

        val credential = PhoneAuthProvider.getCredential(verificationId!!, otp)
        signInWithPhoneAuthCredential(credential)
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val user = task.result?.user
                    Toast.makeText(
                        this,
                        "Authentication successful: ${user?.phoneNumber}",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    Toast.makeText(this, "Authentication failed", Toast.LENGTH_SHORT).show()
                }
            }
    }
}
```

### 2. Create activity_phone_auth.xml
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="match_parent"
    android:orientation="vertical"
    android:padding="16dp">

    <EditText
        android:id="@+id/phoneInput"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Phone Number (+91234567890)"
        android:inputType="phone"
        android:padding="12dp"
        android:layout_marginBottom="16dp" />

    <Button
        android:id="@+id/sendOtpBtn"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:text="Send OTP"
        android:layout_marginBottom="16dp" />

    <EditText
        android:id="@+id/otpInput"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Enter OTP"
        android:inputType="number"
        android:enabled="false"
        android:padding="12dp"
        android:layout_marginBottom="16dp" />

    <Button
        android:id="@+id/verifyOtpBtn"
        android:layout_width="match_parent"
        android:layout_height="48dp"
        android:text="Verify OTP" />
</LinearLayout>
```

### 3. Register in AndroidManifest.xml
```xml
<activity
    android:name=".ui.PhoneAuthActivity"
    android:exported="true" />
```

### 4. Add Required Permissions
```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.READ_PHONE_STATE" />
```

## Security Best Practices

1. **Server-side Verification**: Verify OTP on your backend server
2. **Rate Limiting**: Limit OTP sending to prevent abuse
3. **Timeout**: Set OTP expiration (usually 5-10 minutes)
4. **Secure Storage**: Never store phone numbers in SharedPreferences
5. **HTTPS Only**: Ensure all API calls use HTTPS

## Testing Phone Authentication

### Test Phone Numbers (Firebase Console)
```
+16505551234
+16505551234 → OTP: 123456
```

Configure these in Firebase Console → Authentication → Phone Sign-In

## Troubleshooting

| Issue | Solution |
|-------|----------|
| OTP not received | Check phone number format (+country code) |
| "Too many requests" | Wait before retrying, implement rate limiting |
| Firebase not initialized | Ensure google-services.json is valid |
| Phone number invalid | Use international format (+CC) |

## Dependencies

All required dependencies are already in your `build.gradle`:
- ✅ `com.google.firebase:firebase-auth`
- ✅ `com.firebaseui:firebase-ui-auth:8.0.2`

## Next Steps

1. **Option 1**: Use existing FirebaseUI (current setup) - users click "Sign In" → select phone
2. **Option 2**: Implement PhoneAuthActivity above for custom UI
3. **Option 3**: Combine both - use FirebaseUI as primary, PhoneAuthActivity as backup

