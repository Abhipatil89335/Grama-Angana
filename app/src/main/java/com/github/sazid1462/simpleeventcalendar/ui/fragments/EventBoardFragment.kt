package com.github.sazid1462.simpleeventcalendar.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.sazid1462.simpleeventcalendar.databinding.FragmentEventBoardBinding

import androidx.recyclerview.widget.LinearLayoutManager
import com.github.sazid1462.simpleeventcalendar.database.Announcement
import com.github.sazid1462.simpleeventcalendar.ui.adapters.EventBoardAdapter
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import android.widget.Toast
import com.github.sazid1462.simpleeventcalendar.ui.FIREBASE_URL

class EventBoardFragment : Fragment() {
    private var _binding: FragmentEventBoardBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: EventBoardAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventBoardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        adapter = EventBoardAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter

        // Fetch announcements from Firebase
        val database = FirebaseDatabase.getInstance(FIREBASE_URL)
        val announcementsRef = database.getReference("announcements")

        announcementsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Announcement>()
                for (data in snapshot.children) {
                    val announcement = data.getValue(Announcement::class.java)
                    if (announcement != null) {
                        list.add(announcement)
                    }
                }
                
                // Add some dummy data if empty for demonstration
                if (list.isEmpty()) {
                    list.add(Announcement("1", "Village Assembly Meeting", "12 Oct 2023", "Please join us for the monthly village assembly meeting to discuss the upcoming harvest festival preparations."))
                    list.add(Announcement("2", "Water Supply Schedule", "15 Oct 2023", "Water will be supplied to the north sector from 8 AM to 10 AM starting next week."))
                }
                
                adapter.submitList(list)
            }

            override fun onCancelled(error: DatabaseError) {
                if (context != null) {
                    Toast.makeText(context, "Failed to load announcements.", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        @JvmStatic
        fun newInstance() = EventBoardFragment()
    }
}
