package com.playtecnologia.fitnessblehub.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val deviceAddress: String,
    val deviceKind: String,
    val metricType: String,
    val value: Double,
    val unit: String,
    val capturedAt: Long,
    val source: String,
    val rawPayloadHex: String?,
    val note: String?,
)

