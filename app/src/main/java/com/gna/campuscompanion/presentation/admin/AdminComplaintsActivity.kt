package com.gna.campuscompanion.presentation.admin

import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.models.Complaint
import com.gna.campuscompanion.data.repositories.ComplaintsRepository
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

        loadComplaints()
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

        val rbReview = RadioButton(this).apply { text = "Under Review"; id = 1 }
        val rbProgress = RadioButton(this).apply { text = "In Progress (Maintenance Assigned)"; id = 2 }
        val rbResolved = RadioButton(this).apply { text = "Resolved"; id = 3 }
        val rbRejected = RadioButton(this).apply { text = "Closed / Rejected"; id = 4 }

        rgStatus.addView(rbReview)
        rgStatus.addView(rbProgress)
        rgStatus.addView(rbResolved)
        rgStatus.addView(rbRejected)

        when (complaint.status) {
            "under_review" -> rbReview.isChecked = true
            "in_progress" -> rbProgress.isChecked = true
            "resolved" -> rbResolved.isChecked = true
            "rejected" -> rbRejected.isChecked = true
            else -> rbProgress.isChecked = true
        }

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
                    1 -> "under_review"
                    2 -> "in_progress"
                    3 -> "resolved"
                    4 -> "rejected"
                    else -> "in_progress"
                }
                val remarks = etRemarks.text.toString().trim()

                lifecycleScope.launch {
                    complaintsRepo.updateComplaintStatus(complaint.id, newStatus, remarks)
                    Toast.makeText(this@AdminComplaintsActivity, "Ticket updated to ${newStatus.uppercase()}", Toast.LENGTH_SHORT).show()
                    loadComplaints()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
