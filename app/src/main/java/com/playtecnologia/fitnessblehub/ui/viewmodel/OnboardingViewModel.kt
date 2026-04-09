package com.playtecnologia.fitnessblehub.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playtecnologia.fitnessblehub.data.repository.FitnessRepository
import com.playtecnologia.fitnessblehub.domain.model.ActivityLevel
import com.playtecnologia.fitnessblehub.domain.model.Sex
import com.playtecnologia.fitnessblehub.domain.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val repository: FitnessRepository,
) : ViewModel() {

    var name by mutableStateOf("")
        private set
    var age by mutableStateOf("")
        private set
    var currentWeight by mutableStateOf("")
        private set
    var targetWeight by mutableStateOf("")
        private set
    var heightCm by mutableStateOf("")
        private set
    var sex by mutableStateOf(Sex.MALE)
        private set
    var activityLevel by mutableStateOf(ActivityLevel.MODERATE)
        private set
    var errorMessage by mutableStateOf<String?>(null)
        private set
    var isSaving by mutableStateOf(false)
        private set

    fun updateName(value: String) {
        name = value
    }

    fun updateAge(value: String) {
        age = value
    }

    fun updateCurrentWeight(value: String) {
        currentWeight = value
    }

    fun updateTargetWeight(value: String) {
        targetWeight = value
    }

    fun updateHeight(value: String) {
        heightCm = value
    }

    fun updateSex(value: Sex) {
        sex = value
    }

    fun updateActivityLevel(value: ActivityLevel) {
        activityLevel = value
    }

    fun saveProfile() {
        val parsedAge = age.toIntOrNull()
        val parsedCurrentWeight = currentWeight.replace(",", ".").toDoubleOrNull()
        val parsedTargetWeight = targetWeight.replace(",", ".").toDoubleOrNull()
        val parsedHeight = heightCm.takeIf { it.isNotBlank() }?.toIntOrNull()

        when {
            name.isBlank() -> errorMessage = "Informe seu nome."
            parsedAge == null || parsedAge < 12 -> errorMessage = "Informe uma idade válida."
            parsedCurrentWeight == null || parsedCurrentWeight <= 0 -> errorMessage = "Informe um peso atual válido."
            parsedTargetWeight == null || parsedTargetWeight <= 0 -> errorMessage = "Informe um peso alvo válido."
            else -> {
                errorMessage = null
                isSaving = true
                viewModelScope.launch {
                    repository.saveProfile(
                        UserProfile(
                            name = name.trim(),
                            age = parsedAge,
                            sex = sex,
                            currentWeightKg = parsedCurrentWeight,
                            targetWeightKg = parsedTargetWeight,
                            heightCm = parsedHeight,
                            activityLevel = activityLevel,
                        ),
                    )
                    isSaving = false
                }
            }
        }
    }
}
