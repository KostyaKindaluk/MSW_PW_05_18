package com.example.pw_05_18.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.pw_05_18.repository.EventRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class EventReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val eventId = intent.getIntExtra(EXTRA_EVENT_ID, 0)
        val repository = EventRepository.create(context.applicationContext)
        val result = goAsync()

        CoroutineScope(Dispatchers.IO).launch {
            when (intent.action) {
                ACTION_CONFIRM -> repository.confirmEvent(eventId)
                ACTION_SNOOZE -> repository.snoozeEvent(eventId)
            }
            result.finish()
        }
    }
}
