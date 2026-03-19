package com.mrifkii.dicodingevents.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.mrifkii.dicodingevents.data.repository.EventRepository
import com.mrifkii.dicodingevents.di.Injection
import com.mrifkii.dicodingevents.ui.detail.DetailViewModel
import com.mrifkii.dicodingevents.ui.favorite.FavoriteViewModel
import com.mrifkii.dicodingevents.ui.finished.FinishedViewModel
import com.mrifkii.dicodingevents.ui.home.HomeViewModel
import com.mrifkii.dicodingevents.ui.setting.SettingViewModel
import com.mrifkii.dicodingevents.ui.upcoming.UpcomingViewModel

class ViewModelFactory private constructor(
    private val eventRepository: EventRepository, private val pref: SettingPreferences
) : ViewModelProvider.NewInstanceFactory() {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        when (modelClass) {
            HomeViewModel::class.java -> {
                return HomeViewModel(eventRepository) as T
            }

            FinishedViewModel::class.java -> {
                return FinishedViewModel(eventRepository) as T
            }

            UpcomingViewModel::class.java -> {
                return UpcomingViewModel(eventRepository) as T
            }

            DetailViewModel::class.java -> {
                return DetailViewModel(eventRepository) as T
            }

            FavoriteViewModel::class.java -> {
                return FavoriteViewModel(eventRepository) as T
            }

            SettingViewModel::class.java -> {
                return SettingViewModel(pref) as T
            }

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: ViewModelFactory? = null

        @JvmStatic
        fun getInstance(context: Context): ViewModelFactory {
            if (INSTANCE == null) {
                synchronized(ViewModelFactory::class.java) {
                    INSTANCE = ViewModelFactory(
                        Injection.provideRepository(context),
                        Injection.providePreference(context)
                    )
                }
            }
            return INSTANCE as ViewModelFactory
        }

    }
}
