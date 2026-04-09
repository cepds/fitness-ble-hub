package com.playtecnologia.fitnessblehub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 0,
    val name: String,
    val age: Int,
    val sex: String,
    val currentWeightKg: Double,
    val targetWeightKg: Double,
    val heightCm: Int?,
    val activityLevel: String,
)

