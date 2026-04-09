package com.playtecnologia.fitnessblehub.domain.model

data class WorkoutExercise(
    val id: String,
    val name: String,
    val muscleGroup: String,
    val suggestedWeight: String,
    val reps: String,
    val restSeconds: Int,
    val sets: Int,
    val mediaHint: String,
    val tips: List<String>,
)

data class WorkoutProgram(
    val id: String,
    val title: String,
    val focus: String,
    val estimatedCalories: Int,
    val exercises: List<WorkoutExercise>,
)

