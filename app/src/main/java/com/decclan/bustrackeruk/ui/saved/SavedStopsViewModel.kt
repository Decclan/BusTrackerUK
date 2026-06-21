package com.decclan.bustrackeruk.ui.saved

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.decclan.bustrackeruk.data.model.BusStop
import com.decclan.bustrackeruk.data.repository.StopRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SavedStopsViewModel @Inject constructor(
    private val stopRepository: StopRepository
) : ViewModel() {

    // Collect the Flow from Room as a StateFlow for Compose
    val savedStops: StateFlow<List<BusStop>> = stopRepository
        .getSavedStops()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun deleteStop(stop: BusStop) {
        viewModelScope.launch {
            stopRepository.deleteStop(stop)
        }
    }
}