package com.playtecnologia.fitnessblehub.ui.screen.body

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.playtecnologia.fitnessblehub.core.BlePermissions
import com.playtecnologia.fitnessblehub.domain.model.BleEventRecord
import com.playtecnologia.fitnessblehub.domain.model.FoodCatalogItem
import com.playtecnologia.fitnessblehub.domain.model.FoodEntry
import com.playtecnologia.fitnessblehub.domain.model.MealType
import com.playtecnologia.fitnessblehub.domain.model.MeasurementRecord
import com.playtecnologia.fitnessblehub.ui.components.BulletRow
import com.playtecnologia.fitnessblehub.ui.components.DataPill
import com.playtecnologia.fitnessblehub.ui.components.HeroCard
import com.playtecnologia.fitnessblehub.ui.components.ListSelectionCard
import com.playtecnologia.fitnessblehub.ui.components.MetricCard
import com.playtecnologia.fitnessblehub.ui.components.SectionCard
import com.playtecnologia.fitnessblehub.ui.components.SelectablePill
import com.playtecnologia.fitnessblehub.ui.theme.FitBlue
import com.playtecnologia.fitnessblehub.ui.theme.FitDanger
import com.playtecnologia.fitnessblehub.ui.theme.FitGreen
import com.playtecnologia.fitnessblehub.ui.theme.FitMuted
import com.playtecnologia.fitnessblehub.ui.viewmodel.BodyUiState
import com.playtecnologia.fitnessblehub.ui.viewmodel.BodyViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BodyScreen(viewModel: BodyViewModel) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val state = viewModel.uiState.collectAsStateWithLifecycle().value
    var permissionsGranted by remember { mutableStateOf(BlePermissions.hasAll(context)) }
    var diagnosticCopied by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        permissionsGranted = result.values.all { it }
        if (permissionsGranted) {
            viewModel.startScan()
        }
    }

    LaunchedEffect(Unit) {
        permissionsGranted = BlePermissions.hasAll(context)
        viewModel.refreshBluetoothState()
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            BodyHeroSection(state = state)
        }
        item {
            BodyMetricsSection(state = state)
        }
        item {
            WeightSection(
                state = state,
                onWeightChange = viewModel::updateManualWeight,
                onSaveWeight = viewModel::saveManualWeight,
            )
        }
        item {
            FoodSection(
                state = state,
                onFoodQueryChange = viewModel::updateFoodQuery,
                onQuantityChange = viewModel::updateQuantity,
                onMealTypeChange = viewModel::updateMealType,
                onSelectFood = viewModel::selectFood,
                onAddFood = viewModel::addSelectedFood,
            )
        }
        item {
            DeviceSection(
                state = state,
                permissionsGranted = permissionsGranted,
                onRequestPermissions = {
                    permissionLauncher.launch(BlePermissions.requiredPermissions().toTypedArray())
                },
                onStartScan = viewModel::startScan,
                onStopScan = viewModel::stopScan,
                onConnect = viewModel::connect,
                onDisconnect = viewModel::disconnect,
            )
        }
        item {
            BluetoothDiagnosticsSection(
                state = state,
                diagnosticCopied = diagnosticCopied,
                onCopyDiagnostics = {
                    clipboardManager.setText(AnnotatedString(buildBluetoothDiagnosticReport(state)))
                    diagnosticCopied = true
                },
            )
        }
        item {
            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}

@Composable
private fun BodyHeroSection(state: BodyUiState) {
    val profile = state.profile
    val targetCalories = state.calorieTarget?.fatLossTargetCalories?.toInt() ?: 0
    val greeting = profile?.name?.takeIf { it.isNotBlank() } ?: "Atleta"

    HeroCard(
        title = "Dashboard metabolico",
        subtitle = "$greeting, seu plano une peso, alimentacao e gasto automatico.",
        value = if (targetCalories > 0) "$targetCalories kcal" else "-- kcal",
        tag = "Meta do dia",
    )
}

