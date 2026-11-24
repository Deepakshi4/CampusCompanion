package com.gna.campuscompanion.presentation.auth

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.sample.DataSeeder
import com.gna.campuscompanion.databinding.ActivitySplashBinding
import com.gna.campuscompanion.presentation.admin.AdminMainActivity
import com.gna.campuscompanion.presentation.dashboard.StudentMainActivity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)

        lifecycleScope.launch {
            // Seed initial data to Firestore in background if not already seeded
            try {
                DataSeeder(sessionManager).seedInitialDataIfNeeded()
            } catch (e: Exception) {
                // Continue safely
            }

            delay(1200) // Brief brand presentation

            if (sessionManager.isLoggedIn()) {
                val role = sessionManager.getUserRole()
                if (role == "admin") {
                    startActivity(Intent(this@SplashActivity, AdminMainActivity::class.java))
                } else {
                    startActivity(Intent(this@SplashActivity, StudentMainActivity::class.java))
                }
            } else {
                startActivity(Intent(this@SplashActivity, LoginActivity::class.java))
            }
            finish()
        }
    }
}
