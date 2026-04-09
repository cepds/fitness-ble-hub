package com.playtecnologia.fitnessblehub.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothGattDescriptor
import android.bluetooth.BluetoothGattService
import android.bluetooth.BluetoothManager
import android.content.Context
import android.os.Build
import dagger.hilt.android.qualifiers.ApplicationContext
import com.playtecnologia.fitnessblehub.core.BlePayloadParser
import com.playtecnologia.fitnessblehub.core.BleUuid
import com.playtecnologia.fitnessblehub.core.HexCodec
import com.playtecnologia.fitnessblehub.domain.model.CharacteristicPayload
import com.playtecnologia.fitnessblehub.domain.model.ConnectionSnapshot
import com.playtecnologia.fitnessblehub.domain.model.ConnectionMetadata
import com.playtecnologia.fitnessblehub.domain.model.DiscoveredBleDevice
import com.playtecnologia.fitnessblehub.domain.model.GattServiceSummary
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.roundToInt

@Singleton
class AndroidBleConnector @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val bluetoothManager = context.getSystemService(BluetoothManager::class.java)

    private val _snapshot = MutableStateFlow(ConnectionSnapshot())
    val snapshot: StateFlow<ConnectionSnapshot> = _snapshot.asStateFlow()

    private val _measurementEvents = MutableSharedFlow<BleMeasurementEvent>(extraBufferCapacity = 64)
    val measurementEvents: SharedFlow<BleMeasurementEvent> = _measurementEvents.asSharedFlow()

    private val _rawEvents = MutableSharedFlow<BleRawEvent>(extraBufferCapacity = 128)
    val rawEvents: SharedFlow<BleRawEvent> = _rawEvents.asSharedFlow()

    private var currentGatt: BluetoothGatt? = null
    private var currentDevice: DiscoveredBleDevice? = null
    private val recentPayloads = ArrayDeque<CharacteristicPayload>()
    private val metadata = linkedMapOf<String, String>()
    private val pendingOperations = ArrayDeque<BleOperation>()
    private var operationInFlight = false
    private var batteryLevel: Int? = null
    private var heartRate: Int? = null

    @SuppressLint("MissingPermission")
    fun connect(device: DiscoveredBleDevice) {
        disconnect()
        currentDevice = device
        metadata.clear()
        recentPayloads.clear()
        batteryLevel = null
        heartRate = null
        operationInFlight = false
        pendingOperations.clear()

        updateSnapshot(
            isConnecting = true,
            isConnected = false,
            statusMessage = "Conectando em ${device.name}",
        )

        val adapter = bluetoothManager?.adapter ?: return
        val remote = adapter.getRemoteDevice(device.address)
        currentGatt = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            remote.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        } else {
            remote.connectGatt(context, false, gattCallback)
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        currentGatt?.disconnect()
        currentGatt?.close()
        currentGatt = null
        operationInFlight = false
        pendingOperations.clear()
        updateSnapshot(
            isConnecting = false,
            isConnected = false,
            statusMessage = "Sem conexão ativa",
        )
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(gatt: BluetoothGatt, status: Int, newState: Int) {
            if (newState == BluetoothGatt.STATE_CONNECTED) {
                currentGatt = gatt
                updateSnapshot(
                    isConnecting = false,
                    isConnected = true,
                    statusMessage = "Conectado. Descobrindo serviços...",
                )
                gatt.discoverServices()
            } else if (newState == BluetoothGatt.STATE_DISCONNECTED) {
                currentGatt?.close()
                currentGatt = null
                operationInFlight = false
                pendingOperations.clear()
                updateSnapshot(
                    isConnecting = false,
                    isConnected = false,
                    statusMessage = "Desconectado",
                )
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt, status: Int) {
            updateSnapshot(
                isConnecting = false,
                isConnected = true,
                statusMessage = "Serviços descobertos",
                services = gatt.services.map { it.toSummary() },
            )
            enqueueBootstrapOperations(gatt.services)
            drainQueue()
        }

        override fun onCharacteristicRead(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
            status: Int,
        ) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                handleCharacteristicPayload(characteristic, source = "read")
            }
            completeOperation()
        }

        override fun onCharacteristicChanged(
            gatt: BluetoothGatt,
            characteristic: BluetoothGattCharacteristic,
        ) {
            handleCharacteristicPayload(characteristic, source = "notify")
        }

        override fun onDescriptorWrite(
            gatt: BluetoothGatt,
            descriptor: BluetoothGattDescriptor,
            status: Int,
        ) {
            completeOperation()
        }
    }

    private fun enqueueBootstrapOperations(services: List<BluetoothGattService>) {
        services.forEach { service ->
            service.characteristics.forEach { characteristic ->
                val uuid = characteristic.uuid
                val properties = characteristic.properties

                val canRead = properties and BluetoothGattCharacteristic.PROPERTY_READ != 0
                val canNotify = properties and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0
                val canIndicate = properties and BluetoothGattCharacteristic.PROPERTY_INDICATE != 0
                val isKnownRead = uuid in setOf(
                    BleUuid.batteryLevelCharacteristic,
                    BleUuid.manufacturerNameCharacteristic,
                    BleUuid.modelNumberCharacteristic,
                    BleUuid.firmwareRevisionCharacteristic,
                )
                val isKnownStreaming = uuid in setOf(
                    BleUuid.heartRateMeasurementCharacteristic,
                    BleUuid.weightMeasurementCharacteristic,
                    BleUuid.bodyCompositionMeasurementCharacteristic,
                )
                val isVendorSpecific = !uuid.toString().startsWith("0000", ignoreCase = true)

                if (canRead && (isKnownRead || isVendorSpecific)) {
                    pendingOperations += BleOperation.Read(characteristic)
                }

                if ((canNotify || canIndicate) && (isKnownStreaming || isVendorSpecific)) {
                    pendingOperations += BleOperation.Subscribe(characteristic, useIndication = canIndicate && !canNotify)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun drainQueue() {
        if (operationInFlight) return
        val operation = pendingOperations.removeFirstOrNull() ?: return
        val gatt = currentGatt ?: return
        operationInFlight = true

        when (operation) {
            is BleOperation.Read -> {
                if (!gatt.readCharacteristic(operation.characteristic)) {
                    completeOperation()
                }
            }

            is BleOperation.Subscribe -> {
                val characteristic = operation.characteristic
                gatt.setCharacteristicNotification(characteristic, true)
                val descriptor = characteristic.getDescriptor(BleUuid.cccdDescriptor)
                if (descriptor == null) {
                    completeOperation()
                } else {
                    descriptor.value = if (operation.useIndication) {
                        BluetoothGattDescriptor.ENABLE_INDICATION_VALUE
                    } else {
                        BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE
                    }
                    if (!gatt.writeDescriptor(descriptor)) {
                        completeOperation()
                    }
                }
            }
        }
    }

    private fun completeOperation() {
        operationInFlight = false
        drainQueue()
    }

    private fun handleCharacteristicPayload(
        characteristic: BluetoothGattCharacteristic,
        source: String,
    ) {
        val device = currentDevice ?: return
        val payload = characteristic.value ?: return
        val serviceUuid = characteristic.service?.uuid
        val characteristicUuid = characteristic.uuid
        val capturedAt = System.currentTimeMillis()
        val payloadHex = HexCodec.encode(payload)

        val event = BleRawEvent(
            deviceAddress = device.address,
            serviceUuid = BleUuid.short(serviceUuid),
            characteristicUuid = BleUuid.short(characteristicUuid),
            payloadHex = payloadHex,
            source = source,
            capturedAt = capturedAt,
        )
        _rawEvents.tryEmit(event)

        if (recentPayloads.size >= 20) {
            recentPayloads.removeFirst()
        }
        recentPayloads.addLast(
            CharacteristicPayload(
                serviceUuid = event.serviceUuid,
                characteristicUuid = event.characteristicUuid,
                payloadHex = payloadHex,
                source = source,
                capturedAt = capturedAt,
            ),
        )

        val parsed = BlePayloadParser.parse(serviceUuid = serviceUuid, characteristicUuid = characteristicUuid, payload = payload)
        parsed.metadata.forEach { metadata[it.label] = it.value }
        parsed.metrics.forEach { metric ->
            if (metric.metricType == "battery_percent") {
                batteryLevel = metric.value.roundToInt()
            }
            if (metric.metricType == "heart_rate_bpm") {
                heartRate = metric.value.roundToInt()
            }
            _measurementEvents.tryEmit(
                BleMeasurementEvent(
                    deviceAddress = device.address,
                    deviceKind = device.kind,
                    metricType = metric.metricType,
                    value = metric.value,
                    unit = metric.unit,
                    source = source,
                    rawPayloadHex = payloadHex,
                    note = metric.note,
                    capturedAt = capturedAt,
                ),
            )
        }

        updateSnapshot(
            isConnecting = false,
            isConnected = currentGatt != null,
            statusMessage = "Recebendo dados de ${device.name}",
        )
    }

    private fun updateSnapshot(
        isConnecting: Boolean,
        isConnected: Boolean,
        statusMessage: String,
        services: List<GattServiceSummary> = _snapshot.value.services,
    ) {
        _snapshot.value = ConnectionSnapshot(
            isConnecting = isConnecting,
            isConnected = isConnected,
            device = currentDevice,
            batteryLevel = batteryLevel,
            heartRateBpm = heartRate,
            services = services,
            payloads = recentPayloads.toList().reversed(),
            metadata = metadata.map { ConnectionMetadata(label = it.key, value = it.value) },
            statusMessage = statusMessage,
        )
    }

    private fun BluetoothGattService.toSummary(): GattServiceSummary {
        return GattServiceSummary(
            uuid = BleUuid.short(uuid),
            characteristics = characteristics.map { BleUuid.short(it.uuid) },
        )
    }

    private sealed interface BleOperation {
        data class Read(val characteristic: BluetoothGattCharacteristic) : BleOperation
        data class Subscribe(
            val characteristic: BluetoothGattCharacteristic,
            val useIndication: Boolean,
        ) : BleOperation
    }
}

