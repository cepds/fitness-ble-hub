package com.playtecnologia.fitnessblehub.domain.model

data class ConnectionSnapshot(
    val isConnecting: Boolean = false,
    val isConnected: Boolean = false,
    val device: DiscoveredBleDevice? = null,
    val batteryLevel: Int? = null,
    val heartRateBpm: Int? = null,
    val services: List<GattServiceSummary> = emptyList(),
    val payloads: List<CharacteristicPayload> = emptyList(),
    val metadata: List<ConnectionMetadata> = emptyList(),
    val statusMessage: String = "Sem conexão ativa",
)

data class GattServiceSummary(
    val uuid: String,
    val characteristics: List<String>,
)

data class CharacteristicPayload(
    val serviceUuid: String,
    val characteristicUuid: String,
    val payloadHex: String,
    val source: String,
    val capturedAt: Long,
)

data class ConnectionMetadata(
    val label: String,
    val value: String,
)

