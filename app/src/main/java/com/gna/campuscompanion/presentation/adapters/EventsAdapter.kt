package com.gna.campuscompanion.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.gna.campuscompanion.data.models.Event
import com.gna.campuscompanion.databinding.ItemEventBinding

class EventsAdapter(
    private var list: List<Event>,
    private val onItemClick: (Event) -> Unit
) : RecyclerView.Adapter<EventsAdapter.ViewHolder>() {

    fun updateList(newList: List<Event>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(private val binding: ItemEventBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Event) {
            binding.tvEventTitle.text = item.title
            binding.tvEventCategory.text = item.category
            binding.tvEventDate.text = "${item.eventDate} • ${item.startTime}"
            binding.tvEventVenue.text = item.venue
            binding.tvSeatInfo.text = "${item.registeredCount} / ${item.capacity} Seats Reserved"

            if (item.bannerImageUrl.isNotEmpty()) {
                Glide.with(binding.root.context)
                    .load(item.bannerImageUrl)
                    .centerCrop()
                    .into(binding.ivEventBanner)
            }

            val isFull = item.registeredCount >= item.capacity
            binding.btnEventAction.text = if (isFull) "Full" else "View Details"

            binding.btnEventAction.setOnClickListener { onItemClick(item) }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
