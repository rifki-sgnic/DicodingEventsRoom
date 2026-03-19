package com.mrifkii.dicodingevents.ui.upcoming

import androidx.lifecycle.ViewModel
import com.mrifkii.dicodingevents.data.repository.EventRepository

class UpcomingViewModel(eventRepository: EventRepository) : ViewModel() {
    val getUpcomingEvents = eventRepository.getEvents(UPCOMING_EVENT_PARAM)

    companion object {
        private const val UPCOMING_EVENT_PARAM = "1"
    }
}