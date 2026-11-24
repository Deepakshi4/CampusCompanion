package com.gna.campuscompanion.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gna.campuscompanion.data.models.EventRegistration
import com.gna.campuscompanion.databinding.ItemRegistrationTicketBinding

class EventRegistrationsAdapter(
    private var list: List<EventRegistration>,
    private val onCancelClick: (EventRegistration) -> Unit
) : RecyclerView.Adapter<EventRegistrationsAdapter.ViewHolder>() {

    fun updateList(newList: List<EventRegistration>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRegistrationTicketBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(private val binding: ItemRegistrationTicketBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: EventRegistration) {
            binding.tvTicketTitle.text = item.eventTitle
            binding.tvTicketDate.text = item.eventDate
            binding.tvTicketVenue.text = "Venue: ${item.eventVenue}"
            binding.tvAttendeeName.text = "Attendee: ${item.studentName} (${item.studentRollNo})"

            binding.btnCancelRegistration.setOnClickListener { onCancelClick(item) }
        }
    }
}
