# Grama-Angana - Implementation Checklist & Action Items

## 🎯 Quick Reference

### Requirements Checklist

#### Core Features ✅
- [x] Event Calendar with Booked/Free slots
- [x] Request Booking Form
- [x] Maintenance Jar with Progress Bars
- [x] Event Board
- [x] Booked Slots View
- [x] Authentication (Firebase Auth)
- [x] Real-time Database (Firebase)
- [x] Local Database (Room)
- [x] Material Design UI
- [x] Bottom Navigation

---

## 📝 ENHANCEMENT ROADMAP

### Phase 1: Critical Fixes (Must Do) 
**Estimated Time: 3-4 days**

#### 1.1 Add userId to Booking Model
```
Files to modify:
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/database/Booking.kt
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/ui/fragments/BookingFragment.kt
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/ui/fragments/BookedSlotsFragment.kt

Priority: ⚠️ HIGH
Why: Users can't track their own bookings
Solution:
  1. Add userId: String field to Booking data class
  2. Capture current user ID in BookingFragment.onViewCreated()
  3. Filter bookings by userId in BookedSlotsFragment
```

#### 1.2 Prevent Double Booking with Firebase Transactions
```
Files to modify:
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/ui/fragments/BookingFragment.kt

Priority: ⚠️ HIGH
Why: Multiple users could book same slot simultaneously
Solution:
  1. Implement Firebase transaction on booking submission
  2. Check if date already exists in bookings
  3. Rollback if slot taken, show error dialog
  4. Commit if available

Code snippet location:
  BookingFragment.kt - onViewCreated() - btnSubmit.setOnClickListener()
```

#### 1.3 Implement Booking Approval System
```
Files to create:
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/ui/fragments/AdminFragment.kt
  - app/src/main/res/layout/fragment_admin.xml
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/ui/adapters/AdminBookingAdapter.kt
  - app/src/main/res/layout/item_admin_booking.xml

Files to modify:
  - app/src/main/res/menu/bottom_nav_menu.xml (add admin tab)
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/ui/MainActivity.kt

Priority: ⚠️ HIGH
Why: Panchayat needs to approve bookings before confirmation
Solution:
  1. Show pending bookings in AdminFragment
  2. Add Approve/Reject buttons
  3. Update booking status in Firebase
  4. Send notification to user
```

---

### Phase 2: Important Features (Should Do)
**Estimated Time: 5-6 days**

#### 2.1 Add Time Slot Support
```
Files to modify:
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/database/Booking.kt
  - app/src/main/res/layout/fragment_booking.xml
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/ui/fragments/BookingFragment.kt
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/ui/fragments/CalendarFragment.kt
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/ui/fragments/BookedSlotsFragment.kt

Priority: ⚠️ MEDIUM
Why: Partial day bookings improve hall utilization
Solution:
  1. Add startTime, endTime fields to Booking model
  2. Create time picker in booking form
  3. Show time slots on calendar in CalendarFragment
  4. Display time ranges in BookedSlotsFragment
```

#### 2.2 Implement Firebase Cloud Messaging (Notifications)
```
Files to modify:
  - app/build.gradle (add FCM dependency)
  - AndroidManifest.xml (add service)
  - app/google-services.json (enable FCM)

Files to create:
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/MyFirebaseMessagingService.kt
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/NotificationManager.kt

Priority: ⚠️ MEDIUM
Why: Users need to know when booking is confirmed/rejected
Solution:
  1. Add FCM to build.gradle
  2. Create MyFirebaseMessagingService
  3. Handle notification receipt
  4. Send notifications from admin panel
```

#### 2.3 Enhance Error Handling
```
Files to create:
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/utils/ErrorHandler.kt
  - app/src/main/res/layout/dialog_error.xml

Files to modify:
  - BookingFragment.kt
  - CalendarFragment.kt
  - MaintenanceFragment.kt
  - EventBoardFragment.kt
  - BookedSlotsFragment.kt

Priority: ⚠️ MEDIUM
Why: Better UX, easier debugging
Solution:
  1. Create ErrorHandler utility class
  2. Catch Firebase exceptions
  3. Display user-friendly error dialogs
  4. Add retry mechanisms
```

---

### Phase 3: Enhancements (Nice to Have)
**Estimated Time: 4-5 days**

#### 3.1 Offline Support with Room Sync
```
Files to create:
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/database/BookingDao.kt
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/database/AnnouncementDao.kt

Files to modify:
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/database/EventRoomDatabase.kt
  - BookingFragment.kt
  - CalendarFragment.kt

Priority: 🟢 MEDIUM
Why: App works offline, syncs when reconnected
Solution:
  1. Create Booking & Announcement Room entities
  2. Add sync logic on network reconnect
  3. Cache Firebase data locally
```

