package com.gna.campuscompanion.presentation.admin

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.repositories.AcademicRepository
import com.gna.campuscompanion.data.repositories.AnnouncementsRepository
import com.gna.campuscompanion.data.repositories.AuthRepository
import com.gna.campuscompanion.data.repositories.ComplaintsRepository
import com.gna.campuscompanion.data.repositories.EventsRepository
import com.gna.campuscompanion.databinding.ActivityAdminMainBinding
import com.gna.campuscompanion.presentation.auth.LoginActivity
import kotlinx.coroutines.launch

class AdminMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminMainBinding
    private lateinit var sessionManager: SessionManager
    private lateinit var authRepository: AuthRepository

    private val anncRepo = AnnouncementsRepository()
    private val eventsRepo = EventsRepository()
    private val complaintsRepo = ComplaintsRepository()
    private val resourcesRepo = AcademicRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        authRepository = AuthRepository(sessionManager)

        setupListeners()
        loadMetrics()
    }

    private fun setupListeners() {
        binding.cardManageAnnouncements.setOnClickListener {
            startActivity(Intent(this, AdminAnnouncementsActivity::class.java))
        }

        binding.cardManageEvents.setOnClickListener {
            startActivity(Intent(this, AdminEventsActivity::class.java))
        }

        binding.cardManageComplaints.setOnClickListener {
            startActivity(Intent(this, AdminComplaintsActivity::class.java))
        }

        binding.cardManageResources.setOnClickListener {
            startActivity(Intent(this, AdminResourcesActivity::class.java))
        }

        binding.btnAdminSignOut.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Admin Sign Out")
                .setMessage("Are you sure you want to end your administrator session?")
                .setPositiveButton("Sign Out") { _, _ ->
                    authRepository.logout()
                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    private fun loadMetrics() {
        lifecycleScope.launch {
            // Count circulars
            anncRepo.getAnnouncements().onSuccess {
                binding.tvCountAnnouncements.text = it.size.toString()
            }
            // Count events
            eventsRepo.getEvents().onSuccess {
                binding.tvCountEvents.text = it.size.toString()
            }
            // Count complaints
            complaintsRepo.getAllComplaints().onSuccess {
                binding.tvCountComplaints.text = it.size.toString()
            }
            // Count resources
            resourcesRepo.getResources().onSuccess {
                binding.tvCountResources.text = it.size.toString()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadMetrics()
    }
}
