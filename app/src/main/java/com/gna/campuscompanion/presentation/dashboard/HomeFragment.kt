package com.gna.campuscompanion.presentation.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.models.Announcement
import com.gna.campuscompanion.data.repositories.AnnouncementsRepository
import com.gna.campuscompanion.data.repositories.EventsRepository
import com.gna.campuscompanion.databinding.FragmentHomeBinding
import com.gna.campuscompanion.presentation.adapters.AnnouncementsAdapter
import com.gna.campuscompanion.presentation.adapters.EventsAdapter
import com.gna.campuscompanion.presentation.announcements.AnnouncementDetailActivity
import com.gna.campuscompanion.presentation.campusmap.CampusMapActivity
import com.gna.campuscompanion.presentation.complaints.ComplaintsActivity
import com.gna.campuscompanion.presentation.emergency.EmergencyContactsActivity
import com.gna.campuscompanion.presentation.events.EventDetailActivity
import com.gna.campuscompanion.presentation.lostfound.LostFoundActivity
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private lateinit var announcementsRepo: AnnouncementsRepository
    private lateinit var eventsRepo: EventsRepository

    private lateinit var announcementsAdapter: AnnouncementsAdapter
    private lateinit var eventsAdapter: EventsAdapter

    private var urgentAnnouncement: Announcement? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        announcementsRepo = AnnouncementsRepository()
        eventsRepo = EventsRepository()

        setupGreeting()
        setupRecyclerViews()
        setupListeners()
        loadDashboardData()
    }

    private fun setupGreeting() {
        val user = sessionManager.getUser()
        binding.tvStudentName.text = user.fullName
        binding.tvStudentDetails.text = "${user.department} • ${user.semester}"

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        binding.tvGreeting.text = when {
            hour < 12 -> "Good Morning,"
            hour < 17 -> "Good Afternoon,"
            else -> "Good Evening,"
        }
    }

    private fun setupRecyclerViews() {
        // Announcements Adapter
        announcementsAdapter = AnnouncementsAdapter(emptyList()) { annc ->
            val intent = Intent(requireContext(), AnnouncementDetailActivity::class.java).apply {
                putExtra("title", annc.title)
                putExtra("content", annc.content)
                putExtra("category", annc.category)
                putExtra("author", annc.authorName)
                putExtra("date", annc.publishedAt)
                putExtra("attachment", annc.attachmentUrl)
                putExtra("isUrgent", annc.isUrgent)
            }
            startActivity(intent)
        }
        binding.rvDashboardAnnouncements.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = announcementsAdapter
        }

        // Events Adapter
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
        binding.rvDashboardEvents.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = eventsAdapter
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setOnRefreshListener {
            loadDashboardData()
        }

        // Quick Actions
        binding.btnActionMap.setOnClickListener {
            startActivity(Intent(requireContext(), CampusMapActivity::class.java))
        }

        binding.btnActionEmergency.setOnClickListener {
            startActivity(Intent(requireContext(), EmergencyContactsActivity::class.java))
        }

        binding.btnActionLostFound.setOnClickListener {
            startActivity(Intent(requireContext(), LostFoundActivity::class.java))
        }

        binding.btnActionComplaints.setOnClickListener {
            startActivity(Intent(requireContext(), ComplaintsActivity::class.java))
        }

        binding.btnViewUrgentNotice.setOnClickListener {
            urgentAnnouncement?.let { annc ->
                val intent = Intent(requireContext(), AnnouncementDetailActivity::class.java).apply {
                    putExtra("title", annc.title)
                    putExtra("content", annc.content)
                    putExtra("category", annc.category)
                    putExtra("author", annc.authorName)
                    putExtra("date", annc.publishedAt)
                    putExtra("attachment", annc.attachmentUrl)
                    putExtra("isUrgent", annc.isUrgent)
                }
                startActivity(intent)
            }
        }
    }

    private fun loadDashboardData() {
        viewLifecycleOwner.lifecycleScope.launch {
            binding.swipeRefresh.isRefreshing = true

            // 1. Announcements
            val anncResult = announcementsRepo.getAnnouncements()
            if (anncResult.isSuccess) {
                val list = anncResult.getOrDefault(emptyList())
                announcementsAdapter.updateList(list.take(3)) // Top 3 circulars

                // Check for urgent circular
                urgentAnnouncement = list.firstOrNull { it.isUrgent }
                if (urgentAnnouncement != null) {
                    binding.cardUrgentAlert.visibility = View.VISIBLE
                    binding.tvUrgentTitle.text = urgentAnnouncement?.title
                } else {
                    binding.cardUrgentAlert.visibility = View.GONE
                }
            }

            // 2. Events
            val eventsResult = eventsRepo.getEvents()
            if (eventsResult.isSuccess) {
                val list = eventsResult.getOrDefault(emptyList())
                eventsAdapter.updateList(list.take(2)) // Top 2 upcoming events
            }

            binding.swipeRefresh.isRefreshing = false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
