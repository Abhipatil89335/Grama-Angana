package com.github.sazid1462.simpleeventcalendar.ui.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.github.sazid1462.simpleeventcalendar.database.MaintenanceItem
import com.github.sazid1462.simpleeventcalendar.databinding.ItemMaintenanceBinding

class MaintenanceAdapter(private val onPledgeClick: (MaintenanceItem) -> Unit) : RecyclerView.Adapter<MaintenanceAdapter.MaintenanceViewHolder>() {

    private var items: List<MaintenanceItem> = emptyList()

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newItems: List<MaintenanceItem>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MaintenanceViewHolder {
        val binding = ItemMaintenanceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MaintenanceViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MaintenanceViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item)
        holder.itemView.findViewById<android.view.View>(com.github.sazid1462.simpleeventcalendar.R.id.btnPledge).setOnClickListener {
            onPledgeClick(item)
        }
    }

    override fun getItemCount(): Int = items.size

    class MaintenanceViewHolder(private val binding: ItemMaintenanceBinding) : RecyclerView.ViewHolder(binding.root) {
        @SuppressLint("SetTextI18n")
        fun bind(item: MaintenanceItem) {
            binding.tvTitle.text = item.title
            binding.progressBar.max = item.targetAmount
            binding.progressBar.progress = item.currentAmount
            binding.tvProgress.text = "₹${item.currentAmount} / ₹${item.targetAmount}"
        }
    }
}
