package com.gna.campuscompanion.presentation.adapters

import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.gna.campuscompanion.R
import com.gna.campuscompanion.data.models.Event
import com.gna.campuscompanion.databinding.ItemEventBinding
import com.gna.campuscompanion.utils.UiAnimations

class EventsAdapter(
    private var list: List<Event>,
    private val isCarousel: Boolean = false,
    private val onItemClick: (Event) -> Unit
) : RecyclerView.Adapter<EventsAdapter.ViewHolder>() {

    fun updateList(newList: List<Event>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemEventBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        if (isCarousel) {
            val density = parent.context.resources.displayMetrics.density
            val lp = RecyclerView.LayoutParams((304 * density).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
            val marginH = (8 * density).toInt()
            val marginV = (6 * density).toInt()
            lp.setMargins(marginH, marginV, marginH, marginV)
            binding.root.layoutParams = lp
        }
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(private val binding: ItemEventBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: Event) {
            val ctx = binding.root.context
            binding.tvEventTitle.text = item.title
            binding.tvEventCategory.text = item.category
            binding.tvEventDate.text = "${item.eventDate} • ${item.startTime}"
            binding.tvEventVenue.text = item.venue

            UiAnimations.applyCategoryPill(binding.tvEventCategory, item.category)

            val capacity = item.capacity.coerceAtLeast(1)
            val spotsLeft = (capacity - item.registeredCount).coerceAtLeast(0)
            val fillPercent = ((item.registeredCount * 100f) / capacity).toInt().coerceIn(0, 100)
            val isFull = spotsLeft == 0

            binding.pbSeatCapacity.progress = fillPercent
            val indicatorColor = when {
                isFull -> ContextCompat.getColor(ctx, R.color.status_urgent)
                fillPercent >= 80 -> ContextCompat.getColor(ctx, R.color.status_warning)
                else -> ContextCompat.getColor(ctx, R.color.brand_accent)
            }
            binding.pbSeatCapacity.setIndicatorColor(indicatorColor)

            binding.tvSeatInfo.text = if (isFull) {
                "Sold out • ${item.registeredCount}/$capacity"
            } else {
                "$spotsLeft spots left • ${item.registeredCount}/$capacity"
            }
            binding.tvSeatInfo.setTextColor(indicatorColor)

            if (item.bannerImageUrl.isNotEmpty()) {
                Glide.with(ctx)
                    .load(item.bannerImageUrl)
                    .centerCrop()
                    .into(binding.ivEventBanner)
            } else {
                binding.ivEventBanner.setImageDrawable(null)
            }

            binding.btnEventAction.text = if (isFull) "Full" else "Reserve"
            binding.btnEventAction.backgroundTintList = ColorStateList.valueOf(
                ContextCompat.getColor(ctx, if (isFull) R.color.text_tertiary else R.color.brand_primary)
            )

            UiAnimations.applyPressScale(binding.root)
            binding.btnEventAction.setOnClickListener { onItemClick(item) }
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }
}
