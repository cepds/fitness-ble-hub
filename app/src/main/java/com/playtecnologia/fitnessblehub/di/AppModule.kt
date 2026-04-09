package com.playtecnologia.fitnessblehub.di

import android.content.Context
import androidx.room.Room
import com.playtecnologia.fitnessblehub.data.local.AppDatabase
import com.playtecnologia.fitnessblehub.data.local.dao.BleEventDao
import com.playtecnologia.fitnessblehub.data.local.dao.DeviceDao
import com.playtecnologia.fitnessblehub.data.local.dao.FoodEntryDao
import com.playtecnologia.fitnessblehub.data.local.dao.MeasurementDao
import com.playtecnologia.fitnessblehub.data.local.dao.UserProfileDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "fitness_ble_hub.db",
        ).fallbackToDestructiveMigration().build()
    }

    @Provides
    fun provideDeviceDao(database: AppDatabase): DeviceDao = database.deviceDao()

    @Provides
    fun provideMeasurementDao(database: AppDatabase): MeasurementDao = database.measurementDao()

    @Provides
    fun provideBleEventDao(database: AppDatabase): BleEventDao = database.bleEventDao()

    @Provides
    fun provideUserProfileDao(database: AppDatabase): UserProfileDao = database.userProfileDao()

    @Provides
    fun provideFoodEntryDao(database: AppDatabase): FoodEntryDao = database.foodEntryDao()
}
