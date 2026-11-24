package com.gna.campuscompanion.presentation.adapters

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gna.campuscompanion.data.models.CampusLocation
import com.gna.campuscompanion.databinding.ItemCampusLocationBinding

class CampusLocationsAdapter(
    private var list: List<CampusLocation>,
    private val onNavigateClick: (CampusLocation) -> Unit
) : RecyclerView.Adapter<CampusLocationsAdapter.ViewHolder>() {

    fun updateList(newList: List<CampusLocation>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCampusLocationBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(private val binding: ItemCampusLocationBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CampusLocation) {
            binding.tvLocationName.text = item.name
            binding.tvLocationCategory.text = item.category
            binding.tvFloorInfo.text = "${item.block} • ${item.floorInfo}"
            binding.tvLocationDesc.text = item.description
            binding.tvOperatingHours.text = item.operatingHours

            binding.btnNavigateMap.setOnClickListener {
                onNavigateClick(item)
            }
        }
    }
}
