package com.playtecnologia.fitnessblehub.core

import com.playtecnologia.fitnessblehub.domain.model.ConnectionMetadata
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.util.UUID

data class ParsedMetric(
    val metricType: String,
    val value: Double,
    val unit: String,
    val note: String? = null,
)

data class ParsedPayloadResult(
    val metrics: List<ParsedMetric> = emptyList(),
    val metadata: List<ConnectionMetadata> = emptyList(),
)

object BlePayloadParser {

    fun parse(serviceUuid: UUID?, characteristicUuid: UUID, payload: ByteArray): ParsedPayloadResult {
        return when (characteristicUuid) {
            BleUuid.batteryLevelCharacteristic -> parseBattery(payload)
            BleUuid.heartRateMeasurementCharacteristic -> parseHeartRate(payload)
            BleUuid.weightMeasurementCharacteristic -> parseWeight(payload)
            BleUuid.bodyCompositionMeasurementCharacteristic -> parseBodyComposition(payload)
            BleUuid.manufacturerNameCharacteristic -> parseText("Fabricante", payload)
            BleUuid.modelNumberCharacteristic -> parseText("Modelo", payload)
            BleUuid.firmwareRevisionCharacteristic -> parseText("Firmware", payload)
            else -> {
                if (serviceUuid == BleUuid.deviceInformationService) {
                    parseText(BleUuid.short(characteristicUuid), payload)
                } else {
                    ParsedPayloadResult()
                }
            }
        }
    }

    private fun parseBattery(payload: ByteArray): ParsedPayloadResult {
        val level = payload.firstOrNull()?.toInt()?.and(0xFF) ?: return ParsedPayloadResult()
        return ParsedPayloadResult(
            metrics = listOf(ParsedMetric(metricType = "battery_percent", value = level.toDouble(), unit = "%")),
        )
    }

    private fun parseHeartRate(payload: ByteArray): ParsedPayloadResult {
        if (payload.size < 2) return ParsedPayloadResult()
        val flags = payload[0].toInt()
        val useUInt16 = flags and 0x01 != 0
        val bpm = if (useUInt16 && payload.size >= 3) {
            uint16(payload, 1).toDouble()
        } else {
            payload[1].toInt().and(0xFF).toDouble()
        }
        return ParsedPayloadResult(
            metrics = listOf(ParsedMetric(metricType = "heart_rate_bpm", value = bpm, unit = "bpm")),
        )
    }

    private fun parseWeight(payload: ByteArray): ParsedPayloadResult {
        if (payload.size < 3) return ParsedPayloadResult()
        val flags = payload[0].toInt().and(0xFF)
        val imperial = flags and 0x01 != 0
        val rawWeight = uint16(payload, 1)
        val weight = if (imperial) rawWeight * 0.01 else rawWeight * 0.005
        val unit = if (imperial) "lb" else "kg"
        val metrics = mutableListOf(
            ParsedMetric(metricType = "weight", value = weight, unit = unit),
        )
        if (flags and 0x08 != 0 && payload.size >= 7) {
            val bmi = uint16(payload, payload.size - 4) / 10.0
            metrics += ParsedMetric(metricType = "bmi", value = bmi, unit = "kg/m2")
        }
        return ParsedPayloadResult(metrics = metrics)
    }

    private fun parseBodyComposition(payload: ByteArray): ParsedPayloadResult {
        if (payload.size < 4) return ParsedPayloadResult()
        val bodyFatPercent = uint16(payload, 2) / 10.0
        return ParsedPayloadResult(
            metrics = listOf(
                ParsedMetric(
                    metricType = "body_fat_percent",
                    value = bodyFatPercent,
                    unit = "%",
                    note = "Leitura inferida do Body Composition Measurement padrão.",
                ),
            ),
        )
    }

    private fun parseText(label: String, payload: ByteArray): ParsedPayloadResult {
        val text = payload.toString(Charsets.UTF_8).trim().ifBlank { return ParsedPayloadResult() }
        return ParsedPayloadResult(
            metadata = listOf(ConnectionMetadata(label = label, value = text)),
        )
    }

    private fun uint16(payload: ByteArray, offset: Int): Int {
        if (offset + 2 > payload.size) return 0
        return ByteBuffer.wrap(payload, offset, 2).order(ByteOrder.LITTLE_ENDIAN).short.toInt().and(0xFFFF)
    }
}
