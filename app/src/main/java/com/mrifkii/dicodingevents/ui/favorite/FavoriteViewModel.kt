package com.mrifkii.dicodingevents.ui.favorite

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import com.mrifkii.dicodingevents.data.local.entity.Event
import com.mrifkii.dicodingevents.data.repository.EventRepository

class FavoriteViewModel(eventRepository: EventRepository) : ViewModel() {
    val getAllFavoriteEvents: LiveData<List<Event>> = eventRepository.getFavoriteEvents()
}
