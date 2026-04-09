package com.playtecnologia.fitnessblehub.domain.model

data class StoredBleDevice(
    val address: String,
    val name: String,
    val alias: String?,
    val kind: DeviceKind,
    val lastSeenEpochMs: Long,
    val isFavorite: Boolean,
    val lastRssi: Int,
    val manufacturerId: Int?,
    val manufacturerDataHex: String?,
    val lastScanRecordHex: String?,
)
