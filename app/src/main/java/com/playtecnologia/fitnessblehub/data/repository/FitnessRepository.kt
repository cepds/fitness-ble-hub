package com.playtecnologia.fitnessblehub.data.repository

import com.playtecnologia.fitnessblehub.data.local.dao.FoodEntryDao
import com.playtecnologia.fitnessblehub.data.local.dao.UserProfileDao
import com.playtecnologia.fitnessblehub.data.local.entity.FoodEntryEntity
import com.playtecnologia.fitnessblehub.data.local.entity.UserProfileEntity
import com.playtecnologia.fitnessblehub.domain.model.ActivityLevel
import com.playtecnologia.fitnessblehub.domain.model.FoodCatalogItem
import com.playtecnologia.fitnessblehub.domain.model.FoodEntry
import com.playtecnologia.fitnessblehub.domain.model.MealType
import com.playtecnologia.fitnessblehub.domain.model.Sex
import com.playtecnologia.fitnessblehub.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FitnessRepository @Inject constructor(
    private val userProfileDao: UserProfileDao,
    private val foodEntryDao: FoodEntryDao,
) {

    val profile: Flow<UserProfile?> = userProfileDao.observeProfile().map { entity ->
        entity?.toDomain()
    }

    val foodEntries: Flow<List<FoodEntry>> = foodEntryDao.observeRecent().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun saveProfile(profile: UserProfile) {
        userProfileDao.upsert(
            UserProfileEntity(
                name = profile.name,
                age = profile.age,
                sex = profile.sex.name,
                currentWeightKg = profile.currentWeightKg,
                targetWeightKg = profile.targetWeightKg,
                heightCm = profile.heightCm,
                activityLevel = profile.activityLevel.name,
            ),
        )
    }

    suspend fun addFoodEntry(
        food: FoodCatalogItem,
        quantityGrams: Double,
        mealType: MealType,
    ) {
        val factor = quantityGrams / 100.0
        foodEntryDao.insert(
            FoodEntryEntity(
                foodId = food.id,
                foodName = food.name,
                mealType = mealType.name,
                quantityGrams = quantityGrams,
                calories = food.caloriesPer100g * factor,
                protein = food.proteinPer100g * factor,
                carbs = food.carbsPer100g * factor,
                fat = food.fatPer100g * factor,
                consumedAt = System.currentTimeMillis(),
            ),
        )
    }

    fun searchFoods(query: String): List<FoodCatalogItem> = FoodCatalog.search(query)

    fun quickFoods(): List<FoodCatalogItem> = FoodCatalog.quickPicks()

    private fun UserProfileEntity.toDomain(): UserProfile {
        return UserProfile(
            name = name,
            age = age,
            sex = Sex.valueOf(sex),
            currentWeightKg = currentWeightKg,
            targetWeightKg = targetWeightKg,
            heightCm = heightCm,
            activityLevel = ActivityLevel.valueOf(activityLevel),
        )
    }

    private fun FoodEntryEntity.toDomain(): FoodEntry {
        return FoodEntry(
            id = id,
            foodId = foodId,
            foodName = foodName,
            mealType = MealType.valueOf(mealType),
            quantityGrams = quantityGrams,
            calories = calories,
            protein = protein,
            carbs = carbs,
            fat = fat,
            consumedAt = consumedAt,
        )
    }
}

