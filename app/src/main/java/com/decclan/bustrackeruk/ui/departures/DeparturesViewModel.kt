package com.decclan.bustrackeruk.ui.departures

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.decclan.bustrackeruk.data.model.Departure
import com.decclan.bustrackeruk.data.repository.DepartureRepository
import com.decclan.bustrackeruk.data.repository.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.decclan.bustrackeruk.data.repository.StopRepository

sealed class DeparturesUiState {
    object Loading : DeparturesUiState()
    data class Success(val departures: List<Departure>) : DeparturesUiState()
    data class Error(val message: String) : DeparturesUiState()
}

@HiltViewModel
class DeparturesViewModel @Inject constructor(
    private val departureRepository: DepartureRepository,
    private val stopRepository: StopRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<DeparturesUiState>(DeparturesUiState.Loading)
    val uiState: StateFlow<DeparturesUiState> = _uiState

    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved

    // Store the full stop object so we can save it
    private var currentStop: com.decclan.bustrackeruk.data.model.BusStop? = null

    fun loadDepartures(atcoCode: String, stopName: String, lat: Double, lon: Double) {
        currentStop = com.decclan.bustrackeruk.data.model.BusStop(
            atcoCode = atcoCode,
            commonName = stopName,
            indicator = "",
            localityName = "",
            latitude = lat,
            longitude = lon
        )
        viewModelScope.launch {
            _isSaved.value = stopRepository.isSaved(atcoCode)
            fetchAndUpdate(atcoCode)
            while (true) {
                delay(30_000)
                fetchAndUpdate(atcoCode)
            }
        }
    }

    fun toggleSave() {
        val stop = currentStop ?: return
        viewModelScope.launch {
            if (_isSaved.value) {
                stopRepository.deleteStop(stop)
                _isSaved.value = false
            } else {
                stopRepository.saveStop(stop)
                _isSaved.value = true
            }
        }
    }

    private suspend fun fetchAndUpdate(atcoCode: String) {
        if (_uiState.value !is DeparturesUiState.Success) {
            _uiState.value = DeparturesUiState.Loading
        }
        when (val result = departureRepository.getDepartures(atcoCode)) {
            is Result.Success -> _uiState.value = DeparturesUiState.Success(result.data)
            is Result.Error -> _uiState.value = DeparturesUiState.Error(result.message)
        }
    }
}