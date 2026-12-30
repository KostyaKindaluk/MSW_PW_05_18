package com.example.pw_05_18.data

import kotlinx.coroutines.delay

const val MAX_TEMPERATURE = 40.0
const val SNOOZE_SECONDS = 15L

fun checkEvent(text: String, delay: String): String? {
    if (text.isBlank()) {
        return "Введіть текст нагадування"
    }
    val seconds = delay.trim().toLongOrNull()
    if (seconds == null || seconds !in 1..3600) {
        return "Час має бути цілим числом від 1 до 3600 секунд"
    }
    return null
}
