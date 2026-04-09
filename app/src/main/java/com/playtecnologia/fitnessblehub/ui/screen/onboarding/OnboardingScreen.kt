package com.playtecnologia.fitnessblehub.ui.screen.onboarding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.playtecnologia.fitnessblehub.domain.model.ActivityLevel
import com.playtecnologia.fitnessblehub.domain.model.Sex
import com.playtecnologia.fitnessblehub.ui.components.BulletRow
import com.playtecnologia.fitnessblehub.ui.components.HeroCard
import com.playtecnologia.fitnessblehub.ui.components.SectionCard
import com.playtecnologia.fitnessblehub.ui.components.SelectablePill
import com.playtecnologia.fitnessblehub.ui.theme.FitMuted
import com.playtecnologia.fitnessblehub.ui.viewmodel.OnboardingViewModel

@Composable
fun OnboardingScreen(viewModel: OnboardingViewModel) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    val totalSteps = 4

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        HeroCard(
            title = "Seu plano comeca aqui",
            subtitle = "Dois blocos principais: Corpo para resultado e Treino para execucao.",
            value = "FitSync",
            tag = "Onboarding rapido",
        )
        Text(
            text = "Passo ${step + 1} de $totalSteps",
            style = MaterialTheme.typography.labelLarge,
            color = FitMuted,
            fontWeight = FontWeight.SemiBold,
        )
        LinearProgressIndicator(
            progress = { (step + 1) / totalSteps.toFloat() },
            modifier = Modifier.fillMaxWidth(),
        )
        SectionCard(title = stepTitle(step)) {
            Text(
                text = stepDescription(step),
                style = MaterialTheme.typography.bodyMedium,
                color = FitMuted,
            )
            OutlinedTextField(
                value = stepValue(step, viewModel),
                onValueChange = { value -> updateStepValue(step, value, viewModel) },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stepLabel(step)) },
                keyboardOptions = KeyboardOptions(keyboardType = stepKeyboard(step)),
                singleLine = true,
            )
        }
        OptionalSetupSection(viewModel = viewModel)
        SectionCard(title = "Como o app vai decidir por voce") {
            BulletRow(text = "Calcula sua faixa calorica usando BMR e nivel de atividade.")
            BulletRow(text = "Subtrai 500 kcal para um deficit diario seguro.")
            BulletRow(text = "Combina peso, alimentacao, treino e sensores BLE no mesmo dashboard.")
        }
        viewModel.errorMessage?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (step > 0) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    onClick = { step -= 1 },
                ) {
                    Text("Voltar")
                }
            }
            Button(
                modifier = Modifier.weight(1f),
                onClick = {
                    if (step < totalSteps - 1) {
                        step += 1
                    } else {
                        viewModel.saveProfile()
                    }
                },
            ) {
                Text(if (step < totalSteps - 1) "Continuar" else if (viewModel.isSaving) "Salvando..." else "Entrar")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OptionalSetupSection(viewModel: OnboardingViewModel) {
    SectionCard(title = "Ajustes opcionais") {
        OutlinedTextField(
            value = viewModel.heightCm,
            onValueChange = viewModel::updateHeight,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Altura (cm)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
        )
        Text(
            text = "Sexo biologico",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Sex.entries.forEach { option ->
                SelectablePill(
                    text = if (option == Sex.MALE) "Homem" else "Mulher",
                    selected = viewModel.sex == option,
                    onClick = { viewModel.updateSex(option) },
                )
            }
        }
        Text(
            text = "Nivel de atividade",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ActivityLevel.entries.forEach { option ->
                SelectablePill(
                    text = option.label,
                    selected = viewModel.activityLevel == option,
                    onClick = { viewModel.updateActivityLevel(option) },
                )
            }
        }
    }
}

private fun stepTitle(step: Int): String {
    return when (step) {
        0 -> "Como voce quer ser chamado?"
        1 -> "Qual e a sua idade?"
        2 -> "Qual e o seu peso atual?"
        else -> "Qual e o seu peso alvo?"
    }
}

private fun stepDescription(step: Int): String {
    return when (step) {
        0 -> "Seu nome aparece nos cards e nos insights do plano."
        1 -> "Essa informacao entra no calculo do seu metabolismo basal."
        2 -> "Usamos o peso atual para definir a base do plano."
        else -> "Sua meta ajuda a acompanhar o ritmo de perda ao longo das semanas."
    }
}

private fun stepLabel(step: Int): String {
    return when (step) {
        0 -> "Nome"
        1 -> "Idade"
        2 -> "Peso atual (kg)"
        else -> "Peso alvo (kg)"
    }
}

private fun stepKeyboard(step: Int): KeyboardType {
    return when (step) {
        0 -> KeyboardType.Text
        1 -> KeyboardType.Number
        else -> KeyboardType.Decimal
    }
}

private fun stepValue(step: Int, viewModel: OnboardingViewModel): String {
    return when (step) {
        0 -> viewModel.name
        1 -> viewModel.age
        2 -> viewModel.currentWeight
        else -> viewModel.targetWeight
    }
}

private fun updateStepValue(step: Int, value: String, viewModel: OnboardingViewModel) {
    when (step) {
        0 -> viewModel.updateName(value)
        1 -> viewModel.updateAge(value)
        2 -> viewModel.updateCurrentWeight(value)
        else -> viewModel.updateTargetWeight(value)
    }
}
