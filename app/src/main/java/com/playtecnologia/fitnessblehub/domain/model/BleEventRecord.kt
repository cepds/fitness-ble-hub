package com.playtecnologia.fitnessblehub.domain.model

data class BleEventRecord(
    val id: Long,
    val deviceAddress: String,
    val serviceUuid: String,
    val characteristicUuid: String,
    val payloadHex: String,
    val source: String,
    val capturedAt: Long,
)

