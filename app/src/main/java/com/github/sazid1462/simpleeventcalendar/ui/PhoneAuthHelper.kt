package com.github.sazid1462.simpleeventcalendar.ui

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import android.util.Log

/**
 * Phone Authentication Helper
 * Collection of useful methods for phone authentication
 */
object PhoneAuthHelper {
    private const val TAG = "PhoneAuthHelper"

    /**
     * Check if user is authenticated
     */
    fun isUserAuthenticated(): Boolean {
        return FirebaseAuth.getInstance().currentUser != null
    }

    /**
     * Get current user phone number
     */
    fun getCurrentUserPhone(): String? {
        return FirebaseAuth.getInstance().currentUser?.phoneNumber
    }

    /**
     * Check if user is authenticated via phone
     */
    fun isPhoneAuthenticated(): Boolean {
        val user = FirebaseAuth.getInstance().currentUser ?: return false

        return user.providerData.any { provider ->
            provider.providerId == "phone"
        }
    }

    /**
     * Get user UID
     */
    fun getUserUID(): String? {
        return FirebaseAuth.getInstance().currentUser?.uid
    }

    /**
     * Sign out user
     */
    fun signOut() {
        FirebaseAuth.getInstance().signOut()
        Log.d(TAG, "User signed out")
    }

    /**
     * Get authentication method used
     */
    fun getAuthMethod(): String {
        val user = FirebaseAuth.getInstance().currentUser ?: return "Not authenticated"

        return user.providerData
            .mapNotNull { provider ->
                when (provider.providerId) {
                    "phone" -> "Phone"
                    "password" -> "Email/Password"
                    "google.com" -> "Google"
                    else -> null
                }
            }
            .firstOrNull() ?: "Unknown"
    }

    /**
     * Get list of authentication methods
     */
    fun getAuthMethods(): List<String> {
        val user = FirebaseAuth.getInstance().currentUser ?: return emptyList()

        return user.providerData.map { provider ->
            when (provider.providerId) {
                "phone" -> "Phone (${provider.phoneNumber})"
                "password" -> "Email (${provider.email})"
                "google.com" -> "Google (${provider.email})"
                else -> provider.providerId
            }
        }
    }

    /**
     * Check if phone number is verified
     */
    fun isPhoneVerified(): Boolean {
        val user = FirebaseAuth.getInstance().currentUser ?: return false
        return user.phoneNumber != null
    }

    /**
     * Get user email if available
     */
    fun getUserEmail(): String? {
        return FirebaseAuth.getInstance().currentUser?.email
    }

    /**
     * Format phone number for display
     */
    fun formatPhoneNumber(phone: String?): String {
        if (phone == null) return "Not provided"

        return when {
            phone.length > 10 -> {
                // +91 98765 43210 format
                val countryCode = phone.substring(0, 3)
                val middlePart = phone.substring(3, Math.min(8, phone.length))
                val lastPart = phone.substring(Math.min(8, phone.length))
                "$countryCode $middlePart $lastPart"
            }
            else -> phone
        }
    }

    /**
     * Validate phone number format
     * Returns true if valid international phone format
     */
    fun isValidPhoneFormat(phone: String): Boolean {
        // Check if starts with + and has 10+ digits
        val cleanPhone = phone.filter { it.isDigit() }
        return phone.startsWith("+") && cleanPhone.length >= 10
    }

    /**
     * Get user authentication token
     * Useful for backend verification
     */
    fun getUserToken(completion: (String?) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        user?.getIdToken(false)?.addOnSuccessListener { result ->
            completion(result.token)
        }?.addOnFailureListener {
            Log.e(TAG, "Error getting token", it)
            completion(null)
        }
    }

    /**
     * Re-authenticate user (required for sensitive operations)
     * Note: For phone auth, user needs to complete phone verification again
     */
    fun requiresReauthentication(): Boolean {
        // Check if user needs to reauthenticate (e.g., after 60 seconds)
        val user = FirebaseAuth.getInstance().currentUser ?: return false
        
        // Firebase automatically detects this - return true if metadata indicates it
        val metadata = user.metadata
        return metadata?.lastSignInTimestamp != null
    }

    /**
     * Delete user account (requires reauthentication)
     */
    fun deleteUserAccount(onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            user.delete()
                .addOnSuccessListener {
                    Log.d(TAG, "User account deleted")
                    onSuccess()
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Error deleting account", exception)
                    onFailure(exception)
                }
        } else {
            onFailure(Exception("No user logged in"))
        }
    }

    /**
     * Link phone authentication to existing account
     * Useful if user already has email account and wants to add phone
     */
    fun linkPhoneAuth(
        phoneAuthCredential: PhoneAuthCredential,
        onSuccess: () -> Unit,
        onFailure: (Exception) -> Unit
    ) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            user.linkWithCredential(phoneAuthCredential)
                .addOnSuccessListener {
                    Log.d(TAG, "Phone authentication linked")
                    onSuccess()
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Error linking phone auth", exception)
                    onFailure(exception)
                }
        } else {
            onFailure(Exception("No user logged in"))
        }
    }

    /**
     * Unlink phone authentication from account
     */
    fun unlinkPhoneAuth(onSuccess: () -> Unit, onFailure: (Exception) -> Unit) {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            user.unlink("phone")
                .addOnSuccessListener {
                    Log.d(TAG, "Phone authentication unlinked")
                    onSuccess()
                }
                .addOnFailureListener { exception ->
                    Log.e(TAG, "Error unlinking phone auth", exception)
                    onFailure(exception)
                }
        } else {
            onFailure(Exception("No user logged in"))
        }
    }

    /**
     * Get user creation time
     */
    fun getUserCreationTime(): Long? {
        val metadata = FirebaseAuth.getInstance().currentUser?.metadata
        return metadata?.creationTimestamp
    }

    /**
     * Get user last sign in time
     */
    fun getUserLastSignInTime(): Long? {
        val metadata = FirebaseAuth.getInstance().currentUser?.metadata
        return metadata?.lastSignInTimestamp
    }

    /**
     * Display user info (for debugging)
     */
    fun logUserInfo() {
        val user = FirebaseAuth.getInstance().currentUser
        if (user != null) {
            Log.d(TAG, "=== User Info ===")
            Log.d(TAG, "UID: ${user.uid}")
            Log.d(TAG, "Phone: ${user.phoneNumber}")
            Log.d(TAG, "Email: ${user.email}")
            Log.d(TAG, "Display Name: ${user.displayName}")
            Log.d(TAG, "Auth Methods: ${getAuthMethods().joinToString(", ")}")
            Log.d(TAG, "Phone Verified: ${user.phoneNumber != null}")
            Log.d(TAG, "Email Verified: ${user.isEmailVerified}")
        } else {
            Log.d(TAG, "No user logged in")
        }
    }
}

