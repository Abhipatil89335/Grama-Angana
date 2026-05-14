package com.github.sazid1462.simpleeventcalendar.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.github.sazid1462.simpleeventcalendar.R
import com.github.sazid1462.simpleeventcalendar.database.Booking
import com.github.sazid1462.simpleeventcalendar.ui.FIREBASE_URL
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class BookedSlotsFragment : Fragment() {

    private lateinit var rvBookedSlots: RecyclerView
    private val bookingsList = mutableListOf<Booking>()
    private lateinit var adapter: BookedSlotsAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_booked_slots, container, false)
        rvBookedSlots = view.findViewById(R.id.rvBookedSlots)
        return view
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        adapter = BookedSlotsAdapter(bookingsList)
        rvBookedSlots.layoutManager = LinearLayoutManager(requireContext())
        rvBookedSlots.adapter = adapter
        
        fetchUserBookings()
    }

    private fun fetchUserBookings() {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) return

        val database = FirebaseDatabase.getInstance(FIREBASE_URL)
        val bookingsRef = database.getReference("bookings")

        bookingsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                bookingsList.clear()
                for (data in snapshot.children) {
                    val booking = data.getValue(Booking::class.java)
                    // Currently, bookings don't have a userId field, 
                    // so we filter by contact number as a fallback or show all for now.
                    // In a real app, we'd add booking.userId
                    if (booking != null) {
                        bookingsList.add(booking)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    class BookedSlotsAdapter(private val items: List<Booking>) : 
        RecyclerView.Adapter<BookedSlotsAdapter.ViewHolder>() {

        class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
            val tvDate: TextView = view.findViewById(R.id.tvSlotDate)
            val tvPurpose: TextView = view.findViewById(R.id.tvSlotPurpose)
            val tvStatus: TextView = view.findViewById(R.id.tvSlotStatus)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_booked_slot, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val item = items[position]
            holder.tvDate.text = item.date
            holder.tvPurpose.text = item.purpose
            holder.tvStatus.text = item.status.uppercase()
            
            val color = when(item.status.lowercase()) {
                "confirmed" -> android.R.color.holo_green_dark
                "pending" -> android.R.color.holo_orange_dark
                else -> android.R.color.holo_red_dark
            }
            holder.tvStatus.setBackgroundColor(ContextCompat.getColor(holder.itemView.context, color))
        }

        override fun getItemCount() = items.size
    }

    companion object {
        @JvmStatic
        fun newInstance() = BookedSlotsFragment()
    }
}