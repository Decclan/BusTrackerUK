package com.decclan.bustrackeruk.data.model

data class Departure(
    val serviceNumber: String,
    val destination: String,
    val scheduledTime: String,
    val expectedTime: String,
    val minutesAway: Int?,      // null if not available (BODS timetable-only)
    val isLive: Boolean,
    val isCancelled: Boolean = false
) {
    fun displayTime(): String = when {
        isCancelled -> "Cancelled"
        minutesAway != null && minutesAway <= 1 -> "Due"
        minutesAway != null -> "$minutesAway min"
        else -> expectedTime
    }
}