package com.gna.campuscompanion.presentation.admin

import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.models.Event
import com.gna.campuscompanion.data.repositories.EventsRepository
import com.gna.campuscompanion.data.sample.DataSeeder
import com.gna.campuscompanion.databinding.ActivityAdminEventsBinding
import com.gna.campuscompanion.presentation.adapters.EventsAdapter
import kotlinx.coroutines.launch

class AdminEventsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminEventsBinding
    private val eventsRepo = EventsRepository()
    private lateinit var adapter: EventsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminEventsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbarAdminEvents.setNavigationOnClickListener { finish() }

        adapter = EventsAdapter(emptyList()) { event ->
            showEventAdminOptions(event)
        }
        binding.rvAdminEvents.layoutManager = LinearLayoutManager(this)
        binding.rvAdminEvents.adapter = adapter

        binding.fabNewEvent.setOnClickListener {
            showCreateEventDialog()
        }

        lifecycleScope.launch {
            DataSeeder(SessionManager(this@AdminEventsActivity)).seedInitialDataIfNeeded()
            loadEvents()
        }
    }

    private fun loadEvents() {
        lifecycleScope.launch {
            val result = eventsRepo.getEvents()
            adapter.updateList(result.getOrDefault(emptyList()))
        }
    }

    private fun showCreateEventDialog() {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 24)
        }

        val etTitle = EditText(this).apply { hint = "Event Title (e.g. AI Workshop)" }
        val etVenue = EditText(this).apply { hint = "Venue (e.g. FCS Lab 3)" }
        val etDate = EditText(this).apply { hint = "Date (e.g. Dec 18, 2026)" }
        val etCapacity = EditText(this).apply {
            hint = "Total Capacity Cap (e.g. 100)"
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
        }

        layout.addView(etTitle)
        layout.addView(etVenue)
        layout.addView(etDate)
        layout.addView(etCapacity)

        AlertDialog.Builder(this)
            .setTitle("Schedule Campus Event")
            .setView(layout)
            .setPositiveButton("Create Event") { _, _ ->
                val title = etTitle.text.toString().trim()
                val venue = etVenue.text.toString().trim()
                val date = etDate.text.toString().trim()
                val capacityStr = etCapacity.text.toString().trim()
                val capacity = capacityStr.toIntOrNull() ?: 100

                if (title.isNotEmpty()) {
                    val event = Event(
                        title = title,
                        venue = venue.ifEmpty { "GNA Main Auditorium" },
                        eventDate = date.ifEmpty { "Dec 20, 2026" },
                        capacity = capacity,
                        registeredCount = 0,
                        status = "Open"
                    )
                    lifecycleScope.launch {
                        val result = eventsRepo.createEvent(event)
                        if (result.isSuccess) {
                            Toast.makeText(this@AdminEventsActivity, "Event scheduled successfully!", Toast.LENGTH_SHORT).show()
                            loadEvents()
                        } else {
                            val err = result.exceptionOrNull()?.message ?: "Failed to create event"
                            Toast.makeText(this@AdminEventsActivity, err, Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    Toast.makeText(this, "Event title is required.", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEventAdminOptions(event: Event) {
        val nextStatus = if (event.status.equals("Closed", ignoreCase = true)) "Open" else "Closed"
        val toggleLabel = if (nextStatus == "Closed") "Close Registration" else "Reopen Registration"

        AlertDialog.Builder(this)
            .setTitle(event.title)
            .setMessage("Venue: ${event.venue}\nDate: ${event.eventDate}\nConfirmed Attendees: ${event.registeredCount} / ${event.capacity}\nStatus: ${event.status}")
            .setPositiveButton(toggleLabel) { _, _ ->
                lifecycleScope.launch {
                    val result = eventsRepo.createEvent(event.copy(status = nextStatus))
                    if (result.isSuccess) {
                        Toast.makeText(this@AdminEventsActivity, "Event marked $nextStatus.", Toast.LENGTH_SHORT).show()
                        loadEvents()
                    } else {
                        val err = result.exceptionOrNull()?.message ?: "Failed to update event"
                        Toast.makeText(this@AdminEventsActivity, err, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNeutralButton("Delete Event") { _, _ ->
                lifecycleScope.launch {
                    val result = eventsRepo.deleteEvent(event.id)
                    if (result.isSuccess) {
                        Toast.makeText(this@AdminEventsActivity, "Event removed.", Toast.LENGTH_SHORT).show()
                        loadEvents()
                    } else {
                        val err = result.exceptionOrNull()?.message ?: "Failed to delete event"
                        Toast.makeText(this@AdminEventsActivity, err, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}
