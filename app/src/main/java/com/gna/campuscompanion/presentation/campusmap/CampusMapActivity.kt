package com.gna.campuscompanion.presentation.campusmap

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.R
import com.gna.campuscompanion.data.models.CampusLocation
import com.gna.campuscompanion.data.repositories.CampusLocationsRepository
import com.gna.campuscompanion.databinding.ActivityCampusMapBinding
import com.gna.campuscompanion.presentation.adapters.CampusLocationsAdapter
import kotlinx.coroutines.launch

class CampusMapActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCampusMapBinding
    private lateinit var locationsRepo: CampusLocationsRepository
    private lateinit var adapter: CampusLocationsAdapter

    private var allLocations: List<CampusLocation> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCampusMapBinding.inflate(layoutInflater)
        setContentView(binding.root)

        locationsRepo = CampusLocationsRepository()

        setupToolbar()
        setupRecyclerView()
        setupFilters()
        loadLocations()
    }

    private fun setupToolbar() {
        binding.mapToolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = CampusLocationsAdapter(emptyList()) { location ->
            openGoogleMapsNavigation(location)
        }
        binding.rvMapLocations.layoutManager = LinearLayoutManager(this)
        binding.rvMapLocations.adapter = adapter
    }

    private fun setupFilters() {
        binding.chipGroupMap.setOnCheckedStateChangeListener { _, checkedIds ->
            filterLocations()
        }
    }

    private fun filterLocations() {
        val checkedChipId = binding.chipGroupMap.checkedChipId
        val filtered = when (checkedChipId) {
            R.id.chipAcademic -> allLocations.filter { it.category == "Academic" }
            R.id.chipLabs -> allLocations.filter { it.category == "Lab" }
            R.id.chipLibrary -> allLocations.filter { it.category == "Library" }
            R.id.chipCanteen -> allLocations.filter { it.category == "Canteen" }
            else -> allLocations
        }
        adapter.updateList(filtered)
    }

    private fun loadLocations() {
        lifecycleScope.launch {
            val result = locationsRepo.getLocations()
            allLocations = result.getOrDefault(emptyList())
            filterLocations()
        }
    }

    private fun openGoogleMapsNavigation(location: CampusLocation) {
        val query = Uri.encode("GNA University, Phagwara - ${location.name}")
        val geoUri = Uri.parse("geo:${location.latitude},${location.longitude}?q=$query")
        val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)

        try {
            startActivity(mapIntent)
        } catch (e: Exception) {
            // Fallback to web browser navigation
            val browserUri = Uri.parse("https://www.google.com/maps/search/?api=1&query=$query")
            startActivity(Intent(Intent.ACTION_VIEW, browserUri))
        }
    }
}
