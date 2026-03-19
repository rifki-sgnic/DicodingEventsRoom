package com.mrifkii.dicodingevents.data

import com.mrifkii.dicodingevents.utils.Event

sealed class Result<out R> private constructor() {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val error: Event<String>) : Result<Nothing>()
    object Loading : Result<Nothing>()
}
