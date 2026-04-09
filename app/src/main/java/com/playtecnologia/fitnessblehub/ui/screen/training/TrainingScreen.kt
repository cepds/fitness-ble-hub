package com.playtecnologia.fitnessblehub.ui.screen.training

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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.playtecnologia.fitnessblehub.domain.model.WorkoutExercise
import com.playtecnologia.fitnessblehub.ui.components.BulletRow
import com.playtecnologia.fitnessblehub.ui.components.DataPill
import com.playtecnologia.fitnessblehub.ui.components.HeroCard
import com.playtecnologia.fitnessblehub.ui.components.ListSelectionCard
import com.playtecnologia.fitnessblehub.ui.components.MediaPlaceholder
import com.playtecnologia.fitnessblehub.ui.components.MetricCard
import com.playtecnologia.fitnessblehub.ui.components.SectionCard
import com.playtecnologia.fitnessblehub.ui.components.SelectablePill
import com.playtecnologia.fitnessblehub.ui.theme.FitBlue
import com.playtecnologia.fitnessblehub.ui.theme.FitGreen
import com.playtecnologia.fitnessblehub.ui.theme.FitMuted
import com.playtecnologia.fitnessblehub.ui.viewmodel.TrainingUiState
import com.playtecnologia.fitnessblehub.ui.viewmodel.TrainingViewModel

@Composable
fun TrainingScreen(viewModel: TrainingViewModel) {
    val state = viewModel.uiState.collectAsStateWithLifecycle().value

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            TrainingHeroSection(state = state)
        }
        item {
            ProgramSection(
                state = state,
                onSelectProgram = viewModel::selectProgram,
            )
        }
        item {
            ExecutionSection(
                state = state,
                onSelectExercise = viewModel::selectExercise,
            )
        }
        item {
            TimerSection(
                state = state,
                onAdjustTimer = viewModel::adjustTimer,
                onResetTimer = viewModel::resetTimer,
                onToggleTimer = viewModel::toggleRestTimer,
                onNextSet = viewModel::nextSetOrExercise,
            )
        }
        item {
            WatchSection(state = state)
        }
        item {
            Spacer(modifier = Modifier.height(84.dp))
        }
    }
}

