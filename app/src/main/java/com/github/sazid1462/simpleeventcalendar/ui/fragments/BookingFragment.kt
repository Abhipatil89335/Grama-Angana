package com.github.sazid1462.simpleeventcalendar.ui.fragments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.github.sazid1462.simpleeventcalendar.databinding.FragmentBookingBinding
import com.google.firebase.database.FirebaseDatabase

import com.github.sazid1462.simpleeventcalendar.database.Booking

class BookingFragment : DialogFragment() {
    private var _binding: FragmentBookingBinding? = null
    private val binding get() = _binding!!
    private var selectedDate: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedDate = arguments?.getString(ARG_DATE)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentBookingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        binding.btnSubmit.setOnClickListener {
            val name = binding.etName.text.toString()
            val contact = binding.etContact.text.toString()
            val purpose = binding.etPurpose.text.toString()

            if (name.isBlank() || contact.isBlank() || purpose.isBlank()) {
                Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val database = FirebaseDatabase.getInstance()
            val bookingsRef = database.getReference("bookings")
            val newBookingRef = bookingsRef.push()
            
            val booking = Booking(
                id = newBookingRef.key ?: "",
                name = name,
                contact = contact,
                purpose = purpose,
                date = selectedDate ?: "",
                status = "pending"
            )

            newBookingRef.setValue(booking).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(requireContext(), "Booking Request Submitted", Toast.LENGTH_SHORT).show()
                    sendSMSConfirmation(contact, "Grama-Angana: Booking request for $name on $selectedDate for $purpose has been submitted.")
                    dismiss()
                } else {
                    Toast.makeText(requireContext(), "Failed to submit. Try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun sendSMSConfirmation(phoneNumber: String, message: String) {
        try {
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("smsto:$phoneNumber")
                putExtra("sms_body", message)
            }
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(requireContext(), "Could not open SMS app", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_DATE = "arg_date"
        fun newInstance(date: String) = BookingFragment().apply {
            arguments = Bundle().apply {
                putString(ARG_DATE, date)
            }
        }
    }
}
