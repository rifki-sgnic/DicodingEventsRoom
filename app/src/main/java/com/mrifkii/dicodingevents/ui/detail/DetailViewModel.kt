package com.mrifkii.dicodingevents.ui.detail

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.mrifkii.dicodingevents.data.repository.EventRepository
import kotlinx.coroutines.launch
import com.mrifkii.dicodingevents.data.local.entity.Event as EventEntity

class DetailViewModel(private val eventRepository: EventRepository) : ViewModel() {
    private val _eventId = MutableLiveData<Int>()

    fun getEventId(eventId: Int) {
        if (_eventId.value == null) {
            _eventId.value = eventId
        }
    }

    val getDetailEvent = _eventId.switchMap { id -> eventRepository.getDetailEvent(id) }

    val getFavoriteEventById =
        _eventId.switchMap { id -> eventRepository.getFavoriteEventById(id) }

    fun insertFavoriteEvent(event: EventEntity) {
        viewModelScope.launch {
            eventRepository.insertFavoriteEvent(event)
        }
    }

    fun deleteFavoriteEvent(event: EventEntity) {
        viewModelScope.launch {
            eventRepository.deleteFavoriteEvent(event)
        }
    }
}
