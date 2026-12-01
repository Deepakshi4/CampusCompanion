package com.gna.campuscompanion.presentation.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gna.campuscompanion.data.models.Announcement
import com.gna.campuscompanion.databinding.ItemAnnouncementBinding
import com.gna.campuscompanion.utils.UiAnimations
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AnnouncementsAdapter(
    private var list: List<Announcement>,
    private val onItemClick: (Announcement) -> Unit
) : RecyclerView.Adapter<AnnouncementsAdapter.ViewHolder>() {

    fun updateList(newList: List<Announcement>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAnnouncementBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(private val binding: ItemAnnouncementBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Announcement) {
            binding.tvTitle.text = item.title
            binding.tvContent.text = item.content
            binding.tvCategory.text = item.category
            binding.tvAuthor.text = item.authorName
            binding.tvUrgentBadge.visibility = if (item.isUrgent) View.VISIBLE else View.GONE

            val style = UiAnimations.applyCategoryPill(binding.tvCategory, item.category, item.isUrgent)
            binding.viewAccentStrip.setBackgroundColor(style.accentColor)

            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
            binding.tvDate.text = sdf.format(Date(item.publishedAt))

            UiAnimations.applyPressScale(binding.root)
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
