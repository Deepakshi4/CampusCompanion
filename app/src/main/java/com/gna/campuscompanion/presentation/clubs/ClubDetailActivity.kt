package com.gna.campuscompanion.presentation.clubs

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.gna.campuscompanion.databinding.ActivityClubDetailBinding

class ClubDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityClubDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClubDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        val name = intent.getStringExtra("name") ?: "Club"
        val desc = intent.getStringExtra("desc") ?: ""
        val category = intent.getStringExtra("category") ?: "Technical"
        val advisor = intent.getStringExtra("advisor") ?: ""
        val lead = intent.getStringExtra("lead") ?: ""
        val email = intent.getStringExtra("email") ?: ""
        val schedule = intent.getStringExtra("schedule") ?: ""
        val logo = intent.getStringExtra("logo") ?: ""

        binding.tvClubName.text = name
        binding.tvClubDescription.text = desc
        binding.tvClubCategory.text = "$category Society"
        binding.tvClubAdvisor.text = "Faculty Advisor: $advisor"
        binding.tvClubLead.text = "Student President: $lead"
        binding.tvMeetingSchedule.text = "Meetings: $schedule"

        if (logo.isNotEmpty()) {
            Glide.with(this)
                .load(logo)
                .centerCrop()
                .into(binding.ivClubLogo)
        }

        binding.btnContactClub.setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:$email")
                putExtra(Intent.EXTRA_SUBJECT, "Inquiry: $name — GNA University")
            }
            try {
                startActivity(emailIntent)
            } catch (e: Exception) {
                // Ignore if no email client
            }
        }
    }
}
