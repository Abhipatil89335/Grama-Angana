package com.github.sazid1462.simpleeventcalendar.ui

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuInflater
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import com.firebase.ui.auth.AuthUI
import com.firebase.ui.auth.IdpResponse
import com.github.sazid1462.simpleeventcalendar.R
import com.github.sazid1462.simpleeventcalendar.databinding.ActivityMainBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import java.time.LocalDate

/**
 * The MainActivity of the application
 */
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private var isInit: Boolean = false
    private var user: FirebaseUser? = null
    private lateinit var menu: Menu
    var fragment: Fragment? = null
    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        handleSignInResult(result.resultCode, result.data)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)
            setSupportActionBar(binding.toolbar)
            supportActionBar?.setDisplayShowTitleEnabled(false)

            setupBottomNavigation()
            cleanupPastBookings()
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "App initialization error", Toast.LENGTH_LONG).show()
        }
    }

    private fun setupBottomNavigation() {
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.navigation_calendar -> {
                    switchFragment(fragment ?: createFragment(CALENDAR_FRAGMENT_CLASS))
                    binding.fab.show()
                    true
                }
                R.id.navigation_maintenance -> {
                    switchFragment(createFragment(MAINTENANCE_FRAGMENT_CLASS))
                    binding.fab.hide()
                    true
                }
                R.id.navigation_board -> {
                    switchFragment(createFragment(EVENT_BOARD_FRAGMENT_CLASS))
                    binding.fab.hide()
                    true
                }
                R.id.navigation_slots -> {
                    switchFragment(createFragment(BOOKED_SLOTS_FRAGMENT_CLASS))
                    binding.fab.hide()
                    true
                }
                R.id.navigation_settings -> {
                    switchFragment(createFragment(SETTINGS_FRAGMENT_CLASS))
                    binding.fab.hide()
                    true
                }
                else -> false
            }
        }
    }

    private fun switchFragment(newFragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.container, newFragment)
            .commit()
    }

    /**
     * To show the Sign In activity
     */
    internal fun showSignIn() {
        val providers = arrayListOf(
            AuthUI.IdpConfig.EmailBuilder().build()
        )

        val signInIntent = AuthUI.getInstance()
            .createSignInIntentBuilder()
            .setAvailableProviders(providers)
            .setLogo(R.drawable.grama_angana_logo)
            .setTheme(R.style.AppTheme)
            .setIsSmartLockEnabled(false)
            .build()

        signInLauncher.launch(signInIntent)
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        val inflater: MenuInflater = menuInflater
        inflater.inflate(R.menu.menu_main, menu)
        this.menu = menu
        val auth = FirebaseAuth.getInstance()
        if (auth.currentUser != null) {
            // already signed in
            onUserLogIn(auth.currentUser!!)
        } else {
            // not signed in
            // Create and launch sign-in intent
            showSignIn()
        }
        return true
    }

    /**
     * Update the UI and the menu item according to the logged in status of user
     */
    private fun updateUI(user: FirebaseUser?, menu: Menu) {
        this.user = user
        setApplicationUser(user)
        // ...
        if (!isInit) { // If not already created the calendar fragment create and initialize
            isInit = true
            val fragmentManager = supportFragmentManager
            val fragmentTransaction = fragmentManager.beginTransaction()
            fragment = createFragment(CALENDAR_FRAGMENT_CLASS)
            fragmentTransaction.add(R.id.container, fragment!!)
            fragmentTransaction.commit()

            // Floating action button
            binding.fab.setOnClickListener {
                showCreateEventDialog(fragment)
            }
        } else {
            refreshFragment(fragment)
        }
        if (user != null) {
            // Logged in
        } else {
            // Not logged in
        }
    }

    fun showSignInAlertDialog(msg: String) {
        val newFragment = createDialogFragment(msg)
        newFragment.show(supportFragmentManager, "signIn")
    }

    private fun handleSignInResult(resultCode: Int, data: Intent?) {
        val response = IdpResponse.fromResultIntent(data)

        if (resultCode == RESULT_OK) {
            // Successfully signed in
            onUserLogIn(FirebaseAuth.getInstance().currentUser!!)
        } else {
            // Sign in failed. If response is null the user canceled the
            // sign-in flow using the back button. Otherwise check
            // response.getError().getErrorCode() and handle the error.
            // ...
            if (response == null) {
                Toast.makeText(this, "Please sign in to store the data in cloud.", Toast.LENGTH_LONG).show()
                showSignInAlertDialog("Please sign in first.")
            } else {
                Toast.makeText(this, "Sign in failed!", Toast.LENGTH_LONG).show()
                showSignInAlertDialog("Sign in failed! Retry?")
            }
        }
    }

    private fun onUserLogIn(user: FirebaseUser) {
        setApplicationUser(user)
        syncUserLogin(user)
        if (::menu.isInitialized) {
            updateUI(user, menu)
        }
    }

    private fun cleanupPastBookings() {
        val database = FirebaseDatabase.getInstance(FIREBASE_URL)
        val bookingsRef = database.getReference("bookings")
        val today = LocalDate.now()

        bookingsRef.get().addOnSuccessListener { snapshot: com.google.firebase.database.DataSnapshot ->
            for (data in snapshot.children) {
                val bookingDateStr = data.child("date").getValue(String::class.java)
                if (bookingDateStr != null) {
                    try {
                        val bookingDate = LocalDate.parse(bookingDateStr)
                        if (bookingDate.isBefore(today)) {
                            // The event was in the past, delete it
                            data.ref.removeValue()
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
    }

    fun startOffline() {
        setApplicationUser(null)
        syncUserLogin(null)
        if (::menu.isInitialized) {
            updateUI(null, menu)
        }
    }

    private fun createFragment(className: String): Fragment {
        val clazz = Class.forName(className)
        val newInstanceMethod = clazz.getMethod("newInstance")
        return newInstanceMethod.invoke(null) as Fragment
    }

    private fun createDialogFragment(message: String): DialogFragment {
        val clazz = Class.forName(SIGN_IN_ALERT_DIALOG_FRAGMENT_CLASS)
        val newInstanceMethod = clazz.getMethod("newInstance", String::class.java)
        return newInstanceMethod.invoke(null, message) as DialogFragment
    }

    private fun refreshFragment(fragment: Fragment?) {
        val current = fragment ?: return
        val method = current.javaClass.getMethod(REFRESH_METHOD)
        method.invoke(current)
    }

    private fun showCreateEventDialog(fragment: Fragment?) {
        val current = fragment ?: return
        val method = current.javaClass.getMethod(SHOW_CREATE_EVENT_DIALOG_METHOD, String::class.java)
        method.invoke(current, null)
    }

    private fun setApplicationUser(user: FirebaseUser?) {
        val userField = application.javaClass.getDeclaredField("user")
        userField.isAccessible = true
        userField.set(application, user)
    }

    private fun syncUserLogin(user: FirebaseUser?) {
        val repository = application.javaClass.getMethod("getRepository").invoke(application)
        val method = repository.javaClass.getMethod(ON_USER_LOGIN_METHOD, FirebaseUser::class.java)
        method.invoke(repository, user)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        // Handle item selection
        return false
    }

    companion object {
        private const val FIREBASE_URL = "https://gramaangana-45366-default-rtdb.asia-southeast1.firebasedatabase.app"
        private const val CALENDAR_FRAGMENT_CLASS = "com.github.sazid1462.simpleeventcalendar.ui.fragments.CalendarFragment"
        private const val MAINTENANCE_FRAGMENT_CLASS = "com.github.sazid1462.simpleeventcalendar.ui.fragments.MaintenanceFragment"
        private const val EVENT_BOARD_FRAGMENT_CLASS = "com.github.sazid1462.simpleeventcalendar.ui.fragments.EventBoardFragment"
        private const val BOOKED_SLOTS_FRAGMENT_CLASS = "com.github.sazid1462.simpleeventcalendar.ui.fragments.BookedSlotsFragment"
        private const val SETTINGS_FRAGMENT_CLASS = "com.github.sazid1462.simpleeventcalendar.ui.fragments.SettingsFragment"
        private const val SIGN_IN_ALERT_DIALOG_FRAGMENT_CLASS = "com.github.sazid1462.simpleeventcalendar.ui.fragments.SignInAlertDialogFragment"
        private const val SHOW_CREATE_EVENT_DIALOG_METHOD = "showCreateEventDialog"
        private const val REFRESH_METHOD = "refresh"
        private const val ON_USER_LOGIN_METHOD = "onUserLogIn"
    }
}