@Composable
private fun BodyMetricsSection(state: BodyUiState) {
    val calorieTarget = state.calorieTarget?.fatLossTargetCalories ?: 0.0
    val progress = if (calorieTarget > 0.0) {
        (state.caloriesConsumed / calorieTarget).coerceIn(0.0, 1.0).toFloat()
    } else {
        0f
    }
    val latestWeight = state.latestWeight?.value ?: state.profile?.currentWeightKg
    val targetWeight = state.profile?.targetWeightKg
    val remainingWeight = if (latestWeight != null && targetWeight != null) {
        (latestWeight - targetWeight).coerceAtLeast(0.0)
    } else {
        null
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                title = "Consumidas",
                value = state.caloriesConsumed.toInt().toString(),
                caption = "kcal de hoje",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Gastas",
                value = state.caloriesBurned.toInt().toString(),
                caption = "relogio + treino",
                modifier = Modifier.weight(1f),
                accent = FitBlue,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                title = "Peso atual",
                value = latestWeight?.let { formatWeight(it) } ?: "--",
                caption = targetWeight?.let { "meta ${formatWeight(it)}" } ?: "defina sua meta",
                modifier = Modifier.weight(1f),
            )
            MetricCard(
                title = "Saldo",
                value = "${state.calorieBalance.toInt()} kcal",
                caption = remainingWeight?.let { "faltam ${formatWeight(it)} para a meta" } ?: "acompanhe o ritmo",
                modifier = Modifier.weight(1f),
                accent = if (state.calorieBalance <= calorieTarget) FitGreen else FitDanger,
            )
        }
        SectionCard(title = "Ritmo do dia") {
            Text(
                text = "Voce ja consumiu ${state.caloriesConsumed.toInt()} kcal da sua janela de corte.",
                style = MaterialTheme.typography.bodyMedium,
                color = FitMuted,
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
            state.calorieTarget?.let {
                Text(
                    text = "BMR ${it.bmr.toInt()} | manutencao ${it.maintenanceCalories.toInt()} | deficit seguro -500",
                    style = MaterialTheme.typography.bodySmall,
                    color = FitMuted,
                )
            }
        }
    }
}

