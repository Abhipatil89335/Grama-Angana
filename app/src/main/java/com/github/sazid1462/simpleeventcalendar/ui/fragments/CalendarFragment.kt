package com.github.sazid1462.simpleeventcalendar.ui.fragments

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.github.sazid1462.simpleeventcalendar.R
import com.github.sazid1462.simpleeventcalendar.databinding.FragmentCalendarBinding
import com.github.sazid1462.simpleeventcalendar.database.Booking
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.kizitonwose.calendar.core.CalendarDay
import com.kizitonwose.calendar.core.DayPosition
import com.kizitonwose.calendar.core.firstDayOfWeekFromLocale
import com.kizitonwose.calendar.view.MonthDayBinder
import com.kizitonwose.calendar.view.ViewContainer
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import com.github.sazid1462.simpleeventcalendar.ui.FIREBASE_URL

class CalendarFragment : Fragment() {
    private var _binding: FragmentCalendarBinding? = null
    private val binding get() = _binding!!

    private var selectedDate: LocalDate? = null
    private val monthFormatter = DateTimeFormatter.ofPattern("MMM yyyy")
    
    private val bookingsMap = mutableMapOf<LocalDate, Booking>()
    private var currentFilter: String? = null // null means "All"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCalendarBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupCalendar()
        fetchBookings()
        setupFilters()

