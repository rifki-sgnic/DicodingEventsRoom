package com.mrifkii.dicodingevents.data.repository

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import com.mrifkii.dicodingevents.data.Result
import com.mrifkii.dicodingevents.data.local.room.EventDao
import com.mrifkii.dicodingevents.data.remote.response.Event
import com.mrifkii.dicodingevents.data.remote.response.ListEventsItem
import com.mrifkii.dicodingevents.data.remote.retrofit.ApiService
import kotlinx.coroutines.Dispatchers
import okio.IOException
import java.net.UnknownHostException
import com.mrifkii.dicodingevents.data.local.entity.Event as EventEntity
import com.mrifkii.dicodingevents.utils.Event as WrapperEvent

class EventRepository private constructor(
    private val apiService: ApiService,
    private val mEventDao: EventDao,
) {

    fun getEvents(active: String): LiveData<Result<List<ListEventsItem>>> =
        liveData(Dispatchers.IO) {
            emit(Result.Loading)
            try {
                val response = apiService.getEvents(active)
                val events = response.listEvents

                emit(Result.Success(events))
            } catch (t: Throwable) {
                Log.e("EventRepository", "Error getEvents: ${t.message}")
                emit(
                    when (t) {
                        is UnknownHostException -> Result.Error(WrapperEvent("No internet connection."))
                        is IOException -> Result.Error(WrapperEvent("Network error."))
                        else -> Result.Error(WrapperEvent("An error occurred."))
                    }
                )
            }
        }

    fun getDetailEvent(id: Int): LiveData<Result<Event>> = liveData(Dispatchers.IO) {
        emit(Result.Loading)
        try {
            val response = apiService.getDetailEvent(id)
            val event = response.event

            emit(Result.Success(event))
        } catch (t: Throwable) {
            Log.e("EventRepository", "Error getDetailEvent: ${t.message}")
            emit(
                when (t) {
                    is UnknownHostException -> Result.Error(WrapperEvent("No internet connection"))
                    is IOException -> Result.Error(WrapperEvent("Network error. Please check your connection."))
                    else -> Result.Error(WrapperEvent("Unexpected error occurred"))

                }
            )
        }
    }

    fun searchEvents(query: String): LiveData<Result<List<ListEventsItem>>> =
        liveData(Dispatchers.IO) {
            emit(Result.Loading)
            try {
                val response = apiService.getEvents(active = "-1", q = query)
                val events = response.listEvents

                emit(Result.Success(events))
            } catch (t: Throwable) {
                emit(
                    when (t) {
                        is UnknownHostException -> Result.Error(WrapperEvent("No internet connection"))
                        is IOException -> Result.Error(WrapperEvent("Network error. Please check your connection."))
                        else -> Result.Error(WrapperEvent("Unexpected error occurred"))

                    }
                )
            }
        }

    suspend fun getLatestEvent(): Result<ListEventsItem> {
        return try {
            val response = apiService.getEvents(active = "-1", limit = "1")
            val event = response.listEvents.first()

            Result.Success(event)
        } catch (t: Throwable) {
            when (t) {
                is UnknownHostException -> Result.Error(WrapperEvent("No internet connection"))
                is IOException -> Result.Error(WrapperEvent("Network error. Please check your connection."))
                else -> Result.Error(WrapperEvent("Unexpected error occurred"))

            }
        }
    }

    fun getFavoriteEvents(): LiveData<List<EventEntity>> = mEventDao.getFavoriteEvents()

    fun getFavoriteEventById(id: Int): LiveData<EventEntity?> = mEventDao.getFavoriteEventById(id)

    suspend fun insertFavoriteEvent(event: EventEntity) = mEventDao.insertFavoriteEvent(event)

    suspend fun deleteFavoriteEvent(event: EventEntity) = mEventDao.deleteFavoriteEvent(event)

    companion object {
        @Volatile
        private var instance: EventRepository? = null
        fun getInstance(
            apiService: ApiService, mEventDao: EventDao
        ): EventRepository = instance ?: synchronized(this) {
            instance ?: EventRepository(apiService, mEventDao)
        }.also { instance = it }
    }
}
