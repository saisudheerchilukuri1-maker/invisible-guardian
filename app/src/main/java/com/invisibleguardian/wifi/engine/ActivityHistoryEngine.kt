package com.invisibleguardian.wifi.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class HistoryEventType {
    AUTOMATION,
    SAFETY,
    SECURITY,
    SYSTEM
}

data class HistoryEvent(
    val id: String,
    val timestamp: Long,
    val timeFormatted: String,
    val message: String,
    val type: HistoryEventType
)

class ActivityHistoryEngine {

    private val _events = MutableStateFlow<List<HistoryEvent>>(emptyList())
    val events: StateFlow<List<HistoryEvent>> = _events.asStateFlow()

    private val timeFormatter = SimpleDateFormat("hh:mm a", Locale.getDefault())

    init {
        // Pre-populate with some realistic historical events for presentation realism
        val now = System.currentTimeMillis()
        _events.value = listOf(
            HistoryEvent(
                id = "1",
                timestamp = now - 600000 * 3,
                timeFormatted = timeFormatter.format(Date(now - 600000 * 3)),
                message = "System initialized and calibrated.",
                type = HistoryEventType.SYSTEM
            ),
            HistoryEvent(
                id = "2",
                timestamp = now - 600000 * 2,
                timeFormatted = timeFormatter.format(Date(now - 600000 * 2)),
                message = "Home Mode activated.",
                type = HistoryEventType.SYSTEM
            ),
            HistoryEvent(
                id = "3",
                timestamp = now - 300000,
                timeFormatted = timeFormatter.format(Date(now - 300000)),
                message = "Person detected in Living Room.",
                type = HistoryEventType.AUTOMATION
            ),
            HistoryEvent(
                id = "4",
                timestamp = now - 300000,
                timeFormatted = timeFormatter.format(Date(now - 300000)),
                message = "Smart automation: Light, Fan, and AC turned ON.",
                type = HistoryEventType.AUTOMATION
            )
        )
    }

    fun addEvent(message: String, type: HistoryEventType) {
        val now = System.currentTimeMillis()
        val event = HistoryEvent(
            id = now.toString() + "_" + message.hashCode(),
            timestamp = now,
            timeFormatted = timeFormatter.format(Date(now)),
            message = message,
            type = type
        )
        // Prepend to show newest events at the top
        _events.value = listOf(event) + _events.value
    }

    fun clearHistory() {
        _events.value = emptyList()
    }
}
