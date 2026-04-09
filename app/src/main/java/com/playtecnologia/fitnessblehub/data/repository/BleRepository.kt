package com.playtecnologia.fitnessblehub.data.repository

import com.playtecnologia.fitnessblehub.ble.AndroidBleConnector
import com.playtecnologia.fitnessblehub.ble.AndroidBleScanner
import com.playtecnologia.fitnessblehub.data.local.dao.BleEventDao
import com.playtecnologia.fitnessblehub.data.local.dao.DeviceDao
import com.playtecnologia.fitnessblehub.data.local.dao.MeasurementDao
import com.playtecnologia.fitnessblehub.data.local.entity.BleEventEntity
import com.playtecnologia.fitnessblehub.data.local.entity.MeasurementEntity
import com.playtecnologia.fitnessblehub.data.local.entity.StoredBleDeviceEntity
import com.playtecnologia.fitnessblehub.domain.model.BleEventRecord
import com.playtecnologia.fitnessblehub.domain.model.DeviceKind
import com.playtecnologia.fitnessblehub.domain.model.DiscoveredBleDevice
import com.playtecnologia.fitnessblehub.domain.model.MeasurementRecord
import com.playtecnologia.fitnessblehub.domain.model.StoredBleDevice
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BleRepository @Inject constructor(
    private val scanner: AndroidBleScanner,
    private val connector: AndroidBleConnector,
    private val deviceDao: DeviceDao,
    private val measurementDao: MeasurementDao,
    private val bleEventDao: BleEventDao,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val scannedDevices: StateFlow<List<DiscoveredBleDevice>> = scanner.scannedDevices
    val isScanning = scanner.isScanning
    val connectionSnapshot = connector.snapshot

    val storedDevices: Flow<List<StoredBleDevice>> = deviceDao.observeAll().map { devices ->
        devices.map { it.toDomain() }
    }

    val measurements: Flow<List<MeasurementRecord>> = measurementDao.observeRecent().map { items ->
        items.map { it.toDomain() }
    }

    val bleEvents: Flow<List<BleEventRecord>> = bleEventDao.observeRecent().map { items ->
        items.map { it.toDomain() }
    }

    init {
        scope.launch {
            scannedDevices.collect { devices ->
                devices.forEach { device ->
                    val existing = deviceDao.findByAddress(device.address)
                    deviceDao.upsert(
                        StoredBleDeviceEntity(
                            address = device.address,
                            name = device.name,
                            alias = existing?.alias,
                            kind = device.kind.name,
                            lastSeenEpochMs = device.lastSeenEpochMs,
                            isFavorite = existing?.isFavorite ?: false,
                            lastRssi = device.rssi,
                            manufacturerId = device.manufacturerId,
                            manufacturerDataHex = device.manufacturerDataHex,
                            lastScanRecordHex = device.scanRecordHex,
                        ),
                    )
                }
            }
        }

        scope.launch {
            connector.measurementEvents.collect { event ->
                measurementDao.insert(
                    MeasurementEntity(
                        deviceAddress = event.deviceAddress,
                        deviceKind = event.deviceKind.name,
                        metricType = event.metricType,
                        value = event.value,
                        unit = event.unit,
                        capturedAt = event.capturedAt,
                        source = event.source,
                        rawPayloadHex = event.rawPayloadHex,
                        note = event.note,
                    ),
                )
            }
        }

        scope.launch {
            connector.rawEvents.collect { event ->
                bleEventDao.insert(
                    BleEventEntity(
                        deviceAddress = event.deviceAddress,
                        serviceUuid = event.serviceUuid,
                        characteristicUuid = event.characteristicUuid,
                        payloadHex = event.payloadHex,
                        source = event.source,
                        capturedAt = event.capturedAt,
                    ),
                )
            }
        }
    }

    fun isBluetoothEnabled(): Boolean = scanner.isBluetoothEnabled()

    fun startScan() = scanner.startScan()

    fun stopScan() = scanner.stopScan()

    fun connect(device: DiscoveredBleDevice) = connector.connect(device)

    fun disconnect() = connector.disconnect()

    suspend fun setFavorite(address: String, isFavorite: Boolean) {
        deviceDao.setFavorite(address, isFavorite)
    }

    suspend fun insertManualWeight(weightKg: Double) {
        measurementDao.insert(
            MeasurementEntity(
                deviceAddress = "manual",
                deviceKind = DeviceKind.UNKNOWN.name,
                metricType = "weight",
                value = weightKg,
                unit = "kg",
                capturedAt = System.currentTimeMillis(),
                source = "manual",
                rawPayloadHex = null,
                note = "Registro manual de peso",
            ),
        )
    }

    private fun StoredBleDeviceEntity.toDomain(): StoredBleDevice {
        return StoredBleDevice(
            address = address,
            name = name,
            alias = alias,
            kind = DeviceKind.valueOf(kind),
            lastSeenEpochMs = lastSeenEpochMs,
            isFavorite = isFavorite,
            lastRssi = lastRssi,
            manufacturerId = manufacturerId,
            manufacturerDataHex = manufacturerDataHex,
            lastScanRecordHex = lastScanRecordHex,
        )
    }

    private fun MeasurementEntity.toDomain(): MeasurementRecord {
        return MeasurementRecord(
            id = id,
            deviceAddress = deviceAddress,
            deviceKind = DeviceKind.valueOf(deviceKind),
            metricType = metricType,
            value = value,
            unit = unit,
            capturedAt = capturedAt,
            source = source,
            rawPayloadHex = rawPayloadHex,
            note = note,
        )
    }

    private fun BleEventEntity.toDomain(): BleEventRecord {
        return BleEventRecord(
            id = id,
            deviceAddress = deviceAddress,
            serviceUuid = serviceUuid,
            characteristicUuid = characteristicUuid,
            payloadHex = payloadHex,
            source = source,
            capturedAt = capturedAt,
        )
    }
}
