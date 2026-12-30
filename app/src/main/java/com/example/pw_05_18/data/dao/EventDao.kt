package com.example.pw_05_18.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.pw_05_18.data.entity.BiogasEvent
import com.example.pw_05_18.data.entity.EventStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface EventDao {
    @Query("SELECT * FROM events ORDER BY id DESC")
    fun getEvents(): Flow<List<BiogasEvent>>

    @Query("SELECT * FROM events WHERE id = :eventId")
    suspend fun getEvent(eventId: Int): BiogasEvent?

    @Insert
    suspend fun insertEvent(event: BiogasEvent): Long

    @Query("UPDATE events SET status = :status, time = :time WHERE id = :eventId")
    suspend fun updateStatus(eventId: Int, status: EventStatus, time: Long)
}
