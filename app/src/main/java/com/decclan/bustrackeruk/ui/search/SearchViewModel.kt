package com.decclan.bustrackeruk.ui.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.decclan.bustrackeruk.data.model.BusStop
import com.decclan.bustrackeruk.data.repository.Result
import com.decclan.bustrackeruk.data.repository.StopRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

// The ViewModel holds UI state and survives screen rotations
// All possible states the search screen can be in
sealed class SearchUiState {
    object Idle : SearchUiState()
    object Loading : SearchUiState()
    data class Success(val stops: List<BusStop>) : SearchUiState()
    data class Error(val message: String) : SearchUiState()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val stopRepository: StopRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<SearchUiState>(SearchUiState.Idle)
    val uiState: StateFlow<SearchUiState> = _uiState

    fun searchByPostcode(postcode: String) {
        if (postcode.isBlank()) return

        viewModelScope.launch {
            _uiState.value = SearchUiState.Loading
            _uiState.value = when (val result = stopRepository.searchStopsByPostcode(postcode)) {
                is Result.Success -> SearchUiState.Success(result.data)
                is Result.Error -> SearchUiState.Error(result.message)
            }
        }
    }
}