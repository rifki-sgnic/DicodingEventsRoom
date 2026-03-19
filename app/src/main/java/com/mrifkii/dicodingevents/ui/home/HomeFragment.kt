package com.mrifkii.dicodingevents.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.mrifkii.dicodingevents.R
import com.mrifkii.dicodingevents.data.Result
import com.mrifkii.dicodingevents.databinding.FragmentHomeBinding
import com.mrifkii.dicodingevents.ui.EventAdapter
import com.mrifkii.dicodingevents.ui.ViewModelFactory
import com.mrifkii.dicodingevents.utils.Event

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val homeViewModel by viewModels<HomeViewModel> {
        ViewModelFactory.getInstance(requireActivity())
    }
    private var isSearching = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupSearchView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        // Upcoming Events
        val upcomingAdapter = EventUpcomingAdapter()
        binding.rvUpcomingEvents.layoutManager =
            LinearLayoutManager(requireActivity(), LinearLayoutManager.HORIZONTAL, false)
        binding.rvUpcomingEvents.adapter = upcomingAdapter

        // Finished Events
        val finishedAdapter = EventAdapter()
        binding.rvFinishedEvents.layoutManager = LinearLayoutManager(requireActivity())
        binding.rvFinishedEvents.adapter = finishedAdapter

        // Search Results
        val searchAdapter = EventAdapter()
        binding.rvSearchResults.layoutManager = LinearLayoutManager(requireActivity())
        binding.rvSearchResults.adapter = searchAdapter
    }

    private fun setupSearchView() {
        binding.edSearch.setOnEditorActionListener { textView, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH || actionId == EditorInfo.IME_ACTION_DONE) {
                val query = textView.text.toString()
                if (query.isNotEmpty()) {
                    setSearchMode(true)
                    homeViewModel.searchQuery(query)
                } else {
                    setSearchMode(false)
                }
                true
            } else {
                false
            }
        }

        binding.searchLayout.setEndIconOnClickListener {
            binding.edSearch.text?.clear()
            setSearchMode(false)
        }
    }

    private fun setSearchMode(searching: Boolean) {
        isSearching = searching
        binding.apply {
            if (isSearching) {
                homeMainLayout.visibility = View.GONE
                searchMainLayout.visibility = View.VISIBLE
            } else {
                homeMainLayout.visibility = View.VISIBLE
                searchMainLayout.visibility = View.GONE
                emptyStateSection.visibility = View.GONE
            }
        }
    }

    private fun observeViewModel() {
        homeViewModel.getUpcomingEvents.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                when (result) {
                    is Result.Loading -> {
                        showUpcomingLoading(true)
                        binding.tvUpcomingEmpty.visibility = View.GONE
                    }
                    is Result.Success -> {
                        showUpcomingLoading(false)
                        val events = result.data
                        (binding.rvUpcomingEvents.adapter as? EventUpcomingAdapter)?.submitList(events)
                        binding.upcomingContentSection.visibility = View.VISIBLE
                        if (events.isEmpty()) {
                            binding.rvUpcomingEvents.visibility = View.GONE
                            binding.tvUpcomingEmpty.visibility = View.VISIBLE
                        } else {
                            binding.rvUpcomingEvents.visibility = View.VISIBLE
                            binding.tvUpcomingEmpty.visibility = View.GONE
                        }
                    }
                    is Result.Error -> {
                        showUpcomingLoading(false)
                        binding.upcomingContentSection.visibility = View.VISIBLE
                        binding.rvUpcomingEvents.visibility = View.GONE
                        binding.tvUpcomingEmpty.visibility = View.VISIBLE
                        showSnackbar(result.error)
                    }
                }
            }
        }

        homeViewModel.getFinishedEvents.observe(viewLifecycleOwner) { result ->
            if (result != null) {
                when (result) {
                    is Result.Loading -> {
                        showFinishedLoading(true)
                        binding.tvFinishedEmpty.visibility = View.GONE
                    }
                    is Result.Success -> {
                        showFinishedLoading(false)
                        val events = result.data
                        (binding.rvFinishedEvents.adapter as? EventAdapter)?.submitList(events)
                        binding.finishedContentSection.visibility = View.VISIBLE
                        if (events.isEmpty()) {
                            binding.rvFinishedEvents.visibility = View.GONE
                            binding.tvFinishedEmpty.visibility = View.VISIBLE
                        } else {
                            binding.rvFinishedEvents.visibility = View.VISIBLE
                            binding.tvFinishedEmpty.visibility = View.GONE
                        }
                    }
                    is Result.Error -> {
                        showFinishedLoading(false)
                        binding.finishedContentSection.visibility = View.VISIBLE
                        binding.rvFinishedEvents.visibility = View.GONE
                        binding.tvFinishedEmpty.visibility = View.VISIBLE
                        showSnackbar(result.error)
                    }
                }
            }
        }

        homeViewModel.searchResults.observe(viewLifecycleOwner) { result ->
            if (result != null && isSearching) {
                when (result) {
                    is Result.Loading -> showSearchLoading(true)
                    is Result.Success -> {
                        showSearchLoading(false)
                        val events = result.data
                        (binding.rvSearchResults.adapter as? EventAdapter)?.submitList(events)
                        if (events.isEmpty()) {
                            binding.emptyStateSection.visibility = View.VISIBLE
                            binding.searchContentLayout.visibility = View.GONE
                        } else {
                            binding.emptyStateSection.visibility = View.GONE
                            binding.searchContentLayout.visibility = View.VISIBLE
                        }
                    }
                    is Result.Error -> {
                        showSearchLoading(false)
                        showSnackbar(result.error)
                        binding.emptyStateSection.visibility = View.VISIBLE
                        binding.searchContentLayout.visibility = View.GONE
                    }
                }
            }
        }
    }

    private fun showUpcomingLoading(isLoading: Boolean) {
        binding.shimmerUpcoming.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (isLoading) {
            binding.shimmerUpcoming.startShimmer()
            // Keep the container visible to maintain the linear flow
            binding.upcomingContentSection.visibility = View.GONE
        } else {
            binding.shimmerUpcoming.stopShimmer()
        }
    }

    private fun showFinishedLoading(isLoading: Boolean) {
        binding.shimmerFinished.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (isLoading) {
            binding.shimmerFinished.startShimmer()
            binding.finishedContentSection.visibility = View.GONE
        } else {
            binding.shimmerFinished.stopShimmer()
        }
    }

    private fun showSearchLoading(isLoading: Boolean) {
        binding.shimmerSearch.visibility = if (isLoading) View.VISIBLE else View.GONE
        if (isLoading) {
            binding.shimmerSearch.startShimmer()
            binding.searchContentLayout.visibility = View.GONE
            binding.emptyStateSection.visibility = View.GONE
        } else {
            binding.shimmerSearch.stopShimmer()
        }
    }

    private fun showSnackbar(event: Event<String>) {
        event.getContentIfNotHandled()?.let { message ->
            Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT)
                .apply {
                    anchorView = activity?.findViewById(R.id.nav_view)
                    show()
                }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
