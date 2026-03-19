package com.mrifkii.dicodingevents.di

import android.content.Context
import com.mrifkii.dicodingevents.data.local.room.EventRoomDatabase
import com.mrifkii.dicodingevents.data.remote.retrofit.ApiConfig
import com.mrifkii.dicodingevents.data.repository.EventRepository
import com.mrifkii.dicodingevents.ui.SettingPreferences
import com.mrifkii.dicodingevents.ui.dataStore

object Injection {
    fun provideRepository(context: Context): EventRepository {
        val apiService = ApiConfig.getApiService()
        val database = EventRoomDatabase.getDatabase(context)
        val dao = database.eventDao()

        return EventRepository.getInstance(apiService, dao)
    }

    fun providePreference(context: Context): SettingPreferences {
        return SettingPreferences.getInstance(context.dataStore)

    }
}