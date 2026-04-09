package com.playtecnologia.fitnessblehub.ble

import com.playtecnologia.fitnessblehub.domain.model.DeviceKind

data class BleMeasurementEvent(
    val deviceAddress: String,
    val deviceKind: DeviceKind,
    val metricType: String,
    val value: Double,
    val unit: String,
    val source: String,
    val rawPayloadHex: String?,
    val note: String?,
    val capturedAt: Long,
)

data class BleRawEvent(
    val deviceAddress: String,
    val serviceUuid: String,
    val characteristicUuid: String,
    val payloadHex: String,
    val source: String,
    val capturedAt: Long,
)

