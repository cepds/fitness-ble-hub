package com.playtecnologia.fitnessblehub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ble_events")
data class BleEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceAddress: String,
    val serviceUuid: String,
    val characteristicUuid: String,
    val payloadHex: String,
    val source: String,
    val capturedAt: Long,
)

