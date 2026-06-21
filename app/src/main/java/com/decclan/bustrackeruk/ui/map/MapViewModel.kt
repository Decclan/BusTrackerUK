package com.decclan.bustrackeruk.ui.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.decclan.bustrackeruk.data.model.BusStop
import com.decclan.bustrackeruk.data.model.VehicleLocation
import com.decclan.bustrackeruk.data.repository.MapRepository
import com.decclan.bustrackeruk.data.repository.Result
import com.decclan.bustrackeruk.data.repository.StopRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MapUiState(
    val savedStops: List<BusStop> = emptyList(),
    val vehicles: List<VehicleLocation> = emptyList(),
    val isLoadingVehicles: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class MapViewModel @Inject constructor(
    private val stopRepository: StopRepository,
    private val mapRepository: MapRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapUiState())
    val uiState: StateFlow<MapUiState> = _uiState

    init {
        // Observe saved stops from Room
        viewModelScope.launch {
            stopRepository.getSavedStops().collect { stops ->
                _uiState.update { it.copy(savedStops = stops) }
                // Refresh vehicles whenever saved stops change
                if (stops.isNotEmpty()) fetchVehicles(stops)
            }
        }

        // Auto-refresh vehicles every 15 seconds
        viewModelScope.launch {
            while (true) {
                delay(15_000)
                val stops = _uiState.value.savedStops
                if (stops.isNotEmpty()) fetchVehicles(stops)
            }
        }
    }

    private suspend fun fetchVehicles(stops: List<BusStop>) {
        _uiState.update { it.copy(isLoadingVehicles = true, error = null) }
        when (val result = mapRepository.getVehiclesNearStops(stops)) {
            is Result.Success -> _uiState.update {
                it.copy(vehicles = result.data, isLoadingVehicles = false)
            }
            is Result.Error -> _uiState.update {
                it.copy(error = result.message, isLoadingVehicles = false)
            }
        }
    }
}