package com.mrifkii.dicodingevents.ui.finished

import androidx.lifecycle.ViewModel
import com.mrifkii.dicodingevents.data.repository.EventRepository

class FinishedViewModel(eventRepository: EventRepository) : ViewModel() {
    val getFinishedEvents = eventRepository.getEvents(FINISHED_EVENT_PARAM)

    companion object {
        private const val FINISHED_EVENT_PARAM = "0"
    }
}