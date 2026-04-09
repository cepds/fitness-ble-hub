package com.playtecnologia.fitnessblehub.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.playtecnologia.fitnessblehub.data.local.entity.BleEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BleEventDao {

    @Query("SELECT * FROM ble_events ORDER BY capturedAt DESC LIMIT 200")
    fun observeRecent(): Flow<List<BleEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: BleEventEntity)
}

