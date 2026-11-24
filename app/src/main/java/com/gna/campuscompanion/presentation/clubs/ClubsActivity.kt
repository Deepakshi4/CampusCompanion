package com.gna.campuscompanion.presentation.clubs

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.repositories.ClubsRepository
import com.gna.campuscompanion.databinding.ActivityClubsBinding
import com.gna.campuscompanion.presentation.adapters.ClubsAdapter
import kotlinx.coroutines.launch

class ClubsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityClubsBinding
    private lateinit var clubsRepo: ClubsRepository
    private lateinit var adapter: ClubsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClubsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        clubsRepo = ClubsRepository()

        binding.clubsToolbar.setNavigationOnClickListener { finish() }

        adapter = ClubsAdapter(emptyList()) { club ->
            val intent = Intent(this, ClubDetailActivity::class.java).apply {
                putExtra("name", club.name)
                putExtra("desc", club.description)
                putExtra("category", club.category)
                putExtra("advisor", club.facultyAdvisor)
                putExtra("lead", club.studentLeadName)
                putExtra("email", club.contactEmail)
                putExtra("schedule", club.meetingSchedule)
                putExtra("logo", club.logoUrl)
            }
            startActivity(intent)
        }
        binding.rvClubs.layoutManager = LinearLayoutManager(this)
        binding.rvClubs.adapter = adapter

        lifecycleScope.launch {
            val result = clubsRepo.getClubs()
            val list = result.getOrDefault(emptyList())
            adapter.updateList(list)
        }
    }
}
