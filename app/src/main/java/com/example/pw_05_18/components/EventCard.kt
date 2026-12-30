package com.example.pw_05_18.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pw_05_18.data.entity.BiogasEvent
import com.example.pw_05_18.data.entity.EventStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun EventCard(
    event: BiogasEvent,
    isOpened: Boolean,
    onConfirm: () -> Unit,
    onSnooze: () -> Unit
) {
    val timeFormat = SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())

    Card(
        colors = if (isOpened) {
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        } else {
            CardDefaults.cardColors()
        },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(event.text, fontWeight = FontWeight.Bold)
            InfoRow("Категорія:", event.category.title)
            InfoRow("Стан:", event.status.title)
            InfoRow("Час:", timeFormat.format(Date(event.time)))
            if (event.status != EventStatus.CONFIRMED) {
                Row {
                    TextButton(onClick = onConfirm) { Text("Підтвердити") }
                    TextButton(onClick = onSnooze) { Text("Відкласти") }
                }
            }
        }
    }
}
