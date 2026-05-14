package com.github.sazid1462.simpleeventcalendar.ui

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.github.sazid1462.simpleeventcalendar.R
import java.util.concurrent.TimeUnit

/**
 * Phone Authentication Activity
 * Handles phone number verification with OTP
 */
class PhoneAuthActivity : AppCompatActivity() {
    private lateinit var auth: FirebaseAuth
    private var verificationId: String? = null
    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var codeSentTimestamp: Long = 0
    private val OTP_TIMEOUT_SECONDS = 120L

    // UI elements
    private lateinit var phoneInput: EditText
    private lateinit var otpInput: EditText
    private lateinit var sendOtpBtn: Button
    private lateinit var verifyOtpBtn: Button
    private lateinit var resendOtpBtn: Button
    private lateinit var backBtn: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var statusText: TextView

    companion object {
        private const val TAG = "PhoneAuthActivity"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_phone_auth)

        auth = FirebaseAuth.getInstance()
        initializeUI()
        setupUI()
    }

    private fun initializeUI() {
        phoneInput = findViewById(R.id.phoneInput)
        otpInput = findViewById(R.id.otpInput)
        sendOtpBtn = findViewById(R.id.sendOtpBtn)
        verifyOtpBtn = findViewById(R.id.verifyOtpBtn)
        resendOtpBtn = findViewById(R.id.resendOtpBtn)
        backBtn = findViewById(R.id.backBtn)
        progressBar = findViewById(R.id.progressBar)
        statusText = findViewById(R.id.statusText)
    }

    private fun setupUI() {
        sendOtpBtn.setOnClickListener { sendOTP() }
        verifyOtpBtn.setOnClickListener { verifyOTP() }
        resendOtpBtn.setOnClickListener { resendOTP() }
        backBtn.setOnClickListener { finish() }

        // Initially disable OTP fields
        otpInput.isEnabled = false
        verifyOtpBtn.isEnabled = false
        resendOtpBtn.isEnabled = false
    }

    private fun sendOTP() {
        val phoneNumber = phoneInput.text.toString().trim()

        // Validation
        if (phoneNumber.isEmpty()) {
            phoneInput.error = "Phone number required"
            return
        }

        if (!phoneNumber.startsWith("+")) {
            phoneInput.error = "Use international format (+CC...)"
            return
        }

        if (phoneNumber.length < 10) {
            phoneInput.error = "Invalid phone number"
            return
        }

        setLoadingState(true)
        phoneInput.isEnabled = false

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(OTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .setActivity(this)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    Log.d(TAG, "onVerificationCompleted")
                    setLoadingState(false)
                    signInWithPhoneAuthCredential(credential)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    Log.e(TAG, "onVerificationFailed", e)
                    setLoadingState(false)
                    phoneInput.isEnabled = true
                    showError("Verification failed: ${e.message}")
                }

                override fun onCodeSent(
                    newVerificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    Log.d(TAG, "onCodeSent")
                    verificationId = newVerificationId
                    resendToken = token
                    codeSentTimestamp = System.currentTimeMillis()
                    setLoadingState(false)

                    // Enable OTP input fields
                    otpInput.isEnabled = true
                    verifyOtpBtn.isEnabled = true
                    resendOtpBtn.isEnabled = true

                    // Focus on OTP input
                    otpInput.requestFocus()

                    showMessage("OTP sent successfully! Check your SMS.")
                    statusText.text = "Enter the 6-digit OTP sent to $phoneNumber"
                }
            })
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun verifyOTP() {
        val otp = otpInput.text.toString().trim()

        if (otp.isEmpty()) {
            otpInput.error = "OTP required"
            return
        }

        if (otp.length != 6) {
            otpInput.error = "OTP must be 6 digits"
            return
        }

        if (verificationId == null) {
            showError("Verification ID not found. Request OTP again.")
            return
        }

        setLoadingState(true)

        val credential = PhoneAuthProvider.getCredential(verificationId!!, otp)
        signInWithPhoneAuthCredential(credential)
    }

    private fun signInWithPhoneAuthCredential(credential: PhoneAuthCredential) {
        auth.signInWithCredential(credential)
            .addOnSuccessListener(this) { authResult ->
                setLoadingState(false)
                val user = authResult.user
                Log.d(TAG, "signInWithCredential:success: ${user?.phoneNumber}")

                showMessage("✓ Authentication successful!")

                // Go to MainActivity directly
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }
            .addOnFailureListener(this) { e ->
                setLoadingState(false)
                Log.w(TAG, "signInWithCredential:failure", e)
                showError("Authentication failed: ${e.message}")
            }
    }

    private fun resendOTP() {
        if (verificationId == null || resendToken == null) {
            showError("Cannot resend. Request new OTP.")
            return
        }

        val phoneNumber = phoneInput.text.toString().trim()
        setLoadingState(true)

        val options = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phoneNumber)
            .setTimeout(OTP_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .setActivity(this)
            .setForceResendingToken(resendToken!!)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    setLoadingState(false)
                    signInWithPhoneAuthCredential(credential)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    setLoadingState(false)
                    showError("Resend failed: ${e.message}")
                }

                override fun onCodeSent(
                    newVerificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    verificationId = newVerificationId
                    resendToken = token
                    codeSentTimestamp = System.currentTimeMillis()
                    setLoadingState(false)
                    otpInput.text?.clear()
                    showMessage("New OTP sent successfully!")
                }
            })
            .build()

        PhoneAuthProvider.verifyPhoneNumber(options)
    }

    private fun setLoadingState(isLoading: Boolean) {
        progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
        sendOtpBtn.isEnabled = !isLoading
        verifyOtpBtn.isEnabled = !isLoading && verificationId != null
        resendOtpBtn.isEnabled = !isLoading && verificationId != null
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        statusText.setTextColor(android.graphics.Color.RED)
        statusText.text = message
    }
}

