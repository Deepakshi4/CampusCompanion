package com.gna.campuscompanion.presentation.admin

import android.os.Bundle
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.models.Event
import com.gna.campuscompanion.data.repositories.EventsRepository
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

        loadEvents()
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
                        eventsRepo.createEvent(event)
                        Toast.makeText(this@AdminEventsActivity, "Event scheduled successfully!", Toast.LENGTH_SHORT).show()
                        loadEvents()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun showEventAdminOptions(event: Event) {
        AlertDialog.Builder(this)
            .setTitle(event.title)
            .setMessage("Venue: ${event.venue}\nDate: ${event.eventDate}\nConfirmed Attendees: ${event.registeredCount} / ${event.capacity}\nStatus: ${event.status}")
            .setPositiveButton("Close Registration") { _, _ ->
                lifecycleScope.launch {
                    eventsRepo.createEvent(event.copy(status = "Closed"))
                    Toast.makeText(this@AdminEventsActivity, "Event registration closed.", Toast.LENGTH_SHORT).show()
                    loadEvents()
                }
            }
            .setNegativeButton("Done", null)
            .show()
    }
}