@Composable
private fun TrainingHeroSection(state: TrainingUiState) {
    val program = state.selectedProgram
    val exercise = state.selectedExercise
    HeroCard(
        title = exercise?.muscleGroup ?: "Treino",
        subtitle = exercise?.name ?: "Selecione um exercicio",
        value = exercise?.suggestedWeight ?: "--",
        tag = program?.title ?: "Programa",
        accent = FitGreen,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgramSection(
    state: TrainingUiState,
    onSelectProgram: (Int) -> Unit,
) {
    val program = state.selectedProgram

    SectionCard(title = "Plano do dia") {
        Text(
            text = "Escolha um bloco e o app acompanha exercicio atual, descanso e series.",
            style = MaterialTheme.typography.bodyMedium,
            color = FitMuted,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            state.programs.forEachIndexed { index, item ->
                SelectablePill(
                    text = item.title,
                    selected = index == state.selectedProgramIndex,
                    onClick = { onSelectProgram(index) },
                )
            }
        }
        program?.let {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MetricCard(
                    title = "Foco",
                    value = it.focus,
                    caption = "${it.exercises.size} exercicios",
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    title = "Estimativa",
                    value = "${it.estimatedCalories} kcal",
                    caption = "gasto do bloco",
                    modifier = Modifier.weight(1f),
                    accent = FitBlue,
                )
            }
        }
    }
}

@Composable
private fun ExecutionSection(
    state: TrainingUiState,
    onSelectExercise: (Int) -> Unit,
) {
    val exercise = state.selectedExercise

    SectionCard(title = "Execucao") {
        MediaPlaceholder(
            title = exercise?.mediaHint ?: "Midia do exercicio",
            subtitle = "Aqui entram GIF, video curto ou imagem guiando a tecnica.",
        )
        if (exercise != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                MetricCard(
                    title = "Reps",
                    value = exercise.reps,
                    caption = "por exercicio",
                    modifier = Modifier.weight(1f),
                )
                MetricCard(
                    title = "Series",
                    value = "${state.currentSet}/${exercise.sets}",
                    caption = "progresso atual",
                    modifier = Modifier.weight(1f),
                    accent = FitBlue,
                )
                MetricCard(
                    title = "Descanso",
                    value = formatSeconds(state.remainingSeconds),
                    caption = "entre series",
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                text = "Dicas de execucao",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
            )
            exercise.tips.forEach { tip ->
                BulletRow(text = tip)
            }
        }
        Text(
            text = "Treinos do dia",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            state.selectedProgram?.exercises.orEmpty().forEachIndexed { index, item ->
                ExerciseRow(
                    exercise = item,
                    selected = index == state.selectedExerciseIndex,
                    currentSet = if (index == state.selectedExerciseIndex) state.currentSet else null,
                    onClick = { onSelectExercise(index) },
                )
            }
        }
    }
}

@Composable
private fun TimerSection(
    state: TrainingUiState,
    onAdjustTimer: (Int) -> Unit,
    onResetTimer: () -> Unit,
    onToggleTimer: () -> Unit,
    onNextSet: () -> Unit,
) {
    val exercise = state.selectedExercise

    SectionCard(title = "Timer de descanso") {
        Text(
            text = "Contagem regressiva pronta para encaixar vibracao e avancar a serie seguinte.",
            style = MaterialTheme.typography.bodyMedium,
            color = FitMuted,
        )
        HeroCard(
            title = exercise?.name ?: "Sem exercicio selecionado",
            subtitle = "Serie ${state.currentSet} de ${exercise?.sets ?: "--"}",
            value = formatSeconds(state.remainingSeconds),
            tag = if (state.timerRunning) "Descanso em andamento" else "Pronto para iniciar",
            modifier = Modifier.fillMaxWidth(),
            accent = FitBlue,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = { onAdjustTimer(-15) },
            ) {
                Text("-15s")
            }
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = onResetTimer,
            ) {
                Text("Reset")
            }
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = { onAdjustTimer(15) },
            ) {
                Text("+15s")
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Button(
                modifier = Modifier.weight(1f),
                onClick = onToggleTimer,
            ) {
                Text(if (state.timerRunning) "Pausar" else "Iniciar descanso")
            }
            OutlinedButton(
                modifier = Modifier.weight(1f),
                onClick = onNextSet,
            ) {
                Text("Avancar serie")
            }
        }
    }
}

@Composable
private fun WatchSection(state: TrainingUiState) {
    SectionCard(title = "Relogio generico") {
        Text(
            text = "Quando o relogio expuser dados padrao, passos, FC e gasto entram aqui para fechar o saldo do treino.",
            style = MaterialTheme.typography.bodyMedium,
            color = FitMuted,
        )
        if (state.connectionSnapshot.device != null) {
            MetricCard(
                title = state.connectionSnapshot.device.name,
                value = state.connectionSnapshot.heartRateBpm?.let { "$it bpm" } ?: "--",
                caption = state.connectionSnapshot.batteryLevel?.let { "bateria $it%" } ?: state.connectionSnapshot.statusMessage,
                modifier = Modifier.fillMaxWidth(),
            )
            if (state.connectionSnapshot.metadata.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.connectionSnapshot.metadata.take(4).forEach { entry ->
                        DataPill(text = "${entry.label}: ${entry.value}")
                    }
                }
            }
        } else {
            BulletRow(text = "Conecte o relogio na aba Corpo para aproveitar scan BLE e descoberta de servicos.")
            BulletRow(text = "O parser vendor-specific continua plugavel para fechar o protocolo real depois.")
        }
    }
}

@Composable
private fun ExerciseRow(
    exercise: WorkoutExercise,
    selected: Boolean,
    currentSet: Int?,
    onClick: () -> Unit,
) {
    val suffix = currentSet?.let { "Serie $it/${exercise.sets}" } ?: exercise.suggestedWeight
    ListSelectionCard(
        title = exercise.name,
        subtitle = "${exercise.muscleGroup} | ${exercise.reps} | descanso ${formatSeconds(exercise.restSeconds)}",
        selected = selected,
        trailingText = suffix,
        onClick = onClick,
    )
}

private fun formatSeconds(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "%d:%02d".format(minutes, seconds)
}
