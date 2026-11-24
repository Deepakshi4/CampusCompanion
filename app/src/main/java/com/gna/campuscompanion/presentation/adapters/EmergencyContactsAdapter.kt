package com.gna.campuscompanion.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gna.campuscompanion.data.models.EmergencyContact
import com.gna.campuscompanion.databinding.ItemEmergencyContactBinding

class EmergencyContactsAdapter(
    private var list: List<EmergencyContact>,
    private val onCallClick: (EmergencyContact) -> Unit
) : RecyclerView.Adapter<EmergencyContactsAdapter.ViewHolder>() {

    fun updateList(newList: List<EmergencyContact>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEmergencyContactBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(private val binding: ItemEmergencyContactBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: EmergencyContact) {
            binding.tvEmergencyTitle.text = item.title
            binding.tvEmergencyCategory.text = item.availability
            binding.tvEmergencyLocation.text = item.location
            binding.tvPhoneNumber.text = item.phoneNumber

            binding.btnCall.setOnClickListener { onCallClick(item) }
        }
    }
}
