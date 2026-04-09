package com.playtecnologia.fitnessblehub.core

import java.util.UUID

object BleUuid {
    val batteryService: UUID = uuid("0000180F-0000-1000-8000-00805F9B34FB")
    val batteryLevelCharacteristic: UUID = uuid("00002A19-0000-1000-8000-00805F9B34FB")

    val deviceInformationService: UUID = uuid("0000180A-0000-1000-8000-00805F9B34FB")
    val manufacturerNameCharacteristic: UUID = uuid("00002A29-0000-1000-8000-00805F9B34FB")
    val modelNumberCharacteristic: UUID = uuid("00002A24-0000-1000-8000-00805F9B34FB")
    val firmwareRevisionCharacteristic: UUID = uuid("00002A26-0000-1000-8000-00805F9B34FB")

    val heartRateService: UUID = uuid("0000180D-0000-1000-8000-00805F9B34FB")
    val heartRateMeasurementCharacteristic: UUID = uuid("00002A37-0000-1000-8000-00805F9B34FB")

    val weightScaleService: UUID = uuid("0000181D-0000-1000-8000-00805F9B34FB")
    val weightMeasurementCharacteristic: UUID = uuid("00002A9D-0000-1000-8000-00805F9B34FB")

    val bodyCompositionService: UUID = uuid("0000181B-0000-1000-8000-00805F9B34FB")
    val bodyCompositionMeasurementCharacteristic: UUID = uuid("00002A9C-0000-1000-8000-00805F9B34FB")

    val cccdDescriptor: UUID = uuid("00002902-0000-1000-8000-00805F9B34FB")

    fun short(uuid: UUID?): String = uuid?.toString()?.uppercase().orEmpty()

    fun uuid(value: String): UUID = UUID.fromString(value)
}

