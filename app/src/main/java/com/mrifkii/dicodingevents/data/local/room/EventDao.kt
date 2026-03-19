package com.mrifkii.dicodingevents.data.local.room

import androidx.lifecycle.LiveData
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.mrifkii.dicodingevents.data.local.entity.Event

@Dao
interface EventDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavoriteEvent(event: Event)

    @Update
    suspend fun update(event: Event)

    @Delete
    suspend fun deleteFavoriteEvent(event: Event)

    @Query("SELECT * FROM event ORDER BY id ASC")
    fun getFavoriteEvents(): LiveData<List<Event>>

    @Query("SELECT * FROM event WHERE id = :id")
    fun getFavoriteEventById(id: Int): LiveData<Event?>
}
