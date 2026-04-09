package com.playtecnologia.fitnessblehub.domain.model

enum class Sex {
    MALE,
    FEMALE
}

enum class ActivityLevel(
    val label: String,
    val multiplier: Double,
) {
    SEDENTARY("Sedentário", 1.2),
    LIGHT("Leve", 1.375),
    MODERATE("Moderado", 1.55),
    HIGH("Alto", 1.725),
}

data class UserProfile(
    val name: String,
    val age: Int,
    val sex: Sex,
    val currentWeightKg: Double,
    val targetWeightKg: Double,
    val heightCm: Int?,
    val activityLevel: ActivityLevel,
)

