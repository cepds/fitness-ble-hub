package com.playtecnologia.fitnessblehub.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.playtecnologia.fitnessblehub.data.local.entity.StoredBleDeviceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DeviceDao {

    @Query("SELECT * FROM devices ORDER BY isFavorite DESC, lastSeenEpochMs DESC")
    fun observeAll(): Flow<List<StoredBleDeviceEntity>>

    @Query("SELECT * FROM devices WHERE address = :address LIMIT 1")
    suspend fun findByAddress(address: String): StoredBleDeviceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(device: StoredBleDeviceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(devices: List<StoredBleDeviceEntity>)

    @Query("UPDATE devices SET isFavorite = :isFavorite WHERE address = :address")
    suspend fun setFavorite(address: String, isFavorite: Boolean)
}
