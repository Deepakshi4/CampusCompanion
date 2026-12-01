package com.gna.campuscompanion.presentation.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.gna.campuscompanion.data.local.SessionManager
import com.gna.campuscompanion.data.repositories.AuthRepository
import com.gna.campuscompanion.databinding.FragmentProfileBinding
import com.gna.campuscompanion.presentation.auth.LoginActivity
import com.gna.campuscompanion.presentation.complaints.ComplaintsActivity
import com.gna.campuscompanion.presentation.emergency.EmergencyContactsActivity
import com.gna.campuscompanion.utils.UiAnimations

class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var sessionManager: SessionManager
    private lateinit var authRepository: AuthRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sessionManager = SessionManager(requireContext())
        authRepository = AuthRepository(sessionManager)

        loadProfileData()
        setupListeners()
        UiAnimations.fadeSlideIn(binding.cardProfileHero, delayMs = 30L, offsetY = 18f)
    }

    private fun loadProfileData() {
        val user = sessionManager.getUser()
        binding.tvProfileName.text = user.fullName
        binding.tvProfileInitials.text = UiAnimations.extractInitials(user.fullName)
        binding.tvProfileRollNo.text = if (user.rollNumber.isNotEmpty()) {
            "Roll No: ${user.rollNumber}"
        } else {
            "Verified Student"
        }
        binding.tvProfileEmail.text = user.email
        binding.tvProfileDept.text = "${user.department} • ${user.semester}"
    }

    private fun setupListeners() {
        UiAnimations.applyPressScale(binding.btnSignOut)

        binding.cardProfileComplaints.setOnClickListener {
            startActivity(Intent(requireContext(), ComplaintsActivity::class.java))
        }

        binding.cardProfileEmergency.setOnClickListener {
            startActivity(Intent(requireContext(), EmergencyContactsActivity::class.java))
        }

        binding.cardProfileAbout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("GNA Campus Companion")
                .setMessage("MCA 3rd Semester Capstone Project\nFaculty of Computational Science (FCS), GNA University, Phagwara.\n\nUnited Nations SDG Commitments:\n• SDG 4: Quality Education (Equitable academic sharing)\n• SDG 9: Industry, Innovation & Infrastructure (Paperless mobile campus)\n• SDG 11: Sustainable Cities & Communities (Campus safety & navigation)")
                .setPositiveButton("Close", null)
                .show()
        }

        binding.btnSignOut.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Sign Out")
                .setMessage("Are you sure you want to sign out from your GNA student account?")
                .setPositiveButton("Sign Out") { _, _ ->
                    authRepository.logout()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    requireActivity().finish()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
