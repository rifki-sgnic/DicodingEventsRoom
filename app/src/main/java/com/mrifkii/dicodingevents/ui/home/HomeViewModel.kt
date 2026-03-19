package com.mrifkii.dicodingevents.ui.home

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import com.mrifkii.dicodingevents.data.repository.EventRepository

class HomeViewModel(private val eventRepository: EventRepository) : ViewModel() {
    private val _query = MutableLiveData<String>()

    val getUpcomingEvents = eventRepository.getEvents(UPCOMING_EVENT_PARAM)
    val getFinishedEvents = eventRepository.getEvents(FINISHED_EVENT_PARAM)
    val searchResults = _query.switchMap { query -> eventRepository.searchEvents(query) }

    fun searchQuery(query: String) {
        _query.value = query
    }

    companion object {
        private const val UPCOMING_EVENT_PARAM = "1"
        private const val FINISHED_EVENT_PARAM = "0"
    }
}