package com.playtecnologia.fitnessblehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playtecnologia.fitnessblehub.data.repository.BleRepository
import com.playtecnologia.fitnessblehub.data.repository.WorkoutCatalog
import com.playtecnologia.fitnessblehub.domain.model.ConnectionSnapshot
import com.playtecnologia.fitnessblehub.domain.model.WorkoutExercise
import com.playtecnologia.fitnessblehub.domain.model.WorkoutProgram
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TrainingUiState(
    val programs: List<WorkoutProgram> = emptyList(),
    val selectedProgramIndex: Int = 0,
    val selectedExerciseIndex: Int = 0,
    val currentSet: Int = 1,
    val remainingSeconds: Int = 0,
    val timerRunning: Boolean = false,
    val connectionSnapshot: ConnectionSnapshot = ConnectionSnapshot(),
) {
    val selectedProgram: WorkoutProgram?
        get() = programs.getOrNull(selectedProgramIndex)

    val selectedExercise: WorkoutExercise?
        get() = selectedProgram?.exercises?.getOrNull(selectedExerciseIndex)
}

@HiltViewModel
class TrainingViewModel @Inject constructor(
    bleRepository: BleRepository,
) : ViewModel() {

    private val selectedProgramIndex = MutableStateFlow(0)
    private val selectedExerciseIndex = MutableStateFlow(0)
    private val currentSet = MutableStateFlow(1)
    private val remainingSeconds = MutableStateFlow(
        WorkoutCatalog.programs.firstOrNull()?.exercises?.firstOrNull()?.restSeconds ?: 0,
    )
    private val timerRunning = MutableStateFlow(false)
    private var timerJob: Job? = null

    val uiState: StateFlow<TrainingUiState> = combine(
        bleRepository.connectionSnapshot,
        selectedProgramIndex,
        selectedExerciseIndex,
        currentSet,
        remainingSeconds,
        timerRunning,
    ) { values ->
        val connectionSnapshot = values[0] as ConnectionSnapshot
        val programIndex = values[1] as Int
        val exerciseIndex = values[2] as Int
        val set = values[3] as Int
        val remaining = values[4] as Int
        val running = values[5] as Boolean
        TrainingUiState(
            programs = WorkoutCatalog.programs,
            selectedProgramIndex = programIndex,
            selectedExerciseIndex = exerciseIndex,
            currentSet = set,
            remainingSeconds = remaining,
            timerRunning = running,
            connectionSnapshot = connectionSnapshot,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TrainingUiState(programs = WorkoutCatalog.programs),
    )

    fun selectProgram(index: Int) {
        selectedProgramIndex.value = index
        selectedExerciseIndex.value = 0
        currentSet.value = 1
        resetTimer()
    }

    fun selectExercise(index: Int) {
        selectedExerciseIndex.value = index
        currentSet.value = 1
        resetTimer()
    }

    fun toggleRestTimer() {
        val exercise = uiState.value.selectedExercise ?: return
        if (timerRunning.value) {
            pauseTimer()
            return
        }
        if (remainingSeconds.value <= 0) {
            remainingSeconds.value = exercise.restSeconds
        }
        timerRunning.value = true
        timerJob = viewModelScope.launch {
            while (remainingSeconds.value > 0) {
                delay(1_000)
                remainingSeconds.value = remainingSeconds.value - 1
            }
            timerRunning.value = false
            nextSetOrExercise()
        }
    }

    fun nextSetOrExercise() {
        val state = uiState.value
        val exercise = state.selectedExercise ?: return
        if (currentSet.value < exercise.sets) {
            currentSet.value = currentSet.value + 1
            return
        }
        val exercises = state.selectedProgram?.exercises.orEmpty()
        if (selectedExerciseIndex.value < exercises.lastIndex) {
            selectedExerciseIndex.value = selectedExerciseIndex.value + 1
            currentSet.value = 1
        }
        resetTimer()
    }

    fun adjustTimer(deltaSeconds: Int) {
        val exercise = uiState.value.selectedExercise ?: return
        val base = if (remainingSeconds.value > 0) remainingSeconds.value else exercise.restSeconds
        remainingSeconds.value = (base + deltaSeconds).coerceIn(0, 20 * 60)
    }

    fun resetTimer() {
        val exercise = uiState.value.selectedExercise
        timerJob?.cancel()
        timerJob = null
        timerRunning.value = false
        remainingSeconds.value = exercise?.restSeconds ?: 0
    }

    fun pauseTimer() {
        timerJob?.cancel()
        timerJob = null
        timerRunning.value = false
    }
}
