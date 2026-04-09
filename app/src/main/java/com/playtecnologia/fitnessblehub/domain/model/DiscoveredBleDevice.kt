package com.playtecnologia.fitnessblehub.domain.model

data class DiscoveredBleDevice(
    val address: String,
    val name: String,
    val kind: DeviceKind,
    val rssi: Int,
    val serviceUuids: List<String>,
    val manufacturerId: Int?,
    val manufacturerDataHex: String?,
    val scanRecordHex: String,
    val lastSeenEpochMs: Long,
)
