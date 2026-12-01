package com.gna.campuscompanion.presentation.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.gna.campuscompanion.data.models.AcademicResource
import com.gna.campuscompanion.databinding.ItemAcademicResourceBinding
import com.gna.campuscompanion.utils.UiAnimations

class AcademicResourcesAdapter(
    private var list: List<AcademicResource>,
    private val onDownloadClick: (AcademicResource) -> Unit
) : RecyclerView.Adapter<AcademicResourcesAdapter.ViewHolder>() {

    fun updateList(newList: List<AcademicResource>) {
        list = newList
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAcademicResourceBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class ViewHolder(private val binding: ItemAcademicResourceBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: AcademicResource) {
            binding.tvResourceTitle.text = item.title
            binding.tvResourceCourse.text = "${item.course} • Sem ${item.semester}"
            binding.tvResourceFormat.text = "${item.fileType} • ${item.fileSize}"
            binding.tvResourceUploader.text = "By ${item.uploadedByName}"

            UiAnimations.applyPressScale(binding.root)
            binding.btnDownloadResource.setOnClickListener { onDownloadClick(item) }
            binding.root.setOnClickListener { onDownloadClick(item) }
        }
    }
}
