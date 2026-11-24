package com.gna.campuscompanion.presentation.complaints

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.repositories.ComplaintsRepository
import com.gna.campuscompanion.databinding.ActivityComplaintsBinding
import com.gna.campuscompanion.presentation.adapters.ComplaintsAdapter
import kotlinx.coroutines.launch

class ComplaintsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityComplaintsBinding
    private lateinit var complaintsRepo: ComplaintsRepository
    private lateinit var sessionManager: SessionManager
    private lateinit var adapter: ComplaintsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityComplaintsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        complaintsRepo = ComplaintsRepository()

        setupToolbar()
        setupRecyclerView()
        loadComplaints()
    }

    private fun setupToolbar() {
        binding.compToolbar.setNavigationOnClickListener { finish() }

        binding.fabNewComplaint.setOnClickListener {
            startActivity(Intent(this, NewComplaintActivity::class.java))
        }

        binding.swipeRefreshComplaints.setOnRefreshListener {
            loadComplaints()
        }
    }

    private fun setupRecyclerView() {
        adapter = ComplaintsAdapter(emptyList()) { complaint ->
            val intent = Intent(this, ComplaintDetailActivity::class.java).apply {
                putExtra("id", complaint.id)
                putExtra("trackingId", complaint.trackingId)
                putExtra("category", complaint.category)
                putExtra("location", complaint.location)
                putExtra("desc", complaint.description)
                putExtra("status", complaint.status)
                putExtra("remarks", complaint.adminRemarks)
                putExtra("date", complaint.submittedAt)
            }
            startActivity(intent)
        }
        binding.rvComplaints.layoutManager = LinearLayoutManager(this)
        binding.rvComplaints.adapter = adapter
    }

    private fun loadComplaints() {
        val user = sessionManager.getUser()
        lifecycleScope.launch {
            binding.swipeRefreshComplaints.isRefreshing = true
            val result = complaintsRepo.getComplaintsForUser(user.uid)
            val list = result.getOrDefault(emptyList())
            adapter.updateList(list)
            binding.tvEmptyComplaints.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            binding.swipeRefreshComplaints.isRefreshing = false
        }
    }

    override fun onResume() {
        super.onResume()
        loadComplaints()
    }
}
