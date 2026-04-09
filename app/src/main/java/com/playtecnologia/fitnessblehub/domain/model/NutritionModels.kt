package com.playtecnologia.fitnessblehub.domain.model

enum class MealType(val label: String) {
    BREAKFAST("Café da manhã"),
    LUNCH("Almoço"),
    DINNER("Jantar"),
    SNACK("Lanche"),
}

data class FoodCatalogItem(
    val id: String,
    val name: String,
    val caloriesPer100g: Double,
    val proteinPer100g: Double,
    val carbsPer100g: Double,
    val fatPer100g: Double,
    val quickPick: Boolean = false,
)

data class FoodEntry(
    val id: Long,
    val foodId: String,
    val foodName: String,
    val mealType: MealType,
    val quantityGrams: Double,
    val calories: Double,
    val protein: Double,
    val carbs: Double,
    val fat: Double,
    val consumedAt: Long,
)

