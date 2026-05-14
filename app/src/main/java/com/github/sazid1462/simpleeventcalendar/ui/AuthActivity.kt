package com.github.sazid1462.simpleeventcalendar.ui

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.widget.EditText
import android.widget.LinearLayout
import androidx.appcompat.app.AlertDialog
import com.github.sazid1462.simpleeventcalendar.databinding.ActivityAuthBinding
import com.google.android.material.tabs.TabLayout
import com.google.firebase.auth.FirebaseAuth

import com.google.firebase.auth.ActionCodeSettings

class AuthActivity : AppCompatActivity() {
    private lateinit var binding: ActivityAuthBinding
    private val auth = FirebaseAuth.getInstance()
    private var isLoginMode = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAuthBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle the incoming dynamic link for email login
        handleEmailLink(intent)

        // Check if user is already logged in
        if (auth.currentUser != null) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        setupTabs()
        setupButtons()

        binding.btnCreatePassword.setOnClickListener {
            showPasswordSetupDialog()
        }
    }

    private fun setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                isLoginMode = tab?.position == 0
                if (isLoginMode) {
                    binding.btnSubmit.text = "Login"
                    binding.tilPassword.visibility = View.VISIBLE
                } else {
                    binding.btnSubmit.text = "Get Verification Link"
                    binding.tilPassword.visibility = View.GONE
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun setupButtons() {
        binding.btnSubmit.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty()) {
                Toast.makeText(this, "Please enter email", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (isLoginMode) {
                if (password.isEmpty()) {
                    Toast.makeText(this, "Please enter password", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                auth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            startActivity(Intent(this, MainActivity::class.java))
                            finish()
                        } else {
                            Toast.makeText(this, "Login failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                        }
                    }
            } else {
                // Gmail OTP (Email Link) Logic for "Register" mode
                sendEmailVerificationLink(email)
            }
        }

        binding.btnPhoneAuth.setOnClickListener {
            // Reusing existing PhoneAuthActivity
            startActivity(Intent(this, PhoneAuthActivity::class.java))
        }

        binding.btnEmailAuth.setOnClickListener {
            // Already handled by the main login flow now
        }
    }

    private fun sendEmailVerificationLink(email: String) {
        val actionCodeSettings = ActionCodeSettings.newBuilder()
            .setUrl("https://gramaangana-c9335.firebaseapp.com/__/auth/handler?email=$email")
            .setHandleCodeInApp(true)
            .setAndroidPackageName(packageName, true, null)
            .build()

        auth.sendSignInLinkToEmail(email, actionCodeSettings)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    // Save email locally to complete sign-in later
                    getSharedPreferences("auth", MODE_PRIVATE).edit().putString("email", email).apply()
                    Toast.makeText(this, "Verification link sent to $email. Please check your inbox.", Toast.LENGTH_LONG).show()
                } else {
                    Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                }
            }
    }

    private fun handleEmailLink(intent: Intent?) {
        val link = intent?.data?.toString()
        if (link != null && auth.isSignInWithEmailLink(link)) {
            val email = getSharedPreferences("auth", MODE_PRIVATE).getString("email", "") ?: ""
            if (email.isEmpty()) {
                Toast.makeText(this, "Please confirm your email again", Toast.LENGTH_SHORT).show()
                // You could show a dialog to ask for the email here
                return
            }

            auth.signInWithEmailLink(email, link)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // Hide login UI and show Password Setup button
                        binding.tabLayout.visibility = View.GONE
                        binding.etEmail.visibility = View.GONE
                        binding.tilPassword.visibility = View.GONE
                        binding.btnSubmit.visibility = View.GONE
                        binding.btnPhoneAuth.parent.let { if (it is View) it.visibility = View.GONE }
                        
                        binding.layoutPasswordSetup.visibility = View.VISIBLE
                    } else {
                        Toast.makeText(this, "Verification failed: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }

    private fun showPasswordSetupDialog() {
        val passwordInput = EditText(this)
        passwordInput.hint = "Enter new password"
        passwordInput.inputType = android.text.InputType.TYPE_CLASS_TEXT or android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(50, 40, 50, 10)
        layout.addView(passwordInput)

        AlertDialog.Builder(this)
            .setTitle("Set Your Password")
            .setMessage("Please create a password for future logins.")
            .setView(layout)
            .setCancelable(false)
            .setPositiveButton("Set Password") { _, _ ->
                val password = passwordInput.text.toString()
                if (password.length >= 6) {
                    auth.currentUser?.updatePassword(password)
                        ?.addOnCompleteListener { task ->
                            if (task.isSuccessful) {
                                Toast.makeText(this, "Password set successfully!", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                            } else {
                                Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                                // Still go to main, but password isn't set
                                startActivity(Intent(this, MainActivity::class.java))
                                finish()
                            }
                        }
                } else {
                    Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show()
                    showPasswordSetupDialog()
                }
            }
            .show()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleEmailLink(intent)
    }
}
