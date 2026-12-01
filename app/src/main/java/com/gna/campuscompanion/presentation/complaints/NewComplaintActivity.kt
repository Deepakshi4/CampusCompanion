package com.gna.campuscompanion.presentation.complaints

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.models.Complaint
import com.gna.campuscompanion.data.repositories.ComplaintsRepository
import com.gna.campuscompanion.databinding.ActivityNewComplaintBinding
import kotlinx.coroutines.launch
import kotlin.random.Random

class NewComplaintActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNewComplaintBinding
    private lateinit var complaintsRepo: ComplaintsRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewComplaintBinding.inflate(layoutInflater)
        setContentView(binding.root)

        complaintsRepo = ComplaintsRepository()
        sessionManager = SessionManager(this)

        binding.newCompToolbar.setNavigationOnClickListener { finish() }

        binding.btnSubmitComplaint.setOnClickListener {
            val category = binding.etCategory.text.toString().trim().ifEmpty { "General" }
            val location = binding.etLocation.text.toString().trim()
            val description = binding.etDescription.text.toString().trim()

            if (location.isEmpty()) {
                binding.tilLocation.error = "Location is required"
                return@setOnClickListener
            }
            binding.tilLocation.error = null

            if (description.length < 10) {
                binding.tilDescription.error = "Description must be at least 10 characters"
                return@setOnClickListener
            }
            binding.tilDescription.error = null

            val user = sessionManager.getUser()
            val randomTicketNum = 1000 + Random.nextInt(9000)
            val trackingId = "GRV-2026-$randomTicketNum"

            val complaint = Complaint(
                id = "",
                trackingId = trackingId,
                userId = user.uid,
                studentName = user.fullName,
                studentDepartment = user.department,
                category = category,
                description = description,
                location = location,
                status = "submitted",
                submittedAt = System.currentTimeMillis()
            )

            binding.btnSubmitComplaint.isEnabled = false
            lifecycleScope.launch {
                val result = complaintsRepo.submitComplaint(complaint)
                if (result.isSuccess) {
                    Toast.makeText(
                        this@NewComplaintActivity,
                        "Grievance filed! Ticket: $trackingId",
                        Toast.LENGTH_LONG
                    ).show()
                    finish()
                } else {
                    binding.btnSubmitComplaint.isEnabled = true
                    val err = result.exceptionOrNull()?.message ?: "Failed to submit grievance"
                    Toast.makeText(this@NewComplaintActivity, err, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
