package com.playtecnologia.fitnessblehub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devices")
data class StoredBleDeviceEntity(
    @PrimaryKey val address: String,
    val name: String,
    val alias: String?,
    val kind: String,
    val lastSeenEpochMs: Long,
    val isFavorite: Boolean,
    val lastRssi: Int,
    val manufacturerId: Int?,
    val manufacturerDataHex: String?,
    val lastScanRecordHex: String?,
)
