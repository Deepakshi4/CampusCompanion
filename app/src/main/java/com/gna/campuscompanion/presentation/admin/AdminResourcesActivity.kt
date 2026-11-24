package com.gna.campuscompanion.presentation.admin

import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.models.AcademicResource
import com.gna.campuscompanion.data.repositories.AcademicRepository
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
            Toast.makeText(this, "Title: ${res.title}\nCourse: ${res.course} Sem ${res.semester}", Toast.LENGTH_SHORT).show()
        }
        binding.rvAdminResources.layoutManager = LinearLayoutManager(this)
        binding.rvAdminResources.adapter = adapter

        binding.fabUploadResource.setOnClickListener {
            showUploadDialog()
        }

        loadResources()
    }

    private fun loadResources() {
        lifecycleScope.launch {
            val result = resourcesRepo.getResources()
            adapter.updateList(result.getOrDefault(emptyList()))
        }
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
                        resourcesRepo.uploadResource(resource)
                        Toast.makeText(this@AdminResourcesActivity, "Notes added successfully!", Toast.LENGTH_SHORT).show()
                        loadResources()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