        binding.monthViewer.setOnClickListener {
            showMonthYearPicker()
        }
    }

    private fun setupFilters() {
        binding.btnFilterAll.setOnClickListener { 
            currentFilter = null
            binding.calendarView.notifyCalendarChanged()
        }
        binding.btnFilterBooked.setOnClickListener { 
            currentFilter = "booked"
            binding.calendarView.notifyCalendarChanged()
        }
        binding.btnFilterPending.setOnClickListener { 
            currentFilter = "pending"
            binding.calendarView.notifyCalendarChanged()
        }
        binding.btnFilterAvailable.setOnClickListener { 
            currentFilter = "available"
            binding.calendarView.notifyCalendarChanged()
        }
    }

    private fun showMonthYearPicker() {
        val currentMonth = YearMonth.now()
        val visibleMonth = binding.calendarView.findFirstVisibleMonth()?.yearMonth ?: currentMonth

        val dialog = android.app.DatePickerDialog(
            requireContext(),
            { _, year, month, _ ->
                val selectedMonth = YearMonth.of(year, month + 1)
                binding.calendarView.scrollToMonth(selectedMonth)
            },
            visibleMonth.year,
            visibleMonth.monthValue - 1,
            1
        )

        dialog.datePicker.minDate = System.currentTimeMillis()
        val calendar = java.util.Calendar.getInstance()
        calendar.add(java.util.Calendar.MONTH, 12)
        dialog.datePicker.maxDate = calendar.timeInMillis
        
        dialog.setTitle("Select Month and Year")
        dialog.show()
    }

    private fun fetchBookings() {
        val database = FirebaseDatabase.getInstance(FIREBASE_URL)
        val bookingsRef = database.getReference("bookings")

        bookingsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                bookingsMap.clear()
                for (data in snapshot.children) {
                    val booking = data.getValue(Booking::class.java)
                    if (booking != null && booking.date.isNotEmpty()) {
                        try {
                            val date = LocalDate.parse(booking.date)
                            bookingsMap[date] = booking
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                }
                binding.calendarView.notifyCalendarChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                if (context != null) {
                    Toast.makeText(context, "Failed to load bookings", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    private fun setupCalendar() {
        class DayViewContainer(view: View) : ViewContainer(view) {
            val textView = view.findViewById<TextView>(R.id.dayText)
            lateinit var day: CalendarDay

            init {
                view.setOnClickListener {
                    if (day.position == DayPosition.MonthDate) {
                        val oldDate = selectedDate
                        selectedDate = day.date
                        binding.calendarView.notifyDateChanged(day.date)
                        oldDate?.let { binding.calendarView.notifyDateChanged(it) }

                        val booking = bookingsMap[day.date]
                        showStatusDialog(day.date, booking)
                    }
                }
            }
        }

        binding.calendarView.dayBinder = object : MonthDayBinder<DayViewContainer> {
            override fun create(view: View) = DayViewContainer(view)
            override fun bind(container: DayViewContainer, data: CalendarDay) {
                container.day = data
                val textView = container.textView
                textView.text = data.date.dayOfMonth.toString()

                if (data.position == DayPosition.MonthDate) {
                    textView.visibility = View.VISIBLE
                    val booking = bookingsMap[data.date]
                    
                    // Filter logic
                    val shouldDim = currentFilter != null && when(currentFilter) {
                        "booked" -> booking?.status != "booked"
                        "pending" -> booking?.status != "pending"
                        "available" -> booking != null
                        else -> false
                    }

                    if (shouldDim) {
                        textView.alpha = 0.2f
                    } else {
                        textView.alpha = 1.0f
                    }

                    when {
                        booking?.status == "booked" -> {
                            textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorBookedText))
                            container.view.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.colorBooked))
                            textView.setTypeface(null, android.graphics.Typeface.BOLD)
                        }
                        booking?.status == "pending" -> {
                            textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorPendingText))
                            container.view.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.colorPending))
                            textView.setTypeface(null, android.graphics.Typeface.BOLD)
                        }
                        data.date == selectedDate -> {
                            textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.black))
                            container.view.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.colorSelected))
                            textView.setTypeface(null, android.graphics.Typeface.BOLD)
                        }
                        else -> {
                            textView.setTextColor(ContextCompat.getColor(requireContext(), R.color.colorFreeText))
                            container.view.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.colorFree))
                            textView.setTypeface(null, android.graphics.Typeface.NORMAL)
                        }
                    }
                } else {
                    textView.visibility = View.INVISIBLE
                }
            }
        }

        val currentMonth = YearMonth.now()
        val startMonth = currentMonth 
        val endMonth = currentMonth.plusMonths(12) 
        val firstDayOfWeek = firstDayOfWeekFromLocale()
        binding.calendarView.setup(startMonth, endMonth, firstDayOfWeek)
        binding.calendarView.scrollToMonth(currentMonth)

        binding.calendarView.monthScrollListener = { month ->
            binding.monthViewer.text = monthFormatter.format(month.yearMonth)
        }
    }

    private fun showStatusDialog(date: LocalDate, booking: Booking?) {
        val builder = AlertDialog.Builder(requireContext())
        val formattedDate = date.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
        
        if (booking != null) {
            val currentUser = FirebaseAuth.getInstance().currentUser
            val isMyBooking = currentUser != null && (booking.contact == currentUser.phoneNumber || booking.name == currentUser.displayName)

            builder.setTitle("Slot Status: ${booking.status.uppercase()}")
            val msg = if (isMyBooking) {
                "You have a ${booking.status} booking for $formattedDate."
            } else {
                "This slot is ${booking.status} for $formattedDate."
            }
            builder.setMessage(msg)
            
            if (isMyBooking) {
                builder.setNegativeButton("Cancel My Booking") { _, _ ->
                    cancelBooking(booking.id)
                }
            }
            builder.setPositiveButton("OK", null)
        } else {
            builder.setTitle("Slot Available!")
            builder.setMessage("The hall is FREE for $formattedDate. Would you like to book it?")
            builder.setPositiveButton("Book Now") { _, _ ->
                showCreateEventDialog(date.toString())
            }
            builder.setNegativeButton("No", null)
        }
        builder.create().show()
    }

    private fun cancelBooking(bookingId: String) {
        if (bookingId.isEmpty()) return
        
        AlertDialog.Builder(requireContext())
            .setTitle("Confirm Cancellation")
            .setMessage("Are you sure you want to cancel this booking request?")
            .setPositiveButton("Yes, Cancel") { _, _ ->
                val database = FirebaseDatabase.getInstance(FIREBASE_URL)
                database.getReference("bookings").child(bookingId).removeValue()
                    .addOnSuccessListener {
                        Toast.makeText(requireContext(), "Booking cancelled successfully", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(requireContext(), "Failed to cancel booking", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("No", null)
            .show()
    }

    fun showCreateEventDialog(date: String?) {
        val dialog = BookingFragment.newInstance(date ?: LocalDate.now().toString())
        dialog.show(parentFragmentManager, "BookingFragment")
    }

    fun refresh() {
        _binding?.calendarView?.notifyCalendarChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        @JvmStatic
        fun newInstance() = CalendarFragment()
    }
}