package com.gna.campuscompanion.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.repositories.AuthRepository
import com.gna.campuscompanion.databinding.ActivityLoginBinding
import com.gna.campuscompanion.presentation.admin.AdminMainActivity
import com.gna.campuscompanion.presentation.dashboard.StudentMainActivity
import com.gna.campuscompanion.utils.UiAnimations
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var authRepository: AuthRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        authRepository = AuthRepository(sessionManager)

        UiAnimations.fadeSlideIn(binding.cardLoginSheet, delayMs = 80L, offsetY = 28f)
        UiAnimations.applyPressScale(binding.btnSignIn, binding.btnDemoStudent, binding.btnDemoAdmin)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnSignIn.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (email.isEmpty()) {
                binding.tilEmail.error = "Please enter your university email"
                return@setOnClickListener
            }
            binding.tilEmail.error = null

            if (password.length < 6) {
                binding.tilPassword.error = "Password must be at least 6 characters"
                return@setOnClickListener
            }
            binding.tilPassword.error = null

            performLogin(email, password)
        }

        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }

        binding.tvRegisterLink.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.btnDemoStudent.setOnClickListener {
            binding.etEmail.setText("student@gna.edu.in")
            binding.etPassword.setText("student123")
            binding.tilEmail.error = null
            binding.tilPassword.error = null
            Toast.makeText(this, "Student demo credentials filled", Toast.LENGTH_SHORT).show()
        }

        binding.btnDemoAdmin.setOnClickListener {
            binding.etEmail.setText("admin@gna.edu.in")
            binding.etPassword.setText("admin123")
            binding.tilEmail.error = null
            binding.tilPassword.error = null
            Toast.makeText(this, "Admin demo credentials filled", Toast.LENGTH_SHORT).show()
        }
    }

    private fun performLogin(email: String, password: String) {
        binding.btnSignIn.isEnabled = false
        binding.pbLogin.visibility = View.VISIBLE

        lifecycleScope.launch {
            val result = authRepository.loginUser(email, password)
            binding.btnSignIn.isEnabled = true
            binding.pbLogin.visibility = View.GONE

            if (result.isSuccess) {
                val user = result.getOrNull()
                Toast.makeText(this@LoginActivity, "Welcome, ${user?.fullName}!", Toast.LENGTH_SHORT).show()
                if (user?.role == "admin") {
                    startActivity(Intent(this@LoginActivity, AdminMainActivity::class.java))
                } else {
                    startActivity(Intent(this@LoginActivity, StudentMainActivity::class.java))
                }
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
                finish()
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Login failed"
                Toast.makeText(this@LoginActivity, errorMsg, Toast.LENGTH_LONG).show()
            }
        }
    }
}
