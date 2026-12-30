package com.example.pw_05_18.repository

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.pw_05_18.data.NotificationSettings
import com.example.pw_05_18.data.SNOOZE_SECONDS
import com.example.pw_05_18.data.dao.EventDao
import com.example.pw_05_18.data.db.BiogasDatabase
import com.example.pw_05_18.data.entity.BiogasEvent
import com.example.pw_05_18.data.entity.EventCategory
import com.example.pw_05_18.data.entity.EventStatus
import com.example.pw_05_18.notifications.EXTRA_EVENT_ID
import com.example.pw_05_18.notifications.EventWorker
import com.example.pw_05_18.notifications.NotificationHelper
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow

class EventRepository(
    private val eventDao: EventDao,
    private val settings: NotificationSettings,
    private val notificationHelper: NotificationHelper,
    private val workManager: WorkManager
) {
    val events: Flow<List<BiogasEvent>> = eventDao.getEvents()

    fun hasPermission(): Boolean {
        return notificationHelper.hasPermission()
    }

    fun isEnabled(category: EventCategory): Boolean {
        return settings.isEnabled(category)
    }

    fun setEnabled(category: EventCategory, enabled: Boolean) {
        settings.setEnabled(category, enabled)
    }

    suspend fun planEvent(category: EventCategory, text: String, delaySeconds: Long) {
        val event = BiogasEvent(
            category = category,
            text = text,
            status = EventStatus.PLANNED,
            time = getTimeAfter(delaySeconds)
        )
        val eventId = eventDao.insertEvent(event).toInt()
        startWorker(eventId, delaySeconds)
    }

    suspend fun addTemperatureEvent(temperature: Double) {
        val event = BiogasEvent(
            category = EventCategory.TEMPERATURE,
            text = String.format("Перевищено норму: %.1f °C", temperature),
            status = EventStatus.PLANNED,
            time = System.currentTimeMillis()
        )
        showEvent(eventDao.insertEvent(event).toInt())
    }

    suspend fun showEvent(eventId: Int) {
        val event = eventDao.getEvent(eventId) ?: return
        if (event.status == EventStatus.CONFIRMED) return
        eventDao.updateStatus(eventId, EventStatus.SHOWN, System.currentTimeMillis())
        if (settings.isEnabled(event.category)) {
            notificationHelper.showEvent(event)
        }
    }

    suspend fun confirmEvent(eventId: Int) {
        workManager.cancelUniqueWork("event_$eventId")
        eventDao.updateStatus(eventId, EventStatus.CONFIRMED, System.currentTimeMillis())
        notificationHelper.cancelEvent(eventId)
    }

    suspend fun snoozeEvent(eventId: Int) {
        eventDao.updateStatus(eventId, EventStatus.SNOOZED, getTimeAfter(SNOOZE_SECONDS))
        notificationHelper.cancelEvent(eventId)
        startWorker(eventId, SNOOZE_SECONDS)
    }

    fun showTemperature(temperature: Double) {
        notificationHelper.showTemperature(temperature)
    }

    fun cancelTemperature() {
        notificationHelper.cancelTemperature()
    }

    private fun getTimeAfter(seconds: Long): Long {
        return System.currentTimeMillis() + seconds * 1000
    }

    private fun startWorker(eventId: Int, delaySeconds: Long) {
        val request = OneTimeWorkRequestBuilder<EventWorker>()
            .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
            .setInputData(workDataOf(EXTRA_EVENT_ID to eventId))
            .build()
        workManager.enqueueUniqueWork("event_$eventId", ExistingWorkPolicy.REPLACE, request)
    }

    companion object {
        fun create(context: Context): EventRepository {
            return EventRepository(
                BiogasDatabase.getDatabase(context).eventDao(),
                NotificationSettings(context),
                NotificationHelper(context),
                WorkManager.getInstance(context)
            )
        }
    }
}
