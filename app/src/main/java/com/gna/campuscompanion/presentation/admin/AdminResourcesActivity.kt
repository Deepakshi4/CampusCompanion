package com.gna.campuscompanion.presentation.admin

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.models.AcademicResource
import com.gna.campuscompanion.data.repositories.AcademicRepository
import com.gna.campuscompanion.data.sample.DataSeeder
import com.gna.campuscompanion.databinding.ActivityAdminResourcesBinding
import com.gna.campuscompanion.presentation.adapters.AcademicResourcesAdapter
import kotlinx.coroutines.launch

class AdminResourcesActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminResourcesBinding
    private val resourcesRepo = AcademicRepository()
    private lateinit var adapter: AcademicResourcesAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminResourcesBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarAdminResources.setNavigationOnClickListener { finish() }

        adapter = AcademicResourcesAdapter(emptyList()) { res ->
            showResourceOptionsDialog(res)
        }
        binding.rvAdminResources.layoutManager = LinearLayoutManager(this)
        binding.rvAdminResources.adapter = adapter

        binding.fabUploadResource.setOnClickListener {
            showUploadDialog()
        }

        lifecycleScope.launch {
            DataSeeder(SessionManager(this@AdminResourcesActivity)).seedInitialDataIfNeeded()
            loadResources()
        }
    }

    private fun loadResources() {
        lifecycleScope.launch {
            val result = resourcesRepo.getResources()
            adapter.updateList(result.getOrDefault(emptyList()))
        }
    }

    private fun showResourceOptionsDialog(res: AcademicResource) {
        AlertDialog.Builder(this)
            .setTitle(res.title)
            .setMessage("Subject: ${res.subject}\nCourse: ${res.course} • Sem ${res.semester}\nUploaded by: ${res.uploadedByName}")
            .setPositiveButton("Open PDF") { _, _ ->
                if (res.fileUrl.isNotEmpty()) {
                    try {
                        startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(res.fileUrl)))
                    } catch (e: Exception) {
                        Toast.makeText(this, "No app found to open link.", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNeutralButton("Delete Note") { _, _ ->
                lifecycleScope.launch {
                    val result = resourcesRepo.deleteResource(res.id)
                    if (result.isSuccess) {
                        Toast.makeText(this@AdminResourcesActivity, "Resource removed.", Toast.LENGTH_SHORT).show()
                        loadResources()
                    } else {
                        val err = result.exceptionOrNull()?.message ?: "Failed to remove resource"
                        Toast.makeText(this@AdminResourcesActivity, err, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showUploadDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 24)
        }

        val etSubject = EditText(this).apply { hint = "Subject (e.g. Cloud Computing)" }
        val etTitle = EditText(this).apply { hint = "Notes Title (e.g. Unit 1 Notes)" }
        val etSemester = EditText(this).apply {
            hint = "Semester Number (e.g. 3)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText("3")
        }
        val etFileUrl = EditText(this).apply {
            hint = "Google Drive / PDF Download URL"
            setText("https://www.w3.org/WAI/ER/tests/xhtml/testfiles/resources/pdf/dummy.pdf")
        }

        layout.addView(etSubject)
        layout.addView(etTitle)
        layout.addView(etSemester)
        layout.addView(etFileUrl)

        AlertDialog.Builder(this)
            .setTitle("Upload Academic Study Material")
            .setView(layout)
            .setPositiveButton("Upload to Portal") { _, _ ->
                val subject = etSubject.text.toString().trim()
                val title = etTitle.text.toString().trim()
                val sem = etSemester.text.toString().trim().toIntOrNull() ?: 3
                val url = etFileUrl.text.toString().trim()

                if (title.isNotEmpty() && subject.isNotEmpty()) {
                    val resource = AcademicResource(
                        title = title,
                        subject = subject,
                        course = "MCA",
                        semester = sem,
                        fileUrl = url,
                        fileType = "PDF",
                        fileSize = "2.5 MB",
                        uploadedByName = "Faculty of Computational Science (FCS)"
                    )
                    lifecycleScope.launch {
                        val result = resourcesRepo.uploadResource(resource)
                        if (result.isSuccess) {
                            Toast.makeText(this@AdminResourcesActivity, "Notes added successfully!", Toast.LENGTH_SHORT).show()
                            loadResources()
                        } else {
                            val err = result.exceptionOrNull()?.message ?: "Failed to upload notes"
                            Toast.makeText(this@AdminResourcesActivity, err, Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    Toast.makeText(this, "Subject and title are required.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
