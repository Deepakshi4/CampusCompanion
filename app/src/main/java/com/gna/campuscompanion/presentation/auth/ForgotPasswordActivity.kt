package com.gna.campuscompanion.presentation.auth

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.repositories.AuthRepository
import com.gna.campuscompanion.databinding.ActivityForgotPasswordBinding
import kotlinx.coroutines.launch

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authRepository = AuthRepository(SessionManager(this))

        binding.btnBack.setOnClickListener { finish() }

        binding.btnSendReset.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isEmpty()) {
                binding.tilEmail.error = "Please enter your email"
                return@setOnClickListener
            }
            binding.tilEmail.error = null

            binding.btnSendReset.isEnabled = false
            binding.pbReset.visibility = View.VISIBLE

            lifecycleScope.launch {
                val result = authRepository.sendPasswordReset(email)
                binding.btnSendReset.isEnabled = true
                binding.pbReset.visibility = View.GONE

                if (result.isSuccess) {
                    Toast.makeText(this@ForgotPasswordActivity, "Reset link sent to $email!", Toast.LENGTH_LONG).show()
                    finish()
                } else {
                    val errorMsg = result.exceptionOrNull()?.message ?: "Failed to send reset link"
                    Toast.makeText(this@ForgotPasswordActivity, errorMsg, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}
