package com.example.pw_05_18.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class EventCategory(val title: String, val channelId: String) {
    TEMPERATURE("Температура", "temperature_channel"),
    MAINTENANCE("Обслуговування", "maintenance_channel")
}

enum class EventStatus(val title: String) {
    PLANNED("Заплановано"),
    SHOWN("Потребує уваги"),
    SNOOZED("Відкладено"),
    CONFIRMED("Підтверджено")
}

@Entity(tableName = "events")
data class BiogasEvent(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val category: EventCategory,
    val text: String,
    val status: EventStatus,
    val time: Long
)
