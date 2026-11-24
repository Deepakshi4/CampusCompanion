package com.gna.campuscompanion.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gna.campuscompanion.data.models.Complaint
import com.gna.campuscompanion.databinding.ItemComplaintBinding

class ComplaintsAdapter(
    private var list: List<Complaint>,
    private val onItemClick: (Complaint) -> Unit
) : RecyclerView.Adapter<ComplaintsAdapter.ViewHolder>() {

    fun updateList(newList: List<Complaint>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemComplaintBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(private val binding: ItemComplaintBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Complaint) {
            binding.tvTrackingId.text = item.trackingId
            binding.tvComplaintCategory.text = "Category: ${item.category} • ${item.location}"
            binding.tvComplaintDesc.text = item.description
            binding.tvComplaintStatus.text = item.status.replace("_", " ").uppercase()

            if (item.adminRemarks.isNotEmpty()) {
                binding.tvAdminRemarksSnippet.visibility = View.VISIBLE
                binding.tvAdminRemarksSnippet.text = "Admin: ${item.adminRemarks}"
            } else {
                binding.tvAdminRemarksSnippet.visibility = View.GONE
            }

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
