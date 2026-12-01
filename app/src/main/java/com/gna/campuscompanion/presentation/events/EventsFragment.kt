package com.gna.campuscompanion.presentation.events

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.R
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.repositories.EventsRepository
import com.gna.campuscompanion.databinding.FragmentEventsBinding
import com.gna.campuscompanion.presentation.adapters.EventRegistrationsAdapter
import com.gna.campuscompanion.presentation.adapters.EventsAdapter
import com.gna.campuscompanion.utils.UiAnimations
import kotlinx.coroutines.launch

class EventsFragment : Fragment() {

    private var _binding: FragmentEventsBinding? = null
    private val binding get() = _binding!!

    private lateinit var eventsRepo: EventsRepository
    private lateinit var sessionManager: SessionManager

    private lateinit var eventsAdapter: EventsAdapter
    private lateinit var passesAdapter: EventRegistrationsAdapter

    private var isUpcomingTab = true

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        eventsRepo = EventsRepository()
        sessionManager = SessionManager(requireContext())

        setupAdapters()
        setupTabs()
        loadEventsData()
    }

    private fun setupAdapters() {
        eventsAdapter = EventsAdapter(emptyList()) { event ->
            val intent = Intent(requireContext(), EventDetailActivity::class.java).apply {
                putExtra("eventId", event.id)
                putExtra("title", event.title)
                putExtra("desc", event.description)
                putExtra("category", event.category)
                putExtra("venue", event.venue)
                putExtra("date", event.eventDate)
                putExtra("time", "${event.startTime} - ${event.endTime}")
                putExtra("capacity", event.capacity)
                putExtra("registered", event.registeredCount)
                putExtra("banner", event.bannerImageUrl)
                putExtra("organizer", event.organizerName)
            }
            startActivity(intent)
        }

        passesAdapter = EventRegistrationsAdapter(emptyList()) { pass ->
            cancelRegistration(pass.eventId)
        }

        binding.rvEventsList.layoutManager = LinearLayoutManager(requireContext())
        binding.rvEventsList.adapter = eventsAdapter

        binding.swipeRefreshEvents.setOnRefreshListener {
            loadEventsData()
        }
    }

    private fun setupTabs() {
        UiAnimations.applyPressScale(binding.btnTabUpcoming, binding.btnTabMyPasses, scaleDown = 0.97f)

        binding.btnTabUpcoming.setOnClickListener {
            if (!isUpcomingTab) {
                isUpcomingTab = true
                updateTabStyles()
                binding.rvEventsList.adapter = eventsAdapter
                loadEventsData()
            }
        }

        binding.btnTabMyPasses.setOnClickListener {
            if (isUpcomingTab) {
                isUpcomingTab = false
                updateTabStyles()
                binding.rvEventsList.adapter = passesAdapter
                loadEventsData()
            }
        }
    }

    private fun updateTabStyles() {
        val primaryColor = ContextCompat.getColor(requireContext(), R.color.brand_primary)
        val transparent = ContextCompat.getColor(requireContext(), R.color.transparent)
        val textWhite = ContextCompat.getColor(requireContext(), R.color.surface_white)
        val textSecondary = ContextCompat.getColor(requireContext(), R.color.text_secondary)

        if (isUpcomingTab) {
            binding.btnTabUpcoming.backgroundTintList = ColorStateList.valueOf(primaryColor)
            binding.btnTabUpcoming.setTextColor(textWhite)
            binding.btnTabMyPasses.backgroundTintList = ColorStateList.valueOf(transparent)
            binding.btnTabMyPasses.setTextColor(textSecondary)
        } else {
            binding.btnTabMyPasses.backgroundTintList = ColorStateList.valueOf(primaryColor)
            binding.btnTabMyPasses.setTextColor(textWhite)
            binding.btnTabUpcoming.backgroundTintList = ColorStateList.valueOf(transparent)
            binding.btnTabUpcoming.setTextColor(textSecondary)
        }
    }

    private fun loadEventsData() {
        viewLifecycleOwner.lifecycleScope.launch {
            binding.swipeRefreshEvents.isRefreshing = true

            if (isUpcomingTab) {
                val result = eventsRepo.getEvents()
                val list = result.getOrDefault(emptyList())
                eventsAdapter.updateList(list)
                binding.tvEmptyEvents.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                binding.tvEmptyEvents.text = "No upcoming campus events."
            } else {
                val userId = sessionManager.getUser().uid
                val result = eventsRepo.getMyRegistrations(userId)
                val list = result.getOrDefault(emptyList())
                passesAdapter.updateList(list)
                binding.tvEmptyEvents.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
                binding.tvEmptyEvents.text = "You have not registered for any events yet."
            }

            binding.swipeRefreshEvents.isRefreshing = false
        }
    }

    private fun cancelRegistration(eventId: String) {
        val userId = sessionManager.getUser().uid
        viewLifecycleOwner.lifecycleScope.launch {
            val result = eventsRepo.cancelRegistration(eventId, userId)
            if (result.isSuccess) {
                Toast.makeText(requireContext(), "Registration cancelled.", Toast.LENGTH_SHORT).show()
                loadEventsData()
            } else {
                Toast.makeText(requireContext(), "Failed to cancel registration.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadEventsData()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
