package com.mrifkii.dicodingevents.ui.finished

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
import com.mrifkii.dicodingevents.databinding.FragmentFinishedBinding
import com.mrifkii.dicodingevents.ui.EventAdapter
import com.mrifkii.dicodingevents.ui.ViewModelFactory

class FinishedFragment : Fragment() {

    private var _binding: FragmentFinishedBinding? = null
    private val binding get() = _binding!!

    private val finishedViewModel by viewModels<FinishedViewModel> {
        ViewModelFactory.getInstance(requireActivity())
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentFinishedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        val finishedAdapter = EventAdapter()
        binding.rvFinishedEvents.layoutManager = LinearLayoutManager(requireContext())
        binding.rvFinishedEvents.adapter = finishedAdapter
    }

    private fun observeViewModel() {
        finishedViewModel.getFinishedEvents.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                when (result) {
                    is Result.Loading -> showLoading(true)
                    is Result.Success -> {
                        showLoading(false)
                        val events = result.data
                        (binding.rvFinishedEvents.adapter as? EventAdapter)?.submitList(events)
                        if (events.isEmpty()) {
                            binding.rvFinishedEvents.visibility = View.GONE
                            binding.emptyStateSection.visibility = View.VISIBLE
                        } else {
                            binding.rvFinishedEvents.visibility = View.VISIBLE
                            binding.emptyStateSection.visibility = View.GONE
                        }
                    }

                    is Result.Error -> {
                        showLoading(false)
                        binding.rvFinishedEvents.visibility = View.GONE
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
                rvFinishedEvents.visibility = View.GONE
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
