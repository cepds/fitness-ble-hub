package com.playtecnologia.fitnessblehub.ui.screen.measurements

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.playtecnologia.fitnessblehub.domain.model.BleEventRecord
import com.playtecnologia.fitnessblehub.domain.model.MeasurementRecord
import com.playtecnologia.fitnessblehub.ui.viewmodel.MeasurementsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MeasurementsScreen(viewModel: MeasurementsViewModel) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(text = "Leituras e payloads", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Medições interpretadas", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Sempre que uma característica padrão é reconhecida, a leitura já sai normalizada para uso no app.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        items(state.measurements, key = { "m-${it.id}" }) { measurement ->
            MeasurementCard(measurement)
        }
        item {
            Card {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(text = "Payload bruto", style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Esses frames ajudam a fechar o protocolo real da balança e do relógio.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        items(state.rawEvents, key = { "e-${it.id}" }) { event ->
            EventCard(event)
        }
    }
}

@Composable
private fun MeasurementCard(measurement: MeasurementRecord) {
    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = measurement.metricType, style = MaterialTheme.typography.titleMedium)
            Text(text = "${measurement.value} ${measurement.unit}", style = MaterialTheme.typography.headlineSmall)
            Text(text = "${measurement.deviceKind.name} • ${measurement.deviceAddress}", style = MaterialTheme.typography.bodySmall)
            Text(text = "Fonte: ${measurement.source} • ${measurement.capturedAt.asDateLabel()}", style = MaterialTheme.typography.bodySmall)
            measurement.note?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall)
            }
            measurement.rawPayloadHex?.let {
                Text(text = it, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun EventCard(event: BleEventRecord) {
    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "${event.serviceUuid} / ${event.characteristicUuid}", style = MaterialTheme.typography.titleMedium)
            Text(text = event.payloadHex, style = MaterialTheme.typography.bodyMedium)
            Text(text = "${event.deviceAddress} • ${event.source}", style = MaterialTheme.typography.bodySmall)
            Text(text = event.capturedAt.asDateLabel(), style = MaterialTheme.typography.bodySmall)
        }
    }
}

private fun Long.asDateLabel(): String {
    return SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()).format(Date(this))
}
