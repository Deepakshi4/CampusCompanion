package com.gna.campuscompanion.presentation.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.PagerSnapHelper
import com.gna.campuscompanion.R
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
import com.gna.campuscompanion.utils.UiAnimations
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private lateinit var announcementsRepo: AnnouncementsRepository
    private lateinit var eventsRepo: EventsRepository

    private lateinit var announcementsAdapter: AnnouncementsAdapter
    private lateinit var eventsAdapter: EventsAdapter

    private var allAnnouncements: List<Announcement> = emptyList()
    private var urgentAnnouncement: Announcement? = null
    private var showAllAnnouncements = false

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
        UiAnimations.fadeSlideIn(binding.cardHeroGreeting, delayMs = 40L, offsetY = 18f)
        loadDashboardData()
    }

    private fun setupGreeting() {
        val user = sessionManager.getUser()
        binding.tvStudentName.text = user.fullName
        binding.tvStudentInitials.text = UiAnimations.extractInitials(user.fullName)
        binding.tvStudentDetails.text = "${user.department} • ${user.semester}"
        binding.tvTodayDate.text = SimpleDateFormat("EEE, MMM dd", Locale.getDefault()).format(Date())

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        binding.tvGreeting.text = when {
            hour < 12 -> "Good Morning,"
            hour < 17 -> "Good Afternoon,"
            else -> "Good Evening,"
        }
    }

    private fun setupRecyclerViews() {
        announcementsAdapter = AnnouncementsAdapter(emptyList()) { annc ->
            openAnnouncementDetail(annc)
        }
        binding.rvDashboardAnnouncements.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = announcementsAdapter
        }

        eventsAdapter = EventsAdapter(emptyList(), isCarousel = true) { event ->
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
            layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
            adapter = eventsAdapter
            if (onFlingListener == null) {
                PagerSnapHelper().attachToRecyclerView(this)
            }
        }
    }

    private fun setupListeners() {
        UiAnimations.applyPressScale(
            binding.btnActionMap,
            binding.btnActionEmergency,
            binding.btnActionLostFound,
            binding.btnActionComplaints,
            binding.cardUrgentAlert
        )

        binding.swipeRefresh.setOnRefreshListener {
            loadDashboardData()
        }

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

        binding.btnViewAllEvents.setOnClickListener {
            (activity as? StudentMainActivity)?.navigateToTab(R.id.navigation_events)
        }

        binding.btnViewAllAnnouncements.setOnClickListener {
            showAllAnnouncements = !showAllAnnouncements
            binding.btnViewAllAnnouncements.text =
                if (showAllAnnouncements) "Show Less" else getString(R.string.dash_view_all)
            applyAnnouncementFilter()
        }

        binding.chipGroupCircularFilter.setOnCheckedStateChangeListener { _, _ ->
            applyAnnouncementFilter()
        }

        val urgentClick = View.OnClickListener {
            urgentAnnouncement?.let { openAnnouncementDetail(it) }
        }
        binding.cardUrgentAlert.setOnClickListener(urgentClick)
        binding.btnViewUrgentNotice.setOnClickListener(urgentClick)
    }

    private fun openAnnouncementDetail(annc: Announcement) {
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

    private fun applyAnnouncementFilter() {
        val filtered = when (binding.chipGroupCircularFilter.checkedChipId) {
            R.id.chipAnncExam -> allAnnouncements.filter { it.category.equals("Examination", ignoreCase = true) }
            R.id.chipAnncPlacement -> allAnnouncements.filter { it.category.equals("Placement", ignoreCase = true) }
            R.id.chipAnncAcademic -> allAnnouncements.filter { it.category.equals("Academic", ignoreCase = true) }
            R.id.chipAnncEvents -> allAnnouncements.filter { it.category.equals("Events", ignoreCase = true) }
            else -> allAnnouncements
        }
        val visible = if (showAllAnnouncements) filtered else filtered.take(3)
        announcementsAdapter.updateList(visible)
    }

    private fun loadDashboardData() {
        viewLifecycleOwner.lifecycleScope.launch {
            binding.swipeRefresh.isRefreshing = true

            val anncResult = announcementsRepo.getAnnouncements()
            if (anncResult.isSuccess) {
                allAnnouncements = anncResult.getOrDefault(emptyList())
                applyAnnouncementFilter()

                urgentAnnouncement = allAnnouncements.firstOrNull { it.isUrgent }
                if (urgentAnnouncement != null) {
                    binding.cardUrgentAlert.visibility = View.VISIBLE
                    binding.tvUrgentTitle.text = urgentAnnouncement?.title
                } else {
                    binding.cardUrgentAlert.visibility = View.GONE
                }
            }

            val eventsResult = eventsRepo.getEvents()
            if (eventsResult.isSuccess) {
                val list = eventsResult.getOrDefault(emptyList())
                eventsAdapter.updateList(list)
            }

            binding.swipeRefresh.isRefreshing = false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
