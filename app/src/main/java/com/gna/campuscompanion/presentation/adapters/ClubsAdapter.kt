package com.gna.campuscompanion.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.gna.campuscompanion.data.models.Club
import com.gna.campuscompanion.databinding.ItemClubBinding

class ClubsAdapter(
    private var list: List<Club>,
    private val onItemClick: (Club) -> Unit
) : RecyclerView.Adapter<ClubsAdapter.ViewHolder>() {

    fun updateList(newList: List<Club>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemClubBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(private val binding: ItemClubBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Club) {
            binding.tvClubName.text = item.name
            binding.tvClubCategory.text = "${item.category} Society"
            binding.tvClubAdvisor.text = "Advisor: ${item.facultyAdvisor}"

            if (item.logoUrl.isNotEmpty()) {
                Glide.with(binding.root.context)
                    .load(item.logoUrl)
                    .centerCrop()
                    .into(binding.ivClubLogo)
            }

            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