@Composable
private fun WeightSection(
    state: BodyUiState,
    onWeightChange: (String) -> Unit,
    onSaveWeight: () -> Unit,
) {
    SectionCard(title = "Peso e objetivo") {
        Text(
            text = "Registre manualmente ou conecte sua balanca BLE para puxar a leitura real.",
            style = MaterialTheme.typography.bodyMedium,
            color = FitMuted,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = state.manualWeightInput,
                onValueChange = onWeightChange,
                modifier = Modifier.weight(1f),
                label = { Text("Peso atual (kg)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            Button(
                modifier = Modifier.padding(top = 8.dp),
                onClick = onSaveWeight,
            ) {
                Text("Registrar")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            state.profile?.targetWeightKg?.let {
                DataPill(text = "Meta ${formatWeight(it)}")
            }
            state.latestWeight?.let {
                DataPill(text = "Ultima leitura ${formatWeight(it.value)}")
            }
        }
        if (state.weeklyWeights.isNotEmpty()) {
            Text(
                text = "Tendencia semanal",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            WeightTrendChart(points = state.weeklyWeights)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                state.weeklyWeights.firstOrNull()?.let {
                    Text(it.capturedAt.asDayLabel(), style = MaterialTheme.typography.bodySmall, color = FitMuted)
                }
                state.weeklyWeights.lastOrNull()?.let {
                    Text(it.capturedAt.asDayLabel(), style = MaterialTheme.typography.bodySmall, color = FitMuted)
                }
            }
        } else {
            BulletRow(text = "Quando voce registrar os primeiros pesos, o grafico semanal aparece aqui.")
        }
    }
}

@Composable
private fun WeightTrendChart(points: List<MeasurementRecord>) {
    val values = points.map { it.value.toFloat() }
    val min = values.minOrNull() ?: return
    val max = values.maxOrNull() ?: return
    val range = (max - min).takeIf { it > 0f } ?: 1f
    val lineColor = FitGreen

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
    ) {
        val stepX = if (values.size > 1) size.width / (values.size - 1) else 0f
        val path = Path()

        values.forEachIndexed { index, value ->
            val x = stepX * index
            val y = size.height - (((value - min) / range) * size.height)
            if (index == 0) {
                path.moveTo(x, y)
            } else {
                path.lineTo(x, y)
            }
            drawCircle(color = lineColor, radius = 7f, center = Offset(x, y))
        }

        drawPath(path = path, color = lineColor, style = Stroke(width = 5f))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FoodSection(
    state: BodyUiState,
    onFoodQueryChange: (String) -> Unit,
    onQuantityChange: (String) -> Unit,
    onMealTypeChange: (MealType) -> Unit,
    onSelectFood: (FoodCatalogItem) -> Unit,
    onAddFood: () -> Unit,
) {
    val selectedFood = state.selectedFood ?: state.foodSuggestions.firstOrNull() ?: state.quickFoods.firstOrNull()
    val quantity = state.quantityInput.replace(",", ".").toDoubleOrNull() ?: 0.0
    val previewCalories = selectedFood?.let { (it.caloriesPer100g * (quantity / 100.0)).toInt() } ?: 0

    SectionCard(title = "Alimentacao") {
        Text(
            text = "Busque na base, use refeicoes rapidas e lance a quantidade em gramas.",
            style = MaterialTheme.typography.bodyMedium,
            color = FitMuted,
        )
        OutlinedTextField(
            value = state.foodQuery,
            onValueChange = onFoodQueryChange,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Buscar alimento") },
            singleLine = true,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedTextField(
                value = state.quantityInput,
                onValueChange = onQuantityChange,
                modifier = Modifier.weight(1f),
                label = { Text("Quantidade (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )
            Button(
                modifier = Modifier.padding(top = 8.dp),
                onClick = onAddFood,
            ) {
                Text("Adicionar")
            }
        }
        Text(
            text = "Refeicao",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MealType.entries.forEach { mealType ->
                SelectablePill(
                    text = mealType.label,
                    selected = mealType == state.selectedMealType,
                    onClick = { onMealTypeChange(mealType) },
                )
            }
        }
        if (state.quickFoods.isNotEmpty()) {
            Text(
                text = "Refeicoes rapidas",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                state.quickFoods.forEach { item ->
                    SelectablePill(
                        text = item.name,
                        selected = state.selectedFood?.id == item.id,
                        onClick = { onSelectFood(item) },
                    )
                }
            }
        }
        selectedFood?.let { food ->
            MetricCard(
                title = food.name,
                value = "$previewCalories kcal",
                caption = "P ${food.proteinPer100g} | C ${food.carbsPer100g} | G ${food.fatPer100g} por 100g",
                modifier = Modifier.fillMaxWidth(),
            )
        }
        if (state.foodSuggestions.isNotEmpty()) {
            Text(
                text = "Sugestoes",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.foodSuggestions.take(5).forEach { item ->
                    ListSelectionCard(
                        title = item.name,
                        subtitle = "${item.caloriesPer100g.toInt()} kcal por 100g",
                        selected = state.selectedFood?.id == item.id,
                        trailingText = if (item.quickPick) "Rapido" else null,
                        onClick = { onSelectFood(item) },
                    )
                }
            }
        }
        if (state.foodEntriesToday.isNotEmpty()) {
            Text(
                text = "Consumo de hoje",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.foodEntriesToday.take(6).forEach { entry ->
                    FoodEntryRow(entry = entry)
                }
            }
        } else {
            BulletRow(text = "Seu primeiro alimento do dia aparece aqui junto com as calorias somadas.")
        }
    }
}

@Composable
private fun FoodEntryRow(entry: FoodEntry) {
    ListSelectionCard(
        title = entry.foodName,
        subtitle = "${entry.quantityGrams.toInt()} g | ${entry.mealType.label}",
        selected = false,
        trailingText = "${entry.calories.toInt()} kcal",
        onClick = {},
    )
}

@Composable
private fun DeviceSection(
    state: BodyUiState,
    permissionsGranted: Boolean,
    onRequestPermissions: () -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onConnect: (String) -> Unit,
    onDisconnect: () -> Unit,
) {
    SectionCard(title = "Balanca BLE e relogio") {
        Text(
            text = "A balanca entra por BLE direto. O relogio generico fica pronto para scan, leitura de bateria, FC e payloads vendor-specific.",
            style = MaterialTheme.typography.bodyMedium,
            color = FitMuted,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            MetricCard(
                title = "Bluetooth",
                value = if (state.bluetoothEnabled) "Ligado" else "Desligado",
                caption = if (permissionsGranted) "permissoes ok" else "permissoes pendentes",
                modifier = Modifier.weight(1f),
                accent = if (state.bluetoothEnabled) FitGreen else FitDanger,
            )
            MetricCard(
                title = "Scan",
                value = if (state.isScanning) "Ativo" else "Parado",
                caption = "${state.scannedDevices.size} aparelhos",
                modifier = Modifier.weight(1f),
                accent = FitBlue,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (!permissionsGranted) {
                Button(onClick = onRequestPermissions) {
                    Text("Permitir BLE")
                }
            }
            if (permissionsGranted && !state.isScanning) {
                Button(onClick = onStartScan) {
                    Text("Buscar aparelhos")
                }
            }
            if (permissionsGranted && state.isScanning) {
                OutlinedButton(onClick = onStopScan) {
                    Text("Parar busca")
                }
            }
        }
        Text(
            text = state.connectionSnapshot.statusMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = FitMuted,
        )
        state.connectionSnapshot.device?.let { device ->
            MetricCard(
                title = "Conectado",
                value = device.name,
                caption = "${deviceKindLabel(device.kind.name)} | ${device.address}",
                modifier = Modifier.fillMaxWidth(),
                accent = FitGreen,
            )
            if (state.connectionSnapshot.batteryLevel != null || state.connectionSnapshot.heartRateBpm != null) {
                Text(
                    text = "Bateria ${state.connectionSnapshot.batteryLevel ?: "--"}% | FC ${state.connectionSnapshot.heartRateBpm ?: "--"} bpm",
                    style = MaterialTheme.typography.bodySmall,
                    color = FitMuted,
                )
            }
            OutlinedButton(onClick = onDisconnect) {
                Text("Desconectar")
            }
        }
        if (state.scannedDevices.isNotEmpty()) {
            Text(
                text = "Detectados agora",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.scannedDevices.take(4).forEach { device ->
                    ListSelectionCard(
                        title = device.name,
                        subtitle = buildDeviceSubtitle(device),
                        selected = state.connectionSnapshot.device?.address == device.address,
                        trailingText = "Conectar",
                        onClick = { onConnect(device.address) },
                    )
                }
            }
        } else {
            BulletRow(text = "Com a busca ativa, os aparelhos proximos aparecem aqui com prioridade para balanca e relogio.")
        }
    }
}

@Composable
private fun BluetoothDiagnosticsSection(
    state: BodyUiState,
    diagnosticCopied: Boolean,
    onCopyDiagnostics: () -> Unit,
) {
    SectionCard(title = "Diagnostico BLE") {
        Text(
            text = "Esse bloco junta o que mais importa para fechar o protocolo: advertisement, servicos, characteristics e payloads.",
            style = MaterialTheme.typography.bodyMedium,
            color = FitMuted,
        )
        Button(onClick = onCopyDiagnostics) {
            Text(if (diagnosticCopied) "Diagnostico copiado" else "Copiar diagnostico BLE")
        }
        state.connectionSnapshot.device?.let { connected ->
            MetricCard(
                title = "Sessao atual",
                value = connected.name,
                caption = connected.address,
                modifier = Modifier.fillMaxWidth(),
                accent = FitBlue,
            )
        }
        if (state.connectionSnapshot.services.isNotEmpty()) {
            Text(
                text = "Services descobertos",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.connectionSnapshot.services.take(6).forEach { service ->
                    ListSelectionCard(
                        title = service.uuid,
                        subtitle = service.characteristics.joinToString(separator = " | "),
                        selected = false,
                        onClick = {},
                    )
                }
            }
        }
        if (state.connectionSnapshot.payloads.isNotEmpty()) {
            Text(
                text = "Payloads recentes",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.connectionSnapshot.payloads.take(6).forEach { payload ->
                    ListSelectionCard(
                        title = "${payload.serviceUuid} / ${payload.characteristicUuid}",
                        subtitle = payload.payloadHex,
                        selected = false,
                        trailingText = payload.source,
                        onClick = {},
                    )
                }
            }
        }
        if (state.recentBleEvents.isNotEmpty()) {
            Text(
                text = "Eventos persistidos",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.recentBleEvents.take(4).forEach { event ->
                    BleEventRow(event = event)
                }
            }
        }
    }
}

@Composable
private fun BleEventRow(event: BleEventRecord) {
    ListSelectionCard(
        title = "${event.serviceUuid} / ${event.characteristicUuid}",
        subtitle = "${event.payloadHex} | ${event.capturedAt.asDateTimeLabel()}",
        selected = false,
        trailingText = event.source,
        onClick = {},
    )
}

private fun buildDeviceSubtitle(device: com.playtecnologia.fitnessblehub.domain.model.DiscoveredBleDevice): String {
    val manufacturer = device.manufacturerId?.let { "mfr 0x${it.toString(16).uppercase(Locale.US)}" } ?: "mfr --"
    val services = if (device.serviceUuids.isNotEmpty()) device.serviceUuids.joinToString(limit = 2) else "sem service UUID"
    return "${deviceKindLabel(device.kind.name)} | RSSI ${device.rssi} | $manufacturer | $services"
}

private fun buildBluetoothDiagnosticReport(state: BodyUiState): String {
    val builder = StringBuilder()
    builder.appendLine("FitSync BLE diagnostic")
    builder.appendLine("status=${state.connectionSnapshot.statusMessage}")
    builder.appendLine("bluetoothEnabled=${state.bluetoothEnabled}")
    builder.appendLine("isScanning=${state.isScanning}")
    builder.appendLine()
    builder.appendLine("scanned_devices:")
    state.scannedDevices.forEach { device ->
        builder.appendLine("- name=${device.name}")
        builder.appendLine("  address=${device.address}")
        builder.appendLine("  kind=${device.kind}")
        builder.appendLine("  rssi=${device.rssi}")
        builder.appendLine("  services=${device.serviceUuids.joinToString()}")
        builder.appendLine("  manufacturerId=${device.manufacturerId?.let { "0x${it.toString(16).uppercase(Locale.US)}" } ?: "--"}")
        builder.appendLine("  manufacturerData=${device.manufacturerDataHex ?: "--"}")
        builder.appendLine("  scanRecord=${device.scanRecordHex.ifBlank { "--" }}")
    }
    builder.appendLine()
    builder.appendLine("connection:")
    builder.appendLine("device=${state.connectionSnapshot.device?.name ?: "--"}")
    builder.appendLine("address=${state.connectionSnapshot.device?.address ?: "--"}")
    builder.appendLine("battery=${state.connectionSnapshot.batteryLevel ?: "--"}")
    builder.appendLine("heartRate=${state.connectionSnapshot.heartRateBpm ?: "--"}")
    builder.appendLine("services:")
    state.connectionSnapshot.services.forEach { service ->
        builder.appendLine("- ${service.uuid}: ${service.characteristics.joinToString()}")
    }
    builder.appendLine("metadata:")
    state.connectionSnapshot.metadata.forEach { item ->
        builder.appendLine("- ${item.label}: ${item.value}")
    }
    builder.appendLine("payloads:")
    state.connectionSnapshot.payloads.forEach { payload ->
        builder.appendLine("- ${payload.source} ${payload.serviceUuid}/${payload.characteristicUuid}: ${payload.payloadHex}")
    }
    builder.appendLine("persisted_events:")
    state.recentBleEvents.forEach { event ->
        builder.appendLine("- ${event.source} ${event.serviceUuid}/${event.characteristicUuid}: ${event.payloadHex}")
    }
    return builder.toString()
}

private fun formatWeight(value: Double): String = String.format(Locale.US, "%.1f kg", value)

private fun Long.asDayLabel(): String = SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(this))

private fun Long.asDateTimeLabel(): String = SimpleDateFormat("dd/MM HH:mm:ss", Locale.getDefault()).format(Date(this))

private fun deviceKindLabel(kind: String): String {
    return when (kind) {
        "SCALE" -> "Balanca"
        "WATCH" -> "Relogio"
        else -> "Generico"
    }
}
