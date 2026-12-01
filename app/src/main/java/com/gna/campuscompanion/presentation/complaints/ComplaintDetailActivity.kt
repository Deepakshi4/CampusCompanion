package com.gna.campuscompanion.presentation.complaints

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.gna.campuscompanion.R
import com.gna.campuscompanion.databinding.ActivityComplaintDetailBinding

class ComplaintDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val trackingId = intent.getStringExtra("trackingId") ?: "Ticket"
        val category = intent.getStringExtra("category") ?: "General"
        val location = intent.getStringExtra("location") ?: ""
        val desc = intent.getStringExtra("desc") ?: ""
        val status = intent.getStringExtra("status") ?: "submitted"
        val remarks = intent.getStringExtra("remarks") ?: ""

        binding.tvTrackingId.text = "Ticket #$trackingId"
        binding.tvCategoryLocation.text = "Category: $category • Location: $location"
        binding.tvDescription.text = desc

        if (remarks.isNotEmpty()) {
            binding.cardAdminRemarks.visibility = View.VISIBLE
            binding.tvAdminRemarks.text = remarks
        } else {
            binding.cardAdminRemarks.visibility = View.GONE
        }

        updateTimeline(status)
    }

    private fun updateTimeline(status: String) {
        val activeBg = ContextCompat.getDrawable(this, R.drawable.bg_quick_action)
        val textPrimary = ContextCompat.getColor(this, R.color.text_primary)

        when (status.lowercase()) {
            "submitted" -> {
                binding.dotSubmitted.background = activeBg
                binding.txtSubmitted.setTextColor(textPrimary)
            }
            "under_review" -> {
                binding.dotSubmitted.background = activeBg
                binding.dotReview.background = activeBg
                binding.txtReview.setTextColor(textPrimary)
            }
            "in_progress" -> {
                binding.dotSubmitted.background = activeBg
                binding.dotReview.background = activeBg
                binding.dotProgress.background = activeBg
                binding.txtProgress.setTextColor(textPrimary)
            }
            "resolved" -> {
                binding.dotSubmitted.background = activeBg
                binding.dotReview.background = activeBg
                binding.dotProgress.background = activeBg
                binding.dotResolved.background = activeBg
                binding.txtResolved.setTextColor(textPrimary)
            }
            "rejected" -> {
                binding.dotSubmitted.background = activeBg
                binding.dotReview.background = activeBg
                binding.dotResolved.background = ContextCompat.getDrawable(this, R.drawable.bg_squircle_red)
                binding.txtResolved.text = "4. Closed / Rejected by Admin"
                binding.txtResolved.setTextColor(ContextCompat.getColor(this, R.color.status_urgent))
            }
        }
    }
}
