package com.playtecnologia.fitnessblehub.ui.screen.devices

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BluetoothConnected
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.playtecnologia.fitnessblehub.core.BlePermissions
import com.playtecnologia.fitnessblehub.domain.model.ConnectionSnapshot
import com.playtecnologia.fitnessblehub.domain.model.DeviceKind
import com.playtecnologia.fitnessblehub.domain.model.DiscoveredBleDevice
import com.playtecnologia.fitnessblehub.domain.model.StoredBleDevice
import com.playtecnologia.fitnessblehub.ui.viewmodel.DevicesViewModel

@Composable
fun DevicesScreen(viewModel: DevicesViewModel) {
    val context = LocalContext.current
    val uiState = viewModel.uiState.collectAsStateWithLifecycle().value
    val scannedDevices = viewModel.scannedDevices.collectAsStateWithLifecycle().value
    val isScanning = viewModel.isScanning.collectAsStateWithLifecycle().value
    val connectionSnapshot = viewModel.connectionSnapshot.collectAsStateWithLifecycle().value
    var permissionsGranted by remember { mutableStateOf(BlePermissions.hasAll(context)) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { result ->
        permissionsGranted = result.values.all { it }
        if (permissionsGranted) {
            viewModel.startScan()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.refreshBluetoothState()
        permissionsGranted = BlePermissions.hasAll(context)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(text = "Dispositivos BLE", style = MaterialTheme.typography.headlineMedium)
        }
        item {
            PermissionAndBluetoothCard(
                bluetoothEnabled = uiState.bluetoothEnabled,
                permissionsGranted = permissionsGranted,
                isScanning = isScanning,
                onRequestPermissions = {
                    permissionLauncher.launch(BlePermissions.requiredPermissions().toTypedArray())
                },
                onStartScan = viewModel::startScan,
                onStopScan = viewModel::stopScan,
            )
        }
        item {
            ActiveConnectionCard(
                snapshot = connectionSnapshot,
                onDisconnect = viewModel::disconnect,
            )
        }
        item {
            StoredDevicesCard(
                devices = uiState.storedDevices,
                onToggleFavorite = viewModel::toggleFavorite,
            )
        }
        item {
            Text(text = "Descobertos agora", style = MaterialTheme.typography.titleMedium)
        }
        items(scannedDevices, key = { it.address }) { device ->
            DiscoveredDeviceCard(
                device = device,
                onConnect = { viewModel.connect(device.address) },
            )
        }
    }
}

@Composable
private fun PermissionAndBluetoothCard(
    bluetoothEnabled: Boolean,
    permissionsGranted: Boolean,
    isScanning: Boolean,
    onRequestPermissions: () -> Unit,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
) {
    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = "Pré-requisitos", style = MaterialTheme.typography.titleMedium)
            Text(text = if (bluetoothEnabled) "Bluetooth habilitado" else "Bluetooth desligado")
            Text(text = if (permissionsGranted) "Permissões BLE concedidas" else "Permissões BLE pendentes")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (!permissionsGranted) {
                    Button(onClick = onRequestPermissions) {
                        Text("Conceder permissões")
                    }
                }
                if (permissionsGranted && !isScanning) {
                    Button(onClick = onStartScan) {
                        Text("Iniciar scan")
                    }
                }
                if (permissionsGranted && isScanning) {
                    OutlinedButton(onClick = onStopScan) {
                        Text("Parar scan")
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveConnectionCard(
    snapshot: ConnectionSnapshot,
    onDisconnect: () -> Unit,
) {
    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = "Conexão ativa", style = MaterialTheme.typography.titleMedium)
            Text(text = snapshot.statusMessage)
            snapshot.device?.let { device ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AssistChip(
                        onClick = {},
                        label = { Text(device.name) },
                        leadingIcon = { Icon(Icons.Outlined.BluetoothConnected, contentDescription = null) },
                    )
                    AssistChip(onClick = {}, label = { Text(device.kind.name) })
                }
                Text(text = device.address, style = MaterialTheme.typography.bodySmall)
            }
            if (snapshot.batteryLevel != null || snapshot.heartRateBpm != null) {
                Text(
                    text = "Bateria: ${snapshot.batteryLevel ?: "--"}%  |  FC: ${snapshot.heartRateBpm ?: "--"} bpm",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            snapshot.metadata.forEach { entry ->
                Text(text = "${entry.label}: ${entry.value}", style = MaterialTheme.typography.bodySmall)
            }
            snapshot.services.take(6).forEach { service ->
                Text(
                    text = "${service.uuid} -> ${service.characteristics.joinToString()}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            snapshot.payloads.take(6).forEach { payload ->
                Text(
                    text = "${payload.characteristicUuid} (${payload.source}) ${payload.payloadHex}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            if (snapshot.isConnected || snapshot.isConnecting) {
                OutlinedButton(onClick = onDisconnect) {
                    Text("Desconectar")
                }
            }
        }
    }
}

@Composable
private fun StoredDevicesCard(
    devices: List<StoredBleDevice>,
    onToggleFavorite: (String, Boolean) -> Unit,
) {
    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Dispositivos persistidos", style = MaterialTheme.typography.titleMedium)
            if (devices.isEmpty()) {
                Text(text = "Nenhum dispositivo persistido ainda.")
            } else {
                devices.take(8).forEach { device ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column {
                            Text(text = device.alias ?: device.name)
                            Text(text = "${device.kind.name} • ${device.address}", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { onToggleFavorite(device.address, !device.isFavorite) }) {
                            Icon(
                                imageVector = if (device.isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiscoveredDeviceCard(
    device: DiscoveredBleDevice,
    onConnect: () -> Unit,
) {
    Card {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(text = device.name, style = MaterialTheme.typography.titleMedium)
                    Text(text = device.address, style = MaterialTheme.typography.bodySmall)
                }
                AssistChip(onClick = {}, label = { Text(device.kind.humanLabel()) })
            }
            Text(text = "RSSI: ${device.rssi} dBm", style = MaterialTheme.typography.bodyMedium)
            if (device.serviceUuids.isNotEmpty()) {
                Text(
                    text = "Serviços anunciados: ${device.serviceUuids.joinToString()}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Button(onClick = onConnect) {
                Text("Conectar")
            }
        }
    }
}

private fun DeviceKind.humanLabel(): String {
    return when (this) {
        DeviceKind.SCALE -> "Balança"
        DeviceKind.WATCH -> "Relógio"
        DeviceKind.UNKNOWN -> "Genérico"
    }
}