#### 3.2 Unit & Integration Tests
```
Files to create:
  - app/src/test/java/com/github/sazid1462/simpleeventcalendar/database/BookingTest.kt
  - app/src/test/java/com/github/sazid1462/simpleeventcalendar/MaintenanceFragmentTest.kt
  - app/src/androidTest/java/com/github/sazid1462/simpleeventcalendar/BookingFragmentTest.kt

Priority: 🟢 LOW-MEDIUM
Why: Better code quality, catch regressions
Solution:
  1. Write unit tests for Room database operations
  2. Write UI tests for booking flow
  3. Mock Firebase in tests
```

#### 3.3 Analytics Integration
```
Files to create:
  - app/src/main/java/com/github/sazid1462/simpleeventcalendar/analytics/AnalyticsManager.kt

Priority: 🟢 LOW
Why: Track usage patterns, improve UX
Solution:
  1. Integrate Firebase Analytics
  2. Track booking submissions
  3. Track maintenance pledges
```

---

## 🔧 Implementation Details

### Issue 1: User-Specific Bookings

**Current Code (BookedSlotsFragment.kt, line 61):**
```kotlin
if (booking != null) {
    bookingsList.add(booking)  // Adds ALL bookings
}
```

**Fixed Code:**
```kotlin
private fun fetchUserBookings() {
    val currentUser = FirebaseAuth.getInstance().currentUser
    if (currentUser == null) {
        Toast.makeText(requireContext(), "Please sign in", Toast.LENGTH_SHORT).show()
        return
    }

    val database = FirebaseDatabase.getInstance(FIREBASE_URL)
    val bookingsRef = database.getReference("bookings")

    // Filter by userId
    bookingsRef.orderByChild("userId")
        .equalTo(currentUser.uid)
        .addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                bookingsList.clear()
                for (data in snapshot.children) {
                    val booking = data.getValue(Booking::class.java)
                    if (booking != null && booking.userId == currentUser.uid) {
                        bookingsList.add(booking)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    requireContext(),
                    "Error loading bookings: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
}
```

---

### Issue 2: Double Booking Prevention

**Current Code (BookingFragment.kt, line 68):**
```kotlin
newBookingRef.setValue(booking).addOnCompleteListener { task ->
    if (task.isSuccessful) {
        Toast.makeText(requireContext(), "Booking Request Submitted", Toast.LENGTH_SHORT).show()
    }
}
```

**Fixed Code (Using Firebase Transactions):**
```kotlin
private fun submitBookingWithTransactionSafety(booking: Booking) {
    val database = FirebaseDatabase.getInstance()
    val bookingsRef = database.getReference("bookings")
    val dateBookingsRef = database.getReference("bookings_by_date/${booking.date}")

    // Use a transaction to prevent race conditions
    dateBookingsRef.runTransaction(object : com.google.firebase.database.Transaction.Handler {
        override fun doTransaction(currentData: com.google.firebase.database.MutableData): com.google.firebase.database.Transaction.Result {
            val existingCount = currentData.childrenCount
            
            // If booking already exists for this date, abort
            if (existingCount > 0) {
                return com.google.firebase.database.Transaction.abort()
            }
            
            // Mark the date as booked
            currentData.value = true
            return com.google.firebase.database.Transaction.success(currentData)
        }

        override fun onComplete(
            error: com.google.firebase.database.DatabaseError?,
            committed: Boolean,
            currentData: com.google.firebase.database.DataSnapshot?
        ) {
            if (committed) {
                // Date was available, now save the booking
                val bookingsRef = database.getReference("bookings")
                val newBookingRef = bookingsRef.push()
                
                val bookingWithId = booking.copy(id = newBookingRef.key ?: "")
                newBookingRef.setValue(bookingWithId).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        Toast.makeText(
                            requireContext(),
                            "Booking Request Submitted!",
                            Toast.LENGTH_SHORT
                        ).show()
                        dismiss()
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Failed to save booking",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } else {
                Toast.makeText(
                    requireContext(),
                    "This slot is already booked! Please choose another date.",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    })
}
```

---

### Issue 3: Time Slot Implementation

**New Booking Model:**
```kotlin
// File: app/src/main/java/com/github/sazid1462/simpleeventcalendar/database/Booking.kt
data class Booking(
    val id: String = "",
    val userId: String = "",               // NEW
    val name: String = "",
    val contact: String = "",
    val purpose: String = "",
    val date: String = "",                 // Format: YYYY-MM-DD
    val startTime: String = "09:00",       // NEW - Format: HH:mm
    val endTime: String = "17:00",         // NEW - Format: HH:mm
    val status: String = "pending"
)
```

