package com.example.pw_05_18

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pw_05_18.data.TemperatureSource
import com.example.pw_05_18.notifications.EXTRA_EVENT_ID
import com.example.pw_05_18.repository.EventRepository
import com.example.pw_05_18.screens.EventScreen
import com.example.pw_05_18.ui.theme.PW_05_18Theme
import com.example.pw_05_18.viewmodel.EventViewModel
import com.example.pw_05_18.viewmodel.EventViewModelFactory

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = EventRepository.create(applicationContext)
        val temperatureSource = TemperatureSource(applicationContext)
        val openedEventId = intent.getIntExtra(EXTRA_EVENT_ID, 0)

        setContent {
            PW_05_18Theme {
                val viewModel: EventViewModel = viewModel(
                    factory = EventViewModelFactory(repository, temperatureSource, openedEventId)
                )

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    EventScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}
