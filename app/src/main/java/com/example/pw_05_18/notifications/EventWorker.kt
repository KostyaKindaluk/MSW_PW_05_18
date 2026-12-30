package com.example.pw_05_18.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.pw_05_18.repository.EventRepository

class EventWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val eventId = inputData.getInt(EXTRA_EVENT_ID, 0)
        EventRepository.create(applicationContext).showEvent(eventId)
        return Result.success()
    }
}
