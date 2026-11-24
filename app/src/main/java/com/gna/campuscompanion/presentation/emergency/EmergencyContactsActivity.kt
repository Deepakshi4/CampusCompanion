package com.gna.campuscompanion.presentation.emergency

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.data.repositories.EmergencyRepository
import com.gna.campuscompanion.databinding.ActivityEmergencyContactsBinding
import com.gna.campuscompanion.presentation.adapters.EmergencyContactsAdapter
import kotlinx.coroutines.launch

class EmergencyContactsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEmergencyContactsBinding
    private lateinit var emergencyRepo: EmergencyRepository
    private lateinit var adapter: EmergencyContactsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmergencyContactsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        emergencyRepo = EmergencyRepository()

        setupToolbar()
        setupRecyclerView()
        loadContacts()
    }

    private fun setupToolbar() {
        binding.emrgToolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = EmergencyContactsAdapter(emptyList()) { contact ->
            dialNumber(contact.phoneNumber)
        }
        binding.rvEmergency.layoutManager = LinearLayoutManager(this)
        binding.rvEmergency.adapter = adapter
    }

    private fun loadContacts() {
        lifecycleScope.launch {
            val result = emergencyRepo.getEmergencyContacts()
            val list = result.getOrDefault(emptyList())
            adapter.updateList(list)
        }
    }

    private fun dialNumber(number: String) {
        val cleanNumber = number.replace(" ", "").replace("-", "")
        val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$cleanNumber"))
        startActivity(dialIntent)
    }
}
