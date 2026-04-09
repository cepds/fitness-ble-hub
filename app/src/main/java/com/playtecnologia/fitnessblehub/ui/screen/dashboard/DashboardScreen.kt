package com.playtecnologia.fitnessblehub.ui.screen.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.playtecnologia.fitnessblehub.ui.viewmodel.DashboardUiState
import com.playtecnologia.fitnessblehub.ui.viewmodel.DashboardViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(viewModel: DashboardViewModel) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(text = "Fitness BLE Hub", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            Text(
                text = "Base nativa para balança BLE e relógio genérico com Room, Hilt, Compose e captura de GATT.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        item {
            SummaryCard(
                title = "Estado da conexão",
                body = state.connectionStatus,
                highlight = state.connectedDeviceName ?: "Nenhum dispositivo ativo",
            )
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Dispositivos",
                    value = state.totalDevices.toString(),
                    subtitle = "${state.favoriteDevices} favorito(s)",
                )
                MetricCard(
                    modifier = Modifier.weight(1f),
                    title = "Último peso",
                    value = state.latestWeight?.let { "${it.value} ${it.unit}" } ?: "--",
                    subtitle = state.latestWeight?.capturedAt?.asDateLabel() ?: "Sem leitura",
                )
            }
        }
        item {
            MetricCard(
                modifier = Modifier.fillMaxWidth(),
                title = "Última frequência cardíaca",
                value = state.latestHeartRate?.let { "${it.value.toInt()} ${it.unit}" } ?: "--",
                subtitle = state.latestHeartRate?.capturedAt?.asDateLabel() ?: "Sem leitura",
            )
        }
        item {
            GuidanceCard(state = state)
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    body: String,
    highlight: String,
) {
    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = highlight, style = MaterialTheme.typography.headlineSmall)
            Text(text = body, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MetricCard(
    modifier: Modifier = Modifier,
    title: String,
    value: String,
    subtitle: String,
) {
    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(text = value, style = MaterialTheme.typography.headlineSmall)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GuidanceCard(state: DashboardUiState) {
    val hints = buildList {
        add("Abra Dispositivos para pedir permissão e iniciar o scan BLE.")
        add("Conecte primeiro a balança e procure serviços 181D/181B ou payload proprietário.")
        add("No relógio Microwear X10, priorize bateria, heart rate e características vendor-specific.")
        if (state.connectedDeviceName != null) {
            add("A conexão ativa já está gravando payload bruto no banco local para análise.")
        }
    }

    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = "Próxima ação recomendada", style = MaterialTheme.typography.titleMedium)
            hints.forEach { hint ->
                Text(text = "• $hint", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

private fun Long.asDateLabel(): String {
    return SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(this))
}
