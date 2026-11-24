package com.gna.campuscompanion.presentation.events

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.models.Event
import com.gna.campuscompanion.data.repositories.EventsRepository
import com.gna.campuscompanion.databinding.ActivityEventDetailBinding
import kotlinx.coroutines.launch

class EventDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEventDetailBinding
    private lateinit var eventsRepo: EventsRepository
    private lateinit var sessionManager: SessionManager

    private lateinit var event: Event

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEventDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        eventsRepo = EventsRepository()
        sessionManager = SessionManager(this)

        binding.btnBack.setOnClickListener { finish() }

        extractEventDetails()
        checkRegistrationStatus()
    }

    private fun extractEventDetails() {
        event = Event(
            id = intent.getStringExtra("eventId") ?: "",
            title = intent.getStringExtra("title") ?: "Campus Event",
            description = intent.getStringExtra("desc") ?: "",
            category = intent.getStringExtra("category") ?: "Technical",
            venue = intent.getStringExtra("venue") ?: "GNA Campus",
            eventDate = intent.getStringExtra("date") ?: "",
            startTime = intent.getStringExtra("time") ?: "",
            capacity = intent.getIntExtra("capacity", 100),
            registeredCount = intent.getIntExtra("registered", 0),
            bannerImageUrl = intent.getStringExtra("banner") ?: "",
            organizerName = intent.getStringExtra("organizer") ?: "GNA University"
        )

        binding.tvDetailTitle.text = event.title
        binding.tvDetailCategory.text = event.category
        binding.tvDetailDateTime.text = "${event.eventDate} • ${event.startTime}"
        binding.tvDetailVenue.text = event.venue
        binding.tvDetailOrganizer.text = "Organized by: ${event.organizerName}"
        binding.tvDetailDescription.text = event.description

        binding.tvDetailSeats.text = "${event.registeredCount} / ${event.capacity} Seats Filled"
        val progress = if (event.capacity > 0) (event.registeredCount * 100) / event.capacity else 0
        binding.pbCapacity.progress = progress

        if (event.bannerImageUrl.isNotEmpty()) {
            Glide.with(this)
                .load(event.bannerImageUrl)
                .centerCrop()
                .into(binding.ivHeroBanner)
        }
    }

    private fun checkRegistrationStatus() {
        val user = sessionManager.getUser()
        lifecycleScope.launch {
            val isRegistered = eventsRepo.isUserRegistered(event.id, user.uid)
            val isFull = event.registeredCount >= event.capacity

            if (isRegistered) {
                binding.btnRegisterEvent.isEnabled = false
                binding.btnRegisterEvent.text = "Pass Confirmed"
            } else if (isFull) {
                binding.btnRegisterEvent.isEnabled = false
                binding.btnRegisterEvent.text = "Registration Closed (Full)"
            } else {
                binding.btnRegisterEvent.isEnabled = true
                binding.btnRegisterEvent.text = "Register for Free"
                binding.btnRegisterEvent.setOnClickListener {
                    performRegistration()
                }
            }
        }
    }

    private fun performRegistration() {
        val user = sessionManager.getUser()
        binding.btnRegisterEvent.isEnabled = false
        binding.btnRegisterEvent.text = "Reserving Seat..."

        lifecycleScope.launch {
            val result = eventsRepo.registerForEvent(event, user)
            if (result.isSuccess) {
                binding.btnRegisterEvent.text = "Pass Confirmed"
                showConfirmationDialog()
            } else {
                binding.btnRegisterEvent.isEnabled = true
                binding.btnRegisterEvent.text = "Register for Free"
                val err = result.exceptionOrNull()?.message ?: "Registration failed."
                Toast.makeText(this@EventDetailActivity, err, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun showConfirmationDialog() {
        val user = sessionManager.getUser()
        AlertDialog.Builder(this)
            .setTitle("Event Pass Confirmed!")
            .setMessage("Congratulations, ${user.fullName}!\n\nYour seat for \"${event.title}\" has been reserved.\n\nDate: ${event.eventDate}\nVenue: ${event.venue}\nPass ID: PASS-${event.id.takeLast(4)}-${user.rollNumber.takeLast(4)}\n\nYou can access your digital pass anytime from the 'My Registrations' tab.")
            .setPositiveButton("View in My Passes") { _, _ ->
                finish()
            }
            .setCancelable(false)
            .show()
    }
}
