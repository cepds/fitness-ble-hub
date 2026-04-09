package com.playtecnologia.fitnessblehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playtecnologia.fitnessblehub.data.repository.BleRepository
import com.playtecnologia.fitnessblehub.domain.model.BleEventRecord
import com.playtecnologia.fitnessblehub.domain.model.MeasurementRecord
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class MeasurementsUiState(
    val measurements: List<MeasurementRecord> = emptyList(),
    val rawEvents: List<BleEventRecord> = emptyList(),
)

@HiltViewModel
class MeasurementsViewModel @Inject constructor(
    repository: BleRepository,
) : ViewModel() {

    val uiState: StateFlow<MeasurementsUiState> = combine(
        repository.measurements,
        repository.bleEvents,
    ) { measurements, rawEvents ->
        MeasurementsUiState(
            measurements = measurements,
            rawEvents = rawEvents,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MeasurementsUiState(),
    )
}
