package com.playtecnologia.fitnessblehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playtecnologia.fitnessblehub.data.repository.BleRepository
import com.playtecnologia.fitnessblehub.domain.model.StoredBleDevice
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DevicesUiState(
    val bluetoothEnabled: Boolean = false,
    val storedDevices: List<StoredBleDevice> = emptyList(),
)

@HiltViewModel
class DevicesViewModel @Inject constructor(
    private val repository: BleRepository,
) : ViewModel() {

    val scannedDevices = repository.scannedDevices
    val isScanning = repository.isScanning
    val connectionSnapshot = repository.connectionSnapshot

    private val bluetoothEnabled = MutableStateFlow(repository.isBluetoothEnabled())

    val uiState: StateFlow<DevicesUiState> = combine(
        repository.storedDevices,
        bluetoothEnabled,
    ) { storedDevices, isBluetoothEnabled ->
        DevicesUiState(
            bluetoothEnabled = isBluetoothEnabled,
            storedDevices = storedDevices,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DevicesUiState(),
    )

    fun refreshBluetoothState() {
        bluetoothEnabled.value = repository.isBluetoothEnabled()
    }

    fun startScan() {
        refreshBluetoothState()
        repository.startScan()
    }

    fun stopScan() {
        repository.stopScan()
    }

    fun connect(address: String) {
        val device = scannedDevices.value.firstOrNull { it.address == address } ?: return
        repository.connect(device)
    }

    fun disconnect() {
        repository.disconnect()
    }

    fun toggleFavorite(address: String, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.setFavorite(address = address, isFavorite = isFavorite)
        }
    }
}

