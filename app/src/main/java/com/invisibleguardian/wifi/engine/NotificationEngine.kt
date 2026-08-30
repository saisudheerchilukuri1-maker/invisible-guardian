package com.invisibleguardian.wifi.engine

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class NotificationType {
    AUTOMATION,
    ENERGY_SAVING,
    SECURITY_ALERT,
    SAFETY_ALERT
}

data class SimulatedNotification(
    val title: String,
    val message: String,
    val type: NotificationType
)

class NotificationEngine {

    private val _activeNotification = MutableStateFlow<SimulatedNotification?>(null)
    val activeNotification: StateFlow<SimulatedNotification?> = _activeNotification.asStateFlow()

    fun postNotification(title: String, message: String, type: NotificationType) {
        _activeNotification.value = SimulatedNotification(title, message, type)
    }

    fun dismissNotification() {
        _activeNotification.value = null
    }
}
