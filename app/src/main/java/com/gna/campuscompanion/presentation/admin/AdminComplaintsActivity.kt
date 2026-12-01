package com.gna.campuscompanion.presentation.admin

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.models.Complaint
import com.gna.campuscompanion.data.repositories.ComplaintsRepository
import com.gna.campuscompanion.data.sample.DataSeeder
import com.gna.campuscompanion.databinding.ActivityAdminComplaintsBinding
import com.gna.campuscompanion.presentation.adapters.ComplaintsAdapter
import kotlinx.coroutines.launch

class AdminComplaintsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminComplaintsBinding
    private val complaintsRepo = ComplaintsRepository()
    private lateinit var adapter: ComplaintsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminComplaintsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarAdminComplaints.setNavigationOnClickListener { finish() }

        adapter = ComplaintsAdapter(emptyList()) { complaint ->
            showUpdateStatusDialog(complaint)
        }
        binding.rvAdminComplaints.layoutManager = LinearLayoutManager(this)
        binding.rvAdminComplaints.adapter = adapter

        lifecycleScope.launch {
            DataSeeder(SessionManager(this@AdminComplaintsActivity)).seedInitialDataIfNeeded()
            loadComplaints()
        }
    }

    private fun loadComplaints() {
        lifecycleScope.launch {
            val result = complaintsRepo.getAllComplaints()
            adapter.updateList(result.getOrDefault(emptyList()))
        }
    }

    private fun showUpdateStatusDialog(complaint: Complaint) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 24)
        }

        val rgStatus = RadioGroup(this).apply {
            orientation = RadioGroup.VERTICAL
        }

        val rbReview = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Under Review"
        }
        val rbProgress = RadioButton(this).apply {
            id = View.generateViewId()
            text = "In Progress (Maintenance Assigned)"
        }
        val rbResolved = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Resolved"
        }
        val rbRejected = RadioButton(this).apply {
            id = View.generateViewId()
            text = "Closed / Rejected"
        }

        rgStatus.addView(rbReview)
        rgStatus.addView(rbProgress)
        rgStatus.addView(rbResolved)
        rgStatus.addView(rbRejected)

        val initialCheckId = when (complaint.status.lowercase()) {
            "under_review" -> rbReview.id
            "in_progress" -> rbProgress.id
            "resolved" -> rbResolved.id
            "rejected" -> rbRejected.id
            else -> rbReview.id
        }
        rgStatus.check(initialCheckId)

        val etRemarks = EditText(this).apply {
            hint = "Official Admin Disposition Remarks"
            setText(complaint.adminRemarks)
        }

        layout.addView(rgStatus)
        layout.addView(etRemarks)

        AlertDialog.Builder(this)
            .setTitle("Update Status: ${complaint.trackingId}")
            .setMessage("Student: ${complaint.studentName}\nLocation: ${complaint.location}\nIssue: ${complaint.description}")
            .setView(layout)
            .setPositiveButton("Update Status") { _, _ ->
                val newStatus = when (rgStatus.checkedRadioButtonId) {
                    rbReview.id -> "under_review"
                    rbProgress.id -> "in_progress"
                    rbResolved.id -> "resolved"
                    rbRejected.id -> "rejected"
                    else -> "under_review"
                }
                val remarks = etRemarks.text.toString().trim()

                lifecycleScope.launch {
                    val result = complaintsRepo.updateComplaintStatus(complaint.id, newStatus, remarks)
                    if (result.isSuccess) {
                        val label = newStatus.replace("_", " ").replaceFirstChar { it.uppercase() }
                        Toast.makeText(
                            this@AdminComplaintsActivity,
                            "Ticket updated to $label",
                            Toast.LENGTH_SHORT
                        ).show()
                        loadComplaints()
                    } else {
                        val err = result.exceptionOrNull()?.message ?: "Permission denied or network error"
                        Toast.makeText(
                            this@AdminComplaintsActivity,
                            "Failed to update ticket: $err",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
