package com.gna.campuscompanion.presentation.lostfound

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.models.LostFoundItem
import com.gna.campuscompanion.data.repositories.LostFoundRepository
import com.gna.campuscompanion.databinding.ActivityReportItemBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ReportItemActivity : AppCompatActivity() {

    private lateinit var binding: ActivityReportItemBinding
    private lateinit var lostFoundRepo: LostFoundRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityReportItemBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lostFoundRepo = LostFoundRepository()
        sessionManager = SessionManager(this)

        binding.reportToolbar.setNavigationOnClickListener { finish() }

        binding.btnSubmitReport.setOnClickListener {
            val title = binding.etTitle.text.toString().trim()
            val category = binding.etCategory.text.toString().trim().ifEmpty { "General" }
            val location = binding.etLocation.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()
            val type = if (binding.rbLost.isChecked) "lost" else "found"

            if (title.isEmpty()) {
                binding.tilTitle.error = "Title is required"
                return@setOnClickListener
            }
            binding.tilTitle.error = null

            if (location.isEmpty()) {
                binding.tilLocation.error = "Location is required"
                return@setOnClickListener
            }
            binding.tilLocation.error = null

            val user = sessionManager.getUser()
            val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())

            val item = LostFoundItem(
                id = "",
                title = title,
                description = description,
                type = type,
                category = category,
                location = location,
                dateReported = sdf.format(Date()),
                reportedByUserId = user.uid,
                reporterName = user.fullName,
                status = "open",
                createdAt = System.currentTimeMillis()
            )

            binding.btnSubmitReport.isEnabled = false
            lifecycleScope.launch {
                val result = lostFoundRepo.reportItem(item)
                if (result.isSuccess) {
                    Toast.makeText(
                        this@ReportItemActivity,
                        "Item listing published successfully!",
                        Toast.LENGTH_SHORT
                    ).show()
                    finish()
                } else {
                    binding.btnSubmitReport.isEnabled = true
                    val err = result.exceptionOrNull()?.message ?: "Failed to publish listing"
                    Toast.makeText(this@ReportItemActivity, err, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
