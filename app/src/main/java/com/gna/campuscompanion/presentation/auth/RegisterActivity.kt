package com.gna.campuscompanion.presentation.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.repositories.AuthRepository
import com.gna.campuscompanion.databinding.ActivityRegisterBinding
import com.gna.campuscompanion.presentation.dashboard.StudentMainActivity
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var authRepository: AuthRepository
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        sessionManager = SessionManager(this)
        authRepository = AuthRepository(sessionManager)

        setupListeners()
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val fullName = binding.etFullName.text.toString().trim()
            val email = binding.etEmail.text.toString().trim()
            val rollNo = binding.etRollNo.text.toString().trim()
            val department = binding.etDepartment.text.toString().trim()
            val semester = binding.etSemester.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()
            val confirmPassword = binding.etConfirmPassword.text.toString().trim()

            if (fullName.isEmpty()) {
                binding.tilFullName.error = "Name is required"
                return@setOnClickListener
            }
            binding.tilFullName.error = null

            if (email.isEmpty()) {
                binding.tilEmail.error = "Email is required"
                return@setOnClickListener
            }
            binding.tilEmail.error = null

            if (rollNo.isEmpty()) {
                binding.tilRollNo.error = "Roll number is required"
                return@setOnClickListener
            }
            binding.tilRollNo.error = null

            if (password.length < 6) {
                binding.tilPassword.error = "Minimum 6 characters required"
                return@setOnClickListener
            }
            binding.tilPassword.error = null

            if (password != confirmPassword) {
                binding.tilConfirmPassword.error = "Passwords do not match"
                return@setOnClickListener
            }
            binding.tilConfirmPassword.error = null

            performRegistration(fullName, email, rollNo, department, semester, password)
        }

        binding.tvLoginLink.setOnClickListener {
            finish()
        }
    }

    private fun performRegistration(
        fullName: String,
        email: String,
        rollNo: String,
        department: String,
        semester: String,
        password: String
    ) {
        binding.btnRegister.isEnabled = false
        binding.pbRegister.visibility = View.VISIBLE

        lifecycleScope.launch {
            val result = authRepository.registerUser(fullName, email, rollNo, department, semester, password)
            binding.btnRegister.isEnabled = true
            binding.pbRegister.visibility = View.GONE

            if (result.isSuccess) {
                Toast.makeText(this@RegisterActivity, "Account created successfully!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this@RegisterActivity, StudentMainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Registration failed"
                Toast.makeText(this@RegisterActivity, errorMsg, Toast.LENGTH_LONG).show()
            }
        }
    }
}
