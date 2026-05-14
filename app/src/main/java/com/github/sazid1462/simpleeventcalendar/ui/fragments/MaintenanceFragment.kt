package com.github.sazid1462.simpleeventcalendar.ui.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.github.sazid1462.simpleeventcalendar.databinding.FragmentMaintenanceBinding

import androidx.recyclerview.widget.LinearLayoutManager
import com.github.sazid1462.simpleeventcalendar.database.EventRoomDatabase
import com.github.sazid1462.simpleeventcalendar.database.MaintenanceItem
import com.github.sazid1462.simpleeventcalendar.ui.adapters.MaintenanceAdapter
import kotlin.concurrent.thread

class MaintenanceFragment : Fragment() {
    private var _binding: FragmentMaintenanceBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: MaintenanceAdapter
    private lateinit var database: EventRoomDatabase

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMaintenanceBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        database = EventRoomDatabase.getInstance(requireContext(), null)

        adapter = MaintenanceAdapter { item ->
            showPledgeDialog(item)
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        
        // Use a permanent observer
        database.maintenanceDao().getAllItems().observe(viewLifecycleOwner) { items ->
            if (items != null) {
                adapter.submitList(items)
            }
        }

        // Add default items if none exist
        thread {
            val dao = database.maintenanceDao()
            val existing = dao.getAllItemsList()
            if (existing.isEmpty()) {
                dao.insert(MaintenanceItem(title = "Chairs", targetAmount = 5000, currentAmount = 0))
                dao.insert(MaintenanceItem(title = "Tables", targetAmount = 3000, currentAmount = 0))
                dao.insert(MaintenanceItem(title = "Spoons", targetAmount = 500, currentAmount = 0))
                dao.insert(MaintenanceItem(title = "Jugs", targetAmount = 1000, currentAmount = 0))
                dao.insert(MaintenanceItem(title = "Buckets", targetAmount = 1500, currentAmount = 0))
                dao.insert(MaintenanceItem(title = "Fix Hall Roof", targetAmount = 5000, currentAmount = 1200))
            }
        }
    }

    private fun showPledgeDialog(item: MaintenanceItem) {
        val input = android.widget.EditText(requireContext())
        input.inputType = android.text.InputType.TYPE_CLASS_NUMBER
        input.hint = "Enter amount to pledge"

        android.app.AlertDialog.Builder(requireContext())
            .setTitle("Pledge Support for ${item.title}")
            .setView(input)
            .setPositiveButton("Pledge") { _, _ ->
                val amount = input.text.toString().toIntOrNull() ?: 0
                if (amount > 0) {
                    thread {
                        database.maintenanceDao().pledgeAmount(item.id, amount)
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        @JvmStatic
        fun newInstance() = MaintenanceFragment()
    }
}
