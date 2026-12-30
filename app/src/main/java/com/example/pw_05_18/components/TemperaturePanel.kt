package com.example.pw_05_18.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pw_05_18.data.MAX_TEMPERATURE

@Composable
fun TemperaturePanel(
    hasSensor: Boolean,
    temperature: Double?,
    showTemperature: Boolean,
    onToggle: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Датчик температури", fontWeight = FontWeight.Bold)
            if (!hasSensor) {
                Text("На пристрої немає датчика температури")
            } else {
                InfoRow(
                    "Поточне значення:",
                    if (temperature == null) "-" else String.format("%.1f °C", temperature)
                )
                InfoRow("Максимальна норма:", String.format("%.1f °C", MAX_TEMPERATURE))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = showTemperature, onCheckedChange = { onToggle() })
                    Text("Показувати у сповіщенні")
                }
            }
        }
    }
}
