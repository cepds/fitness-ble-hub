package com.playtecnologia.fitnessblehub.core

import com.playtecnologia.fitnessblehub.domain.model.Sex
import com.playtecnologia.fitnessblehub.domain.model.UserProfile
import kotlin.math.max

data class CalorieTarget(
    val bmr: Double,
    val maintenanceCalories: Double,
    val fatLossTargetCalories: Double,
)

object FitnessGoalEngine {

    fun calculate(profile: UserProfile): CalorieTarget {
        val height = profile.heightCm ?: 170
        val bmr = when (profile.sex) {
            Sex.MALE -> 10 * profile.currentWeightKg + 6.25 * height - 5 * profile.age + 5
            Sex.FEMALE -> 10 * profile.currentWeightKg + 6.25 * height - 5 * profile.age - 161
        }
        val maintenance = bmr * profile.activityLevel.multiplier
        val target = max(maintenance - 500.0, 1200.0)
        return CalorieTarget(
            bmr = bmr,
            maintenanceCalories = maintenance,
            fatLossTargetCalories = target,
        )
    }
}
