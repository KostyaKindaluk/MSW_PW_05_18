package com.example.pw_05_18.notifications

import android.R
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.pw_05_18.MainActivity
import com.example.pw_05_18.data.entity.BiogasEvent
import com.example.pw_05_18.data.entity.EventCategory

const val EXTRA_EVENT_ID = "event_id"
const val ACTION_CONFIRM = "confirm"
const val ACTION_SNOOZE = "snooze"
private const val SENSOR_CHANNEL = "sensor_channel"
private const val SENSOR_NOTIFICATION_ID = 1000000

class NotificationHelper(private val context: Context) {
    private val manager = NotificationManagerCompat.from(context)

    init {
        createChannel(
            EventCategory.TEMPERATURE.channelId, "Повідомлення про температуру",
            NotificationManagerCompat.IMPORTANCE_HIGH
        )
        createChannel(
            EventCategory.MAINTENANCE.channelId, "Нагадування про обслуговування",
            NotificationManagerCompat.IMPORTANCE_DEFAULT
        )
        createChannel(
            SENSOR_CHANNEL, "Поточні показники",
            NotificationManagerCompat.IMPORTANCE_LOW
        )
    }

    fun hasPermission(): Boolean {
        return manager.areNotificationsEnabled()
    }

    @SuppressLint("MissingPermission")
    fun showEvent(event: BiogasEvent) {
        if (!hasPermission()) return

        val priority = if (event.category == EventCategory.TEMPERATURE) {
            NotificationCompat.PRIORITY_HIGH
        } else {
            NotificationCompat.PRIORITY_DEFAULT
        }
        val notification = NotificationCompat.Builder(context, event.category.channelId)
            .setSmallIcon(R.drawable.ic_dialog_alert)
            .setContentTitle(event.category.title)
            .setContentText(event.text)
            .setPriority(priority)
            .setContentIntent(getDetailsIntent(event.id))
            .addAction(0, "Підтвердити", getActionIntent(event.id, ACTION_CONFIRM))
            .addAction(0, "Відкласти", getActionIntent(event.id, ACTION_SNOOZE))
            .addAction(0, "Деталі", getDetailsIntent(event.id))
            .build()
        manager.notify(event.id, notification)
    }

    @SuppressLint("MissingPermission")
    fun showTemperature(temperature: Double) {
        if (!hasPermission()) return

        val notification = NotificationCompat.Builder(context, SENSOR_CHANNEL)
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setContentTitle("Температура в реакторі")
            .setContentText(String.format("%.1f °C", temperature))
            .setOnlyAlertOnce(true)
            .setOngoing(true)
            .build()
        manager.notify(SENSOR_NOTIFICATION_ID, notification)
    }

    fun cancelEvent(eventId: Int) {
        manager.cancel(eventId)
    }

    fun cancelTemperature() {
        manager.cancel(SENSOR_NOTIFICATION_ID)
    }

    private fun createChannel(id: String, name: String, importance: Int) {
        val channel = NotificationChannelCompat.Builder(id, importance)
            .setName(name)
            .build()
        manager.createNotificationChannel(channel)
    }

    private fun getActionIntent(eventId: Int, action: String): PendingIntent {
        val intent = Intent(context, EventReceiver::class.java)
        intent.action = action
        intent.putExtra(EXTRA_EVENT_ID, eventId)
        return PendingIntent.getBroadcast(
            context, eventId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun getDetailsIntent(eventId: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        intent.putExtra(EXTRA_EVENT_ID, eventId)
        return PendingIntent.getActivity(
            context, eventId, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
