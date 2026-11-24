package com.gna.campuscompanion.presentation.announcements

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.gna.campuscompanion.databinding.ActivityAnnouncementDetailBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AnnouncementDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnnouncementDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAnnouncementDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val title = intent.getStringExtra("title") ?: "Announcement"
        val content = intent.getStringExtra("content") ?: ""
        val category = intent.getStringExtra("category") ?: "General"
        val author = intent.getStringExtra("author") ?: "GNA Administration"
        val dateMillis = intent.getLongExtra("date", System.currentTimeMillis())
        val attachment = intent.getStringExtra("attachment") ?: ""
        val isUrgent = intent.getBooleanExtra("isUrgent", false)

        binding.tvDetailTitle.text = title
        binding.tvDetailContent.text = content
        binding.tvDetailCategory.text = category
        binding.tvDetailAuthor.text = "Published by: $author"

        val sdf = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault())
        binding.tvDetailDate.text = sdf.format(Date(dateMillis))

        binding.tvDetailUrgentBadge.visibility = if (isUrgent) View.VISIBLE else View.GONE

        if (attachment.isNotEmpty()) {
            binding.btnViewAttachment.visibility = View.VISIBLE
            binding.btnViewAttachment.setOnClickListener {
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(attachment))
                    startActivity(browserIntent)
                } catch (e: Exception) {
                    Toast.makeText(this, "Opening circular...", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