**Updated Booking Form Layout:**
```xml
<!-- Add to fragment_booking.xml after Purpose field -->
<com.google.android.material.textfield.TextInputLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="16dp"
    style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox">
    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/etStartTime"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="Start Time (HH:mm)"
        android:inputType="time" />
</com.google.android.material.textfield.TextInputLayout>

<com.google.android.material.textfield.TextInputLayout
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:layout_marginBottom="24dp"
    style="@style/Widget.MaterialComponents.TextInputLayout.OutlinedBox">
    <com.google.android.material.textfield.TextInputEditText
        android:id="@+id/etEndTime"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:hint="End Time (HH:mm)"
        android:inputType="time" />
</com.google.android.material.textfield.TextInputLayout>
```

---

## 📊 Files Summary

### Files That Exist ✅
```
app/src/main/java/com/github/sazid1462/simpleeventcalendar/
├── database/
│   ├── Announcement.kt ✅
│   ├── Booking.kt ⚠️ (needs userId field)
│   ├── Event.kt ✅
│   ├── EventDao.kt ✅
│   ├── EventFirebaseLiveData.kt ✅
│   ├── EventRoomDatabase.kt ⚠️ (needs Booking DAO)
│   ├── MaintenanceDao.kt ✅
│   └── MaintenanceItem.kt ✅
├── ui/
│   ├── MainActivity.kt ✅
│   ├── Constants.kt ✅
│   ├── AsyncRunner.kt ✅
│   ├── DateTimeObject.kt ✅
│   ├── adapters/
│   │   ├── EventBoardAdapter.kt ✅
│   │   └── MaintenanceAdapter.kt ✅
│   └── fragments/
│       ├── CalendarFragment.kt ✅
│       ├── BookingFragment.kt ⚠️ (needs transaction + userId)
│       ├── MaintenanceFragment.kt ✅
│       ├── EventBoardFragment.kt ✅
│       ├── BookedSlotsFragment.kt ⚠️ (needs userfiltering)
│       └── SignInAlertDialogFragment.kt ✅
├── AppExecutors.kt ✅
├── EventCalendarApp.kt ✅
└── EventRepository.kt ✅
```

### Files That Need to Be Created 📋
```
app/src/main/java/com/github/sazid1462/simpleeventcalendar/
├── ui/fragments/
│   ├── AdminFragment.kt (NEW - Phase 1)
│   └── NotificationFragment.kt (NEW - Phase 2, optional)
├── ui/adapters/
│   └── AdminBookingAdapter.kt (NEW - Phase 1)
├── services/
│   └── MyFirebaseMessagingService.kt (NEW - Phase 2)
└── utils/
    ├── ErrorHandler.kt (NEW - Phase 2)
    └── ValidationUtils.kt (NEW - Phase 2)

app/src/main/res/
├── layout/
│   ├── fragment_admin.xml (NEW - Phase 1)
│   ├── item_admin_booking.xml (NEW - Phase 1)
│   └── dialog_error.xml (NEW - Phase 2)
└── menu/
    └── bottom_nav_menu.xml (MODIFY - add admin)
```

---

## 🧪 Testing Checklist

- [ ] Calendar shows correct booked/free status
- [ ] Booking form validates all fields
- [ ] Cannot double-book same slot
- [ ] Maintenance pledge works
- [ ] Event board shows announcements
- [ ] Booked slots show only user's bookings (after fix)
- [ ] Sign in/out works
- [ ] Past bookings auto-cleanup works
- [ ] Offline mode works (after Phase 2)
- [ ] Notifications sent (after Phase 2)

---

## 🚀 Deployment Checklist

- [ ] All sensitive keys removed from code
- [ ] google-services.json configured
- [ ] Firebase Security Rules configured
- [ ] Android App Signing configured
- [ ] ProGuard rules configured
- [ ] All strings externalized to strings.xml
- [ ] Appropriate permissions in AndroidManifest.xml
- [ ] Error logging configured
- [ ] Analytics configured
- [ ] App tested on Android 8.0 (min) and 15 (target)

---

## 📞 Support & References

**Key Firebase Docs:**
- Firebase Realtime Database Transactions: https://firebase.google.com/docs/database/transactions
- Firebase Cloud Messaging: https://firebase.google.com/docs/cloud-messaging
- Room Persistence Library: https://developer.android.com/training/data-storage/room

**Project Files:**
- Project README: See `README.md`
- App Configuration: See `app/build.gradle`
- Firebase Config: See `app/google-services.json`

---

**Last Updated:** May 9, 2026  
**Overall Status:** 95% Complete ✅ - Ready for Phase 1 implementation

