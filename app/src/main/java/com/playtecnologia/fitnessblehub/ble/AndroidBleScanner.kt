package com.playtecnologia.fitnessblehub.ble

import android.annotation.SuppressLint
import android.bluetooth.BluetoothManager
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import com.playtecnologia.fitnessblehub.core.BleDeviceClassifier
import com.playtecnologia.fitnessblehub.core.HexCodec
import com.playtecnologia.fitnessblehub.domain.model.DiscoveredBleDevice
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidBleScanner @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    private val bluetoothManager = context.getSystemService(BluetoothManager::class.java)
    private val discovered = ConcurrentHashMap<String, DiscoveredBleDevice>()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    private val _scannedDevices = MutableStateFlow<List<DiscoveredBleDevice>>(emptyList())
    val scannedDevices: StateFlow<List<DiscoveredBleDevice>> = _scannedDevices.asStateFlow()

    private var scanCallback: ScanCallback? = null

    fun isBluetoothEnabled(): Boolean = bluetoothManager?.adapter?.isEnabled == true

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (_isScanning.value) return
        val adapter = bluetoothManager?.adapter ?: return
        if (!adapter.isEnabled) return
        val scanner = adapter.bluetoothLeScanner ?: return

        val callback = object : ScanCallback() {
            override fun onScanResult(callbackType: Int, result: ScanResult) {
                handleResult(result)
            }

            override fun onBatchScanResults(results: MutableList<ScanResult>) {
                results.forEach(::handleResult)
            }
        }

        scanCallback = callback
        discovered.clear()
        _scannedDevices.value = emptyList()
        scanner.startScan(
            emptyList(),
            ScanSettings.Builder()
                .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
                .build(),
            callback,
        )
        _isScanning.value = true
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        val adapter = bluetoothManager?.adapter ?: return
        val scanner = adapter.bluetoothLeScanner ?: return
        scanCallback?.let(scanner::stopScan)
        scanCallback = null
        _isScanning.value = false
    }

    private fun handleResult(result: ScanResult) {
        val device = result.device ?: return
        val address = device.address ?: return
        val scanRecord = result.scanRecord
        val serviceUuids = scanRecord?.serviceUuids?.map { it.uuid.toString() }.orEmpty()
        val manufacturerData = scanRecord?.manufacturerSpecificData
        val manufacturerId = manufacturerData?.takeIf { it.size() > 0 }?.keyAt(0)
        val manufacturerPayload = manufacturerId?.let { id ->
            manufacturerData?.get(id)?.let(HexCodec::encode)
        }
        val scanRecordHex = scanRecord?.bytes?.let(HexCodec::encode).orEmpty()
        val name = device.name ?: scanRecord?.deviceName ?: "BLE sem nome"
        val kind = BleDeviceClassifier.classify(name = name, serviceUuids = serviceUuids)
        val discoveredDevice = DiscoveredBleDevice(
            address = address,
            name = name,
            kind = kind,
            rssi = result.rssi,
            serviceUuids = serviceUuids,
            manufacturerId = manufacturerId,
            manufacturerDataHex = manufacturerPayload,
            scanRecordHex = scanRecordHex,
            lastSeenEpochMs = System.currentTimeMillis(),
        )
        discovered[address] = discoveredDevice
        _scannedDevices.value = discovered.values
            .sortedWith(
                compareByDescending<DiscoveredBleDevice> { it.kind != com.playtecnologia.fitnessblehub.domain.model.DeviceKind.UNKNOWN }
                    .thenByDescending { it.rssi }
                    .thenBy { it.name },
            )
    }
}
