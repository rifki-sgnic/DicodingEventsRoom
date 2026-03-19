package com.mrifkii.dicodingevents.data.remote.retrofit

import com.mrifkii.dicodingevents.data.remote.response.EventDetailResponse
import com.mrifkii.dicodingevents.data.remote.response.EventResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    @GET("/events")
    suspend fun getEvents(
        @Query("active") active: String = "1",
        @Query("q") q: String? = null,
        @Query("limit") limit: String? = null
    ): EventResponse

    @GET("/events/{id}")
    suspend fun getDetailEvent(
        @Path("id") id: Int
    ): EventDetailResponse
}