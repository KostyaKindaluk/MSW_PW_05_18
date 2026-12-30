package com.example.pw_05_18.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.pw_05_18.data.TemperatureSource
import com.example.pw_05_18.repository.EventRepository

class EventViewModelFactory(
    private val repository: EventRepository,
    private val temperatureSource: TemperatureSource,
    private val openedEventId: Int
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(EventViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return EventViewModel(repository, temperatureSource, openedEventId) as T
        }
        throw IllegalArgumentException("Невідомий клас ViewModel")
    }
}
