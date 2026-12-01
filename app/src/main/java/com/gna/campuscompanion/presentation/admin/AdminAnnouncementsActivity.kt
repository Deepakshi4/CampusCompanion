package com.gna.campuscompanion.presentation.admin

import android.os.Bundle
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.models.Announcement
import com.gna.campuscompanion.data.repositories.AnnouncementsRepository
import com.gna.campuscompanion.data.sample.DataSeeder
import com.gna.campuscompanion.databinding.ActivityAdminAnnouncementsBinding
import com.gna.campuscompanion.presentation.adapters.AnnouncementsAdapter
import kotlinx.coroutines.launch

class AdminAnnouncementsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminAnnouncementsBinding
    private val anncRepo = AnnouncementsRepository()
    private lateinit var adapter: AnnouncementsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminAnnouncementsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarAdminAnnc.setNavigationOnClickListener { finish() }

        adapter = AnnouncementsAdapter(emptyList()) { annc ->
            showDeleteConfirmDialog(annc)
        }
        binding.rvAdminAnnc.layoutManager = LinearLayoutManager(this)
        binding.rvAdminAnnc.adapter = adapter

        binding.fabNewAnnc.setOnClickListener {
            showCreateAnnouncementDialog()
        }

        lifecycleScope.launch {
            DataSeeder(SessionManager(this@AdminAnnouncementsActivity)).seedInitialDataIfNeeded()
            loadAnnouncements()
        }
    }

    private fun loadAnnouncements() {
        lifecycleScope.launch {
            val result = anncRepo.getAnnouncements()
            adapter.updateList(result.getOrDefault(emptyList()))
        }
    }

    private fun showCreateAnnouncementDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 24)
        }

        val etTitle = EditText(this).apply { hint = "Circular Title" }
        val etCategory = EditText(this).apply { hint = "Category (Academic, Examination, Placement)" }
        val etContent = EditText(this).apply { hint = "Announcement Body Content" }
        val cbUrgent = CheckBox(this).apply { text = "Mark as URGENT Alert (Top Banner)" }

        layout.addView(etTitle)
        layout.addView(etCategory)
        layout.addView(etContent)
        layout.addView(cbUrgent)

        AlertDialog.Builder(this)
            .setTitle("Post Official Circular")
            .setView(layout)
            .setPositiveButton("Publish") { _, _ ->
                val title = etTitle.text.toString().trim()
                val category = etCategory.text.toString().trim().ifEmpty { "General" }
                val content = etContent.text.toString().trim()
                val isUrgent = cbUrgent.isChecked

                if (title.isNotEmpty() && content.isNotEmpty()) {
                    val annc = Announcement(
                        title = title,
                        category = category,
                        content = content,
                        isUrgent = isUrgent,
                        publishedAt = System.currentTimeMillis()
                    )
                    lifecycleScope.launch {
                        val result = anncRepo.createAnnouncement(annc)
                        if (result.isSuccess) {
                            Toast.makeText(this@AdminAnnouncementsActivity, "Circular published successfully!", Toast.LENGTH_SHORT).show()
                            loadAnnouncements()
                        } else {
                            val err = result.exceptionOrNull()?.message ?: "Failed to publish circular"
                            Toast.makeText(this@AdminAnnouncementsActivity, "Publish failed: $err", Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    Toast.makeText(this, "Title and body are required.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showDeleteConfirmDialog(annc: Announcement) {
        AlertDialog.Builder(this)
            .setTitle("Manage Circular")
            .setMessage("Title: ${annc.title}\n\nDo you want to delete this announcement from the campus portal?")
            .setPositiveButton("Delete Notice") { _, _ ->
                lifecycleScope.launch {
                    val result = anncRepo.deleteAnnouncement(annc.id)
                    if (result.isSuccess) {
                        Toast.makeText(this@AdminAnnouncementsActivity, "Notice removed.", Toast.LENGTH_SHORT).show()
                        loadAnnouncements()
                    } else {
                        val err = result.exceptionOrNull()?.message ?: "Permission denied or network error"
                        Toast.makeText(this@AdminAnnouncementsActivity, "Could not remove notice: $err", Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }
}
