package com.playtecnologia.fitnessblehub.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.playtecnologia.fitnessblehub.data.local.dao.BleEventDao
import com.playtecnologia.fitnessblehub.data.local.dao.DeviceDao
import com.playtecnologia.fitnessblehub.data.local.dao.FoodEntryDao
import com.playtecnologia.fitnessblehub.data.local.dao.MeasurementDao
import com.playtecnologia.fitnessblehub.data.local.dao.UserProfileDao
import com.playtecnologia.fitnessblehub.data.local.entity.BleEventEntity
import com.playtecnologia.fitnessblehub.data.local.entity.FoodEntryEntity
import com.playtecnologia.fitnessblehub.data.local.entity.MeasurementEntity
import com.playtecnologia.fitnessblehub.data.local.entity.StoredBleDeviceEntity
import com.playtecnologia.fitnessblehub.data.local.entity.UserProfileEntity

@Database(
    entities = [
        StoredBleDeviceEntity::class,
        MeasurementEntity::class,
        BleEventEntity::class,
        UserProfileEntity::class,
        FoodEntryEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deviceDao(): DeviceDao
    abstract fun measurementDao(): MeasurementDao
    abstract fun bleEventDao(): BleEventDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun foodEntryDao(): FoodEntryDao
}
