package com.example.pw_05_18.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pw_05_18.components.ErrorMessage
import com.example.pw_05_18.components.EventCard
import com.example.pw_05_18.components.InputField
import com.example.pw_05_18.components.OptionButtons
import com.example.pw_05_18.components.ScreenTitle
import com.example.pw_05_18.components.SectionTitle
import com.example.pw_05_18.components.TemperaturePanel
import com.example.pw_05_18.data.entity.EventCategory
import com.example.pw_05_18.viewmodel.EventViewModel
import kotlinx.coroutines.delay

@Composable
fun EventScreen(viewModel: EventViewModel, modifier: Modifier = Modifier) {
    val message by viewModel.message.collectAsState()
    val hasPermission by viewModel.hasPermission.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        viewModel.updatePermission()
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLargeScreen = maxWidth > 600.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            ScreenTitle("Сповіщення біогазової установки")
            if (!hasPermission) {
                ErrorMessage("Немає дозволу на сповіщення")
            }
            message?.let { ErrorMessage(it) }

            if (isLargeScreen) {
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        ControlPanel(viewModel)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        EventsPanel(viewModel)
                    }
                }
            } else {
                ControlPanel(viewModel)
                EventsPanel(viewModel)
            }
        }
    }
}

@Composable
private fun ControlPanel(viewModel: EventViewModel) {
    val temperature by viewModel.temperature.collectAsState()
    val showTemperature by viewModel.showTemperature.collectAsState()
    val enabledCategories by viewModel.enabledCategories.collectAsState()

    TemperaturePanel(viewModel.hasSensor, temperature, showTemperature) {
        viewModel.toggleTemperature()
    }

    SectionTitle("Увімкнені сповіщення")
    for (category in EventCategory.entries) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = category in enabledCategories,
                onCheckedChange = { viewModel.toggleCategory(category) }
            )
            Text(category.title)
        }
    }

    EventForm(viewModel)
}

@Composable
private fun EventForm(viewModel: EventViewModel) {
    var category by rememberSaveable { mutableStateOf(EventCategory.MAINTENANCE) }
    var text by rememberSaveable { mutableStateOf("") }
    var delay by rememberSaveable { mutableStateOf("10") }

    SectionTitle("Нове нагадування")
    OptionButtons(
        title = "Категорія:",
        options = EventCategory.entries.map { it.title },
        selectedIndex = category.ordinal,
        onSelect = { category = EventCategory.entries[it] }
    )
    InputField(value = text, onValueChange = { text = it }, label = "Текст нагадування", isNumber = false)
    InputField(value = delay, onValueChange = { delay = it }, label = "Показати через, с")
    Button(
        onClick = {
            if (viewModel.planEvent(category, text, delay)) {
                text = ""
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
    ) {
        Text("Запланувати")
    }
}

@Composable
private fun EventsPanel(viewModel: EventViewModel) {
    val events by viewModel.events.collectAsState()
    val category by viewModel.category.collectAsState()
    val openedEvent by viewModel.openedEvent.collectAsState()

    openedEvent?.let { event ->
        SectionTitle("Деталі події")
        EventCard(
            event = event,
            isOpened = true,
            onConfirm = { viewModel.confirmEvent(event.id) },
            onSnooze = { viewModel.snoozeEvent(event.id) }
        )
        TextButton(onClick = { viewModel.closeEvent() }) { Text("Закрити деталі") }
    }

    SectionTitle("Події")
    OptionButtons(
        title = "Фільтр:",
        options = listOf("Усі") + EventCategory.entries.map { it.title },
        selectedIndex = category?.let { it.ordinal + 1 } ?: 0,
        onSelect = { viewModel.onCategoryChange(EventCategory.entries.getOrNull(it - 1)) }
    )
    if (events.isEmpty()) {
        Text("Подій немає")
    }
    for (event in events) {
        EventCard(
            event = event,
            isOpened = false,
            onConfirm = { viewModel.confirmEvent(event.id) },
            onSnooze = { viewModel.snoozeEvent(event.id) }
        )
    }
}
