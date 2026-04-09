package com.playtecnologia.fitnessblehub.core

import com.playtecnologia.fitnessblehub.domain.model.DeviceKind

object BleDeviceClassifier {

    fun classify(name: String?, serviceUuids: List<String>): DeviceKind {
        val normalizedName = name.orEmpty().lowercase()
        val normalizedServices = serviceUuids.map { it.lowercase() }

        if (
            normalizedServices.any {
                it == BleUuid.weightScaleService.toString().lowercase() ||
                    it == BleUuid.bodyCompositionService.toString().lowercase()
            }
        ) {
            return DeviceKind.SCALE
        }

        if (
            normalizedName.contains("scale") ||
            normalizedName.contains("body") ||
            normalizedName.contains("fat") ||
            normalizedName.contains("health") ||
            normalizedName.contains("weight") ||
            normalizedName.contains("kl0734") ||
            normalizedName.contains("fitdays") ||
            normalizedName.contains("okok")
        ) {
            return DeviceKind.SCALE
        }

        if (
            normalizedName.contains("microwear") ||
            normalizedName.contains("watch") ||
            normalizedName.contains("x10") ||
            normalizedName.contains("band") ||
            normalizedName.contains("mactive")
        ) {
            return DeviceKind.WATCH
        }

        if (
            normalizedServices.any {
                it == BleUuid.heartRateService.toString().lowercase() ||
                    it == BleUuid.deviceInformationService.toString().lowercase()
            }
        ) {
            return DeviceKind.WATCH
        }

        return DeviceKind.UNKNOWN
    }
}

