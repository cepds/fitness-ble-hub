package com.playtecnologia.fitnessblehub.domain.model

data class MeasurementRecord(
    val id: Long,
    val deviceAddress: String,
    val deviceKind: DeviceKind,
    val metricType: String,
    val value: Double,
    val unit: String,
    val capturedAt: Long,
    val source: String,
    val rawPayloadHex: String?,
    val note: String?,
)

