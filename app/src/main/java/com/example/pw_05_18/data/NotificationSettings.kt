package com.example.pw_05_18.data

import android.content.Context
import com.example.pw_05_18.data.entity.EventCategory

class NotificationSettings(context: Context) {
    private val prefs = context.getSharedPreferences("notifications", Context.MODE_PRIVATE)

    fun isEnabled(category: EventCategory): Boolean {
        return prefs.getBoolean(category.name, true)
    }

    fun setEnabled(category: EventCategory, enabled: Boolean) {
        prefs.edit().putBoolean(category.name, enabled).apply()
    }
}
