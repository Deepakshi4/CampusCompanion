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
import com.gna.campuscompanion.data.sample.DataSeeder
import com.gna.campuscompanion.databinding.ActivityAdminMainBinding
import com.gna.campuscompanion.presentation.auth.LoginActivity
import com.gna.campuscompanion.utils.UiAnimations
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

        UiAnimations.fadeSlideIn(binding.cardAdminHero, delayMs = 30L, offsetY = 18f)
        setupListeners()
        lifecycleScope.launch {
            DataSeeder(sessionManager).seedInitialDataIfNeeded()
            loadMetrics()
        }
    }

    private fun setupListeners() {
        UiAnimations.applyPressScale(
            binding.cardManageAnnouncements,
            binding.cardManageEvents,
            binding.cardManageComplaints,
            binding.cardManageResources,
            binding.btnAdminSignOut
        )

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
            anncRepo.getAnnouncements().onSuccess {
                UiAnimations.animateCounter(binding.tvCountAnnouncements, it.size)
            }
            eventsRepo.getEvents().onSuccess {
                UiAnimations.animateCounter(binding.tvCountEvents, it.size)
            }
            complaintsRepo.getAllComplaints().onSuccess {
                UiAnimations.animateCounter(binding.tvCountComplaints, it.size)
            }
            resourcesRepo.getResources().onSuccess {
                UiAnimations.animateCounter(binding.tvCountResources, it.size)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadMetrics()
    }
}
