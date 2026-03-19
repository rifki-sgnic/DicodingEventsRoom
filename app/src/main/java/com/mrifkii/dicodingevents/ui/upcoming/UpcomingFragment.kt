package com.mrifkii.dicodingevents.ui.upcoming

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.mrifkii.dicodingevents.R
import com.mrifkii.dicodingevents.data.Result
import com.mrifkii.dicodingevents.databinding.FragmentUpcomingBinding
import com.mrifkii.dicodingevents.ui.EventAdapter
import com.mrifkii.dicodingevents.ui.ViewModelFactory

class UpcomingFragment : Fragment() {

    private var _binding: FragmentUpcomingBinding? = null
    private val binding get() = _binding!!

    private val upcomingViewModel by viewModels<UpcomingViewModel> {
        ViewModelFactory.getInstance(requireActivity())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentUpcomingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        val adapter = EventAdapter()
        binding.rvUpcomingEvents.layoutManager = LinearLayoutManager(requireActivity())
        binding.rvUpcomingEvents.adapter = adapter
    }

    private fun observeViewModel() {
        upcomingViewModel.getUpcomingEvents.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                when (result) {
                    is Result.Loading -> showLoading(true)
                    is Result.Success -> {
                        showLoading(false)
                        val events = result.data
                        (binding.rvUpcomingEvents.adapter as? EventAdapter)?.submitList(events)
                        if (events.isEmpty()) {
                            binding.rvUpcomingEvents.visibility = View.GONE
                            binding.emptyStateSection.visibility = View.VISIBLE
                        } else {
                            binding.rvUpcomingEvents.visibility = View.VISIBLE
                            binding.emptyStateSection.visibility = View.GONE
                        }
                    }
                    is Result.Error -> {
                        showLoading(false)
                        binding.rvUpcomingEvents.visibility = View.GONE
                        binding.emptyStateSection.visibility = View.VISIBLE
                        result.error.getContentIfNotHandled()?.let { message ->
                            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT)
                                .apply {
                                    anchorView = activity?.findViewById(R.id.nav_view)
                                    show()
                                }
                        }
                    }
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.apply {
            if (isLoading) {
                shimmerViewContainer.visibility = View.VISIBLE
                shimmerViewContainer.startShimmer()
                rvUpcomingEvents.visibility = View.GONE
                emptyStateSection.visibility = View.GONE
            } else {
                shimmerViewContainer.stopShimmer()
                shimmerViewContainer.visibility = View.GONE
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
