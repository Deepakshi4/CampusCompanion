package com.gna.campuscompanion.presentation.dashboard

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.gna.campuscompanion.R
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.sample.DataSeeder
import com.gna.campuscompanion.databinding.ActivityStudentMainBinding
import com.gna.campuscompanion.presentation.emergency.EmergencyContactsActivity
import com.gna.campuscompanion.presentation.events.EventsFragment
import com.gna.campuscompanion.presentation.profile.ProfileFragment
import com.gna.campuscompanion.presentation.resources.ResourcesFragment
import com.gna.campuscompanion.utils.UiAnimations
import kotlinx.coroutines.launch

class StudentMainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentMainBinding
    private var currentTabId: Int = R.id.navigation_home

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        lifecycleScope.launch {
            DataSeeder(SessionManager(this@StudentMainActivity)).seedInitialDataIfNeeded()
        }

        if (savedInstanceState == null) {
            loadFragment(HomeFragment(), animate = false)
        }

        setupBottomNavigation()
    }

    private fun setupBottomNavigation() {
        UiAnimations.applyPressScale(binding.btnQuickSos, scaleDown = 0.93f)

        binding.bottomNav.setOnItemSelectedListener { item ->
            if (item.itemId == currentTabId) return@setOnItemSelectedListener true
            currentTabId = item.itemId
            when (item.itemId) {
                R.id.navigation_home -> {
                    loadFragment(HomeFragment())
                    true
                }
                R.id.navigation_explore -> {
                    loadFragment(ExploreFragment())
                    true
                }
                R.id.navigation_events -> {
                    loadFragment(EventsFragment())
                    true
                }
                R.id.navigation_resources -> {
                    loadFragment(ResourcesFragment())
                    true
                }
                R.id.navigation_profile -> {
                    loadFragment(ProfileFragment())
                    true
                }
                else -> false
            }
        }

        binding.btnQuickSos.setOnClickListener {
            startActivity(Intent(this, EmergencyContactsActivity::class.java))
        }
    }

    fun navigateToTab(menuItemId: Int) {
        if (binding.bottomNav.selectedItemId != menuItemId) {
            binding.bottomNav.selectedItemId = menuItemId
        }
    }

    private fun loadFragment(fragment: Fragment, animate: Boolean = true) {
        val tx = supportFragmentManager.beginTransaction()
        if (animate) {
            tx.setCustomAnimations(R.anim.fragment_enter, R.anim.fragment_exit)
        }
        tx.replace(R.id.fragmentContainer, fragment).commit()
    }
}
