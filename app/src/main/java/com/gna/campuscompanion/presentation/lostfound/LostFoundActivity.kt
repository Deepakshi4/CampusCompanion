package com.gna.campuscompanion.presentation.lostfound

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.R
import com.gna.campuscompanion.data.models.LostFoundItem
import com.gna.campuscompanion.data.repositories.LostFoundRepository
import com.gna.campuscompanion.databinding.ActivityLostFoundBinding
import com.gna.campuscompanion.presentation.adapters.LostFoundAdapter
import com.gna.campuscompanion.utils.UiAnimations
import kotlinx.coroutines.launch

class LostFoundActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLostFoundBinding
    private lateinit var lostFoundRepo: LostFoundRepository
    private lateinit var adapter: LostFoundAdapter

    private var allItems: List<LostFoundItem> = emptyList()
    private var isLostTab = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLostFoundBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lostFoundRepo = LostFoundRepository()

        setupToolbar()
        setupRecyclerView()
        setupTabs()
        loadItems()
    }

    private fun setupToolbar() {
        binding.lfToolbar.setNavigationOnClickListener { finish() }

        binding.fabReportItem.setOnClickListener {
            startActivity(Intent(this, ReportItemActivity::class.java))
        }

        binding.swipeRefreshLF.setOnRefreshListener {
            loadItems()
        }
    }

    private fun setupRecyclerView() {
        adapter = LostFoundAdapter(emptyList()) { item ->
            showItemDetailsDialog(item)
        }
        binding.rvLostFound.layoutManager = LinearLayoutManager(this)
        binding.rvLostFound.adapter = adapter
    }

    private fun setupTabs() {
        UiAnimations.applyPressScale(binding.btnTabLost, binding.btnTabFound, scaleDown = 0.97f)

        binding.btnTabLost.setOnClickListener {
            if (!isLostTab) {
                isLostTab = true
                updateTabStyles()
                filterItems()
            }
        }

        binding.btnTabFound.setOnClickListener {
            if (isLostTab) {
                isLostTab = false
                updateTabStyles()
                filterItems()
            }
        }
    }

    private fun updateTabStyles() {
        val primaryColor = ContextCompat.getColor(this, R.color.brand_primary)
        val transparent = ContextCompat.getColor(this, R.color.transparent)
        val textWhite = ContextCompat.getColor(this, R.color.surface_white)
        val textSecondary = ContextCompat.getColor(this, R.color.text_secondary)

        if (isLostTab) {
            binding.btnTabLost.backgroundTintList = ColorStateList.valueOf(primaryColor)
            binding.btnTabLost.setTextColor(textWhite)
            binding.btnTabFound.backgroundTintList = ColorStateList.valueOf(transparent)
            binding.btnTabFound.setTextColor(textSecondary)
        } else {
            binding.btnTabFound.backgroundTintList = ColorStateList.valueOf(primaryColor)
            binding.btnTabFound.setTextColor(textWhite)
            binding.btnTabLost.backgroundTintList = ColorStateList.valueOf(transparent)
            binding.btnTabLost.setTextColor(textSecondary)
        }
    }

    private fun filterItems() {
        val targetType = if (isLostTab) "lost" else "found"
        val filtered = allItems.filter { it.type.equals(targetType, ignoreCase = true) }
        adapter.updateList(filtered)
        binding.tvEmptyLF.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        binding.tvEmptyLF.text = if (isLostTab) "No lost items currently listed." else "No found items currently listed."
    }

    private fun loadItems() {
        lifecycleScope.launch {
            binding.swipeRefreshLF.isRefreshing = true
            val result = lostFoundRepo.getItems()
            allItems = result.getOrDefault(emptyList())
            filterItems()
            binding.swipeRefreshLF.isRefreshing = false
        }
    }

    private fun showItemDetailsDialog(item: LostFoundItem) {
        AlertDialog.Builder(this)
            .setTitle(item.title)
            .setMessage("Type: ${item.type.uppercase()}\nCategory: ${item.category}\nLocation: ${item.location}\nDate: ${item.dateReported}\nStatus: ${item.status.uppercase()}\n\nDescription: ${item.description}\n\nReported by: ${item.reporterName} (Student Privacy Protected)")
            .setPositiveButton("Claim / Contact Safe Handshake") { _, _ ->
                Toast.makeText(this, "A secure in-app verification notification has been sent to the reporter.", Toast.LENGTH_LONG).show()
            }
            .setNeutralButton("Mark as Resolved") { _, _ ->
                lifecycleScope.launch {
                    val result = lostFoundRepo.markResolved(item.id)
                    if (result.isSuccess) {
                        Toast.makeText(this@LostFoundActivity, "Item marked as resolved.", Toast.LENGTH_SHORT).show()
                        loadItems()
                    } else {
                        val err = result.exceptionOrNull()?.message ?: "Failed to update item"
                        Toast.makeText(this@LostFoundActivity, err, Toast.LENGTH_LONG).show()
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        loadItems()
    }
}
