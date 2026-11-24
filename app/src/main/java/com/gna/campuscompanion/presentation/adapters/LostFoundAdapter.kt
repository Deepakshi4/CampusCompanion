package com.gna.campuscompanion.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gna.campuscompanion.data.models.LostFoundItem
import com.gna.campuscompanion.databinding.ItemLostFoundBinding

class LostFoundAdapter(
    private var list: List<LostFoundItem>,
    private val onItemClick: (LostFoundItem) -> Unit
) : RecyclerView.Adapter<LostFoundAdapter.ViewHolder>() {

    fun updateList(newList: List<LostFoundItem>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemLostFoundBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(private val binding: ItemLostFoundBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: LostFoundItem) {
            binding.tvItemTitle.text = item.title
            binding.tvCategoryTag.text = item.category
            binding.tvItemLocation.text = "Location: ${item.location}"
            binding.tvItemDate.text = "Reported on: ${item.dateReported}"
            binding.tvTypeBadge.text = item.type.uppercase()
            binding.tvStatus.text = if (item.status == "open") "Open Listing" else "Resolved"

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
