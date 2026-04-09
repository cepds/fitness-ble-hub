package com.playtecnologia.fitnessblehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playtecnologia.fitnessblehub.data.repository.BleRepository
import com.playtecnologia.fitnessblehub.domain.model.MeasurementRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class DashboardUiState(
    val totalDevices: Int = 0,
    val favoriteDevices: Int = 0,
    val connectedDeviceName: String? = null,
    val connectionStatus: String = "Sem conexão ativa",
    val latestWeight: MeasurementRecord? = null,
    val latestHeartRate: MeasurementRecord? = null,
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    repository: BleRepository,
) : ViewModel() {

    val uiState: StateFlow<DashboardUiState> = combine(
        repository.storedDevices,
        repository.measurements,
        repository.connectionSnapshot,
    ) { devices, measurements, snapshot ->
        DashboardUiState(
            totalDevices = devices.size,
            favoriteDevices = devices.count { it.isFavorite },
            connectedDeviceName = snapshot.device?.name,
            connectionStatus = snapshot.statusMessage,
            latestWeight = measurements.firstOrNull { it.metricType == "weight" },
            latestHeartRate = measurements.firstOrNull { it.metricType == "heart_rate_bpm" },
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = DashboardUiState(),
    )
}

