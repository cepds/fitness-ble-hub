package com.playtecnologia.fitnessblehub.data.repository

import com.playtecnologia.fitnessblehub.domain.model.WorkoutExercise
import com.playtecnologia.fitnessblehub.domain.model.WorkoutProgram

object WorkoutCatalog {
    val programs = listOf(
        WorkoutProgram(
            id = "upper-a",
            title = "Superior A",
            focus = "Peito, ombro e tríceps",
            estimatedCalories = 280,
            exercises = listOf(
                WorkoutExercise(
                    id = "supino",
                    name = "Supino reto",
                    muscleGroup = "Peitoral",
                    suggestedWeight = "20-40 kg",
                    reps = "4 x 10",
                    restSeconds = 60,
                    sets = 4,
                    mediaHint = "Vídeo curto do movimento frontal",
                    tips = listOf("Escápulas encaixadas", "Pés firmes no chão", "Não travar o ombro"),
                ),
                WorkoutExercise(
                    id = "desenvolvimento",
                    name = "Desenvolvimento com halter",
                    muscleGroup = "Ombro",
                    suggestedWeight = "8-16 kg",
                    reps = "3 x 12",
                    restSeconds = 45,
                    sets = 3,
                    mediaHint = "GIF lateral do movimento",
                    tips = listOf("Suba alinhado", "Evite arquear a lombar", "Controle a descida"),
                ),
                WorkoutExercise(
                    id = "triceps",
                    name = "Tríceps corda",
                    muscleGroup = "Tríceps",
                    suggestedWeight = "15-25 kg",
                    reps = "3 x 15",
                    restSeconds = 40,
                    sets = 3,
                    mediaHint = "Imagem com postura do cotovelo",
                    tips = listOf("Cotovelos fixos", "Amplitude completa", "Não roubar com tronco"),
                ),
            ),
        ),
        WorkoutProgram(
            id = "lower-a",
            title = "Inferior A",
            focus = "Quadríceps e glúteos",
            estimatedCalories = 320,
            exercises = listOf(
                WorkoutExercise(
                    id = "agachamento",
                    name = "Agachamento livre",
                    muscleGroup = "Quadríceps / glúteos",
                    suggestedWeight = "20-60 kg",
                    reps = "4 x 8",
                    restSeconds = 75,
                    sets = 4,
                    mediaHint = "Vídeo lateral do movimento",
                    tips = listOf("Joelho acompanha o pé", "Desça com controle", "Ative o abdômen"),
                ),
                WorkoutExercise(
                    id = "legpress",
                    name = "Leg press",
                    muscleGroup = "Quadríceps",
                    suggestedWeight = "80-140 kg",
                    reps = "4 x 12",
                    restSeconds = 60,
                    sets = 4,
                    mediaHint = "GIF com amplitude correta",
                    tips = listOf("Não tirar quadril do banco", "Desça sem colapsar joelho", "Empurre pelo meio do pé"),
                ),
            ),
        ),
    )
}

