package com.gna.campuscompanion.presentation.dashboard

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.gna.campuscompanion.databinding.FragmentExploreBinding
import com.gna.campuscompanion.presentation.campusmap.CampusMapActivity
import com.gna.campuscompanion.presentation.clubs.ClubsActivity
import com.gna.campuscompanion.presentation.complaints.ComplaintsActivity
import com.gna.campuscompanion.presentation.emergency.EmergencyContactsActivity
import com.gna.campuscompanion.presentation.lostfound.LostFoundActivity
import com.gna.campuscompanion.utils.UiAnimations

class ExploreFragment : Fragment() {

    private var _binding: FragmentExploreBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentExploreBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        UiAnimations.applyPressScale(
            binding.cardMapExplorer,
            binding.cardClubs,
            binding.cardLostFound,
            binding.cardEmergency,
            binding.cardComplaints
        )
        UiAnimations.fadeSlideIn(binding.cardMapExplorer, delayMs = 30L, offsetY = 18f)

        binding.cardMapExplorer.setOnClickListener {
            startActivity(Intent(requireContext(), CampusMapActivity::class.java))
        }

        binding.cardClubs.setOnClickListener {
            startActivity(Intent(requireContext(), ClubsActivity::class.java))
        }

        binding.cardLostFound.setOnClickListener {
            startActivity(Intent(requireContext(), LostFoundActivity::class.java))
        }

        binding.cardEmergency.setOnClickListener {
            startActivity(Intent(requireContext(), EmergencyContactsActivity::class.java))
        }

        binding.cardComplaints.setOnClickListener {
            startActivity(Intent(requireContext(), ComplaintsActivity::class.java))
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
