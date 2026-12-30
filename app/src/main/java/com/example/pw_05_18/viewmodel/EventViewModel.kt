package com.example.pw_05_18.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw_05_18.data.MAX_TEMPERATURE
import com.example.pw_05_18.data.TemperatureSource
import com.example.pw_05_18.data.checkEvent
import com.example.pw_05_18.data.entity.BiogasEvent
import com.example.pw_05_18.data.entity.EventCategory
import com.example.pw_05_18.repository.EventRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class EventViewModel(
    private val repository: EventRepository,
    private val temperatureSource: TemperatureSource,
    openedEventId: Int
) : ViewModel() {
    val hasSensor = temperatureSource.hasSensor()

    private val _category = MutableStateFlow<EventCategory?>(null)
    val category: StateFlow<EventCategory?> = _category.asStateFlow()

    val events: StateFlow<List<BiogasEvent>> = combine(repository.events, _category) { events, category ->
        events.filter { category == null || it.category == category }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _openedEventId = MutableStateFlow(openedEventId)
    val openedEvent: StateFlow<BiogasEvent?> = combine(repository.events, _openedEventId) { events, id ->
        events.find { it.id == id }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _enabledCategories = MutableStateFlow(
        EventCategory.entries.filter { repository.isEnabled(it) }.toSet()
    )
    val enabledCategories: StateFlow<Set<EventCategory>> = _enabledCategories.asStateFlow()

    private val _temperature = MutableStateFlow<Double?>(null)
    val temperature: StateFlow<Double?> = _temperature.asStateFlow()

    private val _showTemperature = MutableStateFlow(false)
    val showTemperature: StateFlow<Boolean> = _showTemperature.asStateFlow()

    private val _hasPermission = MutableStateFlow(repository.hasPermission())
    val hasPermission: StateFlow<Boolean> = _hasPermission.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        if (hasSensor) {
            viewModelScope.launch {
                temperatureSource.getTemperatureFlow().collect { onTemperatureChange(it) }
            }
        }
    }

    fun updatePermission() {
        _hasPermission.value = repository.hasPermission()
    }

    fun onCategoryChange(category: EventCategory?) {
        _category.value = category
    }

    fun toggleCategory(category: EventCategory) {
        val enabled = category !in _enabledCategories.value
        repository.setEnabled(category, enabled)
        _enabledCategories.value = if (enabled) {
            _enabledCategories.value + category
        } else {
            _enabledCategories.value - category
        }
    }

    fun toggleTemperature() {
        _showTemperature.value = !_showTemperature.value
        val temperature = _temperature.value
        if (_showTemperature.value && temperature != null) {
            repository.showTemperature(temperature)
        } else {
            repository.cancelTemperature()
        }
    }

    fun planEvent(category: EventCategory, text: String, delay: String): Boolean {
        _message.value = checkEvent(text, delay)
        if (_message.value != null) return false
        viewModelScope.launch {
            repository.planEvent(category, text.trim(), delay.trim().toLong())
        }
        return true
    }

    fun confirmEvent(eventId: Int) {
        viewModelScope.launch { repository.confirmEvent(eventId) }
    }

    fun snoozeEvent(eventId: Int) {
        viewModelScope.launch { repository.snoozeEvent(eventId) }
    }

    fun closeEvent() {
        _openedEventId.value = 0
    }

    private suspend fun onTemperatureChange(value: Double) {
        val oldValue = _temperature.value
        _temperature.value = value
        if (_showTemperature.value) {
            repository.showTemperature(value)
        }
        if (oldValue != null && oldValue <= MAX_TEMPERATURE && value > MAX_TEMPERATURE) {
            repository.addTemperatureEvent(value)
        }
    }

    override fun onCleared() {
        repository.cancelTemperature()
    }
}
