package com.playtecnologia.fitnessblehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.playtecnologia.fitnessblehub.core.CalorieTarget
import com.playtecnologia.fitnessblehub.core.FitnessGoalEngine
import com.playtecnologia.fitnessblehub.data.repository.BleRepository
import com.playtecnologia.fitnessblehub.data.repository.FitnessRepository
import com.playtecnologia.fitnessblehub.domain.model.ConnectionSnapshot
import com.playtecnologia.fitnessblehub.domain.model.BleEventRecord
import com.playtecnologia.fitnessblehub.domain.model.DiscoveredBleDevice
import com.playtecnologia.fitnessblehub.domain.model.FoodCatalogItem
import com.playtecnologia.fitnessblehub.domain.model.FoodEntry
import com.playtecnologia.fitnessblehub.domain.model.MealType
import com.playtecnologia.fitnessblehub.domain.model.MeasurementRecord
import com.playtecnologia.fitnessblehub.domain.model.UserProfile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject

data class BodyUiState(
    val profile: UserProfile? = null,
    val calorieTarget: CalorieTarget? = null,
    val caloriesConsumed: Double = 0.0,
    val caloriesBurned: Double = 0.0,
    val calorieBalance: Double = 0.0,
    val latestWeight: MeasurementRecord? = null,
    val weeklyWeights: List<MeasurementRecord> = emptyList(),
    val foodEntriesToday: List<FoodEntry> = emptyList(),
    val foodSuggestions: List<FoodCatalogItem> = emptyList(),
    val quickFoods: List<FoodCatalogItem> = emptyList(),
    val selectedMealType: MealType = MealType.LUNCH,
    val foodQuery: String = "",
    val quantityInput: String = "100",
    val selectedFood: FoodCatalogItem? = null,
    val manualWeightInput: String = "",
    val bluetoothEnabled: Boolean = false,
    val scannedDevices: List<DiscoveredBleDevice> = emptyList(),
    val isScanning: Boolean = false,
    val connectionSnapshot: ConnectionSnapshot = ConnectionSnapshot(),
    val recentBleEvents: List<BleEventRecord> = emptyList(),
)

@HiltViewModel
class BodyViewModel @Inject constructor(
    private val fitnessRepository: FitnessRepository,
    private val bleRepository: BleRepository,
) : ViewModel() {

    private val foodQuery = MutableStateFlow("")
    private val quantityInput = MutableStateFlow("100")
    private val manualWeightInput = MutableStateFlow("")
    private val selectedMealType = MutableStateFlow(MealType.LUNCH)
    private val selectedFood = MutableStateFlow<FoodCatalogItem?>(null)
    private val bluetoothEnabled = MutableStateFlow(bleRepository.isBluetoothEnabled())

    val uiState: StateFlow<BodyUiState> = combine(
        fitnessRepository.profile,
        fitnessRepository.foodEntries,
        bleRepository.measurements,
        bleRepository.connectionSnapshot,
        bleRepository.scannedDevices,
        bleRepository.isScanning,
        bleRepository.bleEvents,
        foodQuery,
        quantityInput,
        manualWeightInput,
        selectedMealType,
        selectedFood,
        bluetoothEnabled,
    ) { values ->
        val profile = values[0] as UserProfile?
        val foodEntries = values[1] as List<FoodEntry>
        val measurements = values[2] as List<MeasurementRecord>
        val connectionSnapshot = values[3] as ConnectionSnapshot
        val scannedDevices = values[4] as List<DiscoveredBleDevice>
        val isScanning = values[5] as Boolean
        val bleEvents = values[6] as List<BleEventRecord>
        val query = values[7] as String
        val quantity = values[8] as String
        val manualWeight = values[9] as String
        val mealType = values[10] as MealType
        val selectedFoodItem = values[11] as FoodCatalogItem?
        val btEnabled = values[12] as Boolean
        val startOfDay = LocalDate.now()
            .atStartOfDay(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
        val todayEntries = foodEntries.filter { it.consumedAt >= startOfDay }
        val caloriesConsumed = todayEntries.sumOf { it.calories }
        val caloriesBurned = measurements
            .filter { it.metricType == "active_calories" && it.capturedAt >= startOfDay }
            .sumOf { it.value }
        val latestWeight = measurements.firstOrNull { it.metricType == "weight" }
        val weeklyWeights = measurements.filter { it.metricType == "weight" }.take(7).reversed()
        val target = profile?.let(FitnessGoalEngine::calculate)
        val suggestions = if (query.isBlank()) {
            fitnessRepository.quickFoods()
        } else {
            fitnessRepository.searchFoods(query).take(6)
        }

        BodyUiState(
            profile = profile,
            calorieTarget = target,
            caloriesConsumed = caloriesConsumed,
            caloriesBurned = caloriesBurned,
            calorieBalance = caloriesConsumed - caloriesBurned,
            latestWeight = latestWeight,
            weeklyWeights = weeklyWeights,
            foodEntriesToday = todayEntries,
            foodSuggestions = suggestions,
            quickFoods = fitnessRepository.quickFoods(),
            selectedMealType = mealType,
            foodQuery = query,
            quantityInput = quantity,
            selectedFood = selectedFoodItem,
            manualWeightInput = manualWeight,
            bluetoothEnabled = btEnabled,
            scannedDevices = scannedDevices,
            isScanning = isScanning,
            connectionSnapshot = connectionSnapshot,
            recentBleEvents = bleEvents.take(12),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BodyUiState(),
    )

    fun refreshBluetoothState() {
        bluetoothEnabled.value = bleRepository.isBluetoothEnabled()
    }

    fun updateFoodQuery(value: String) {
        foodQuery.value = value
        selectedFood.value = null
    }

    fun updateQuantity(value: String) {
        quantityInput.value = value
    }

    fun updateMealType(value: MealType) {
        selectedMealType.value = value
    }

    fun selectFood(food: FoodCatalogItem) {
        selectedFood.value = food
        foodQuery.value = food.name
    }

    fun addSelectedFood() {
        val food = selectedFood.value ?: fitnessRepository.searchFoods(foodQuery.value).firstOrNull() ?: return
        val quantity = quantityInput.value.replace(",", ".").toDoubleOrNull() ?: return
        viewModelScope.launch {
            fitnessRepository.addFoodEntry(
                food = food,
                quantityGrams = quantity,
                mealType = selectedMealType.value,
            )
            foodQuery.value = ""
            selectedFood.value = null
            quantityInput.value = "100"
        }
    }

    fun updateManualWeight(value: String) {
        manualWeightInput.value = value
    }

    fun saveManualWeight() {
        val weight = manualWeightInput.value.replace(",", ".").toDoubleOrNull() ?: return
        viewModelScope.launch {
            bleRepository.insertManualWeight(weight)
            manualWeightInput.value = ""
        }
    }

    fun startScan() {
        refreshBluetoothState()
        bleRepository.startScan()
    }

    fun stopScan() {
        bleRepository.stopScan()
    }

    fun connect(address: String) {
        val device = uiState.value.scannedDevices.firstOrNull { it.address == address } ?: return
        bleRepository.connect(device)
    }

    fun disconnect() {
        bleRepository.disconnect()
    }
}
