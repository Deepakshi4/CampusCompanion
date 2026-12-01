package com.gna.campuscompanion.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.view.animation.OvershootInterpolator
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.sample.DataSeeder
import com.gna.campuscompanion.databinding.ActivitySplashBinding
import com.gna.campuscompanion.presentation.admin.AdminMainActivity
import com.gna.campuscompanion.presentation.dashboard.StudentMainActivity
import com.gna.campuscompanion.utils.UiAnimations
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
        playEntranceAnimation()

        lifecycleScope.launch {
            try {
                DataSeeder(sessionManager).seedInitialDataIfNeeded()
            } catch (e: Exception) {
                // Continue safely
            }

            delay(1300)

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
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
            finish()
        }
    }

    private fun playEntranceAnimation() {
        binding.logoContainer.scaleX = 0.75f
        binding.logoContainer.scaleY = 0.75f
        binding.logoContainer.alpha = 0f
        binding.logoContainer.animate()
            .scaleX(1f)
            .scaleY(1f)
            .alpha(1f)
            .setDuration(480L)
            .setInterpolator(OvershootInterpolator(1.2f))
            .start()

        UiAnimations.fadeSlideIn(binding.tvSplashBadge, delayMs = 120L, offsetY = 18f)
        UiAnimations.fadeSlideIn(binding.tvSplashTitle, delayMs = 200L, offsetY = 20f)
        UiAnimations.fadeSlideIn(binding.tvSplashTagline, delayMs = 280L, offsetY = 20f)
    }
}
