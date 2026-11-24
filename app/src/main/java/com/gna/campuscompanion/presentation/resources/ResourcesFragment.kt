package com.gna.campuscompanion.presentation.resources

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.gna.campuscompanion.R
import com.gna.campuscompanion.data.models.AcademicResource
import com.gna.campuscompanion.data.repositories.AcademicRepository
import com.gna.campuscompanion.databinding.FragmentResourcesBinding
import com.gna.campuscompanion.presentation.adapters.AcademicResourcesAdapter
import kotlinx.coroutines.launch

class ResourcesFragment : Fragment() {

    private var _binding: FragmentResourcesBinding? = null
    private val binding get() = _binding!!

    private lateinit var academicRepo: AcademicRepository
    private lateinit var adapter: AcademicResourcesAdapter
    private var allResources: List<AcademicResource> = emptyList()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentResourcesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        academicRepo = AcademicRepository()

        setupRecyclerView()
        setupFilters()
        loadResources()
    }

    private fun setupRecyclerView() {
        adapter = AcademicResourcesAdapter(emptyList()) { res ->
            if (res.fileUrl.isNotEmpty()) {
                try {
                    val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(res.fileUrl))
                    startActivity(browserIntent)
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), "Opening document...", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Document link currently unavailable.", Toast.LENGTH_SHORT).show()
            }
        }
        binding.rvResources.layoutManager = LinearLayoutManager(requireContext())
        binding.rvResources.adapter = adapter

        binding.swipeRefreshResources.setOnRefreshListener {
            loadResources()
        }
    }

    private fun setupFilters() {
        binding.chipGroupSemester.setOnCheckedStateChangeListener { _, checkedIds ->
            filterList()
        }

        binding.etSearchResource.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                filterList()
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterList() {
        val query = binding.etSearchResource.text.toString().trim().lowercase()
        val checkedChipId = binding.chipGroupSemester.checkedChipId

        var filtered = allResources

        // Filter by semester
        if (checkedChipId == R.id.chipSem3) {
            filtered = filtered.filter { it.semester == 3 }
        } else if (checkedChipId == R.id.chipSem2) {
            filtered = filtered.filter { it.semester == 2 }
        } else if (checkedChipId == R.id.chipSem1) {
            filtered = filtered.filter { it.semester == 1 }
        }

        // Filter by search query
        if (query.isNotEmpty()) {
            filtered = filtered.filter {
                it.title.lowercase().contains(query) || it.subject.lowercase().contains(query)
            }
        }

        adapter.updateList(filtered)
        binding.tvEmptyResources.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
    }

    private fun loadResources() {
        viewLifecycleOwner.lifecycleScope.launch {
            binding.swipeRefreshResources.isRefreshing = true
            val result = academicRepo.getResources()
            allResources = result.getOrDefault(emptyList())
            filterList()
            binding.swipeRefreshResources.isRefreshing = false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
