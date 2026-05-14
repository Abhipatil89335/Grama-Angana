package com.github.sazid1462.simpleeventcalendar.ui.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.github.sazid1462.simpleeventcalendar.database.Announcement
import com.github.sazid1462.simpleeventcalendar.databinding.ItemEventBoardBinding

class EventBoardAdapter : RecyclerView.Adapter<EventBoardAdapter.EventBoardViewHolder>() {

    private var items: List<Announcement> = emptyList()

    @SuppressLint("NotifyDataSetChanged")
    fun submitList(newItems: List<Announcement>) {
        items = newItems
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventBoardViewHolder {
        val binding = ItemEventBoardBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EventBoardViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EventBoardViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    class EventBoardViewHolder(private val binding: ItemEventBoardBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Announcement) {
            binding.tvTitle.text = item.title
            binding.tvDate.text = item.date
            binding.tvDescription.text = item.description
        }
    }
}
