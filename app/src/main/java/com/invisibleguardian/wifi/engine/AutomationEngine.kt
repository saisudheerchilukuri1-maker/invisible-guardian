package com.invisibleguardian.wifi.engine

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AutomationEngine(
    private val historyEngine: ActivityHistoryEngine,
    private val notificationEngine: NotificationEngine
) {
    private val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var timerJob: Job? = null

    private val _lightState = MutableStateFlow(false)
    val lightState: StateFlow<Boolean> = _lightState.asStateFlow()

    private val _fanState = MutableStateFlow(false)
    val fanState: StateFlow<Boolean> = _fanState.asStateFlow()

    private val _acState = MutableStateFlow(false)
    val acState: StateFlow<Boolean> = _acState.asStateFlow()

    private val _homeMode = MutableStateFlow(HomeMode.HOME)
    val homeMode: StateFlow<HomeMode> = _homeMode.asStateFlow()

    private val _absenceTimerValue = MutableStateFlow(0)
    val absenceTimerValue: StateFlow<Int> = _absenceTimerValue.asStateFlow()

    private val _absenceTimerActive = MutableStateFlow(false)
    val absenceTimerActive: StateFlow<Boolean> = _absenceTimerActive.asStateFlow()

    private val _securityAlertTriggered = MutableStateFlow(false)
    val securityAlertTriggered: StateFlow<Boolean> = _securityAlertTriggered.asStateFlow()

    private val _fallAlertTriggered = MutableStateFlow(false)
    val fallAlertTriggered: StateFlow<Boolean> = _fallAlertTriggered.asStateFlow()

    private var timeoutSeconds = 30
    private var lastPresenceState: PresenceState? = null

    fun setHomeMode(mode: HomeMode) {
        _homeMode.value = mode
        historyEngine.addEvent("${mode.displayName} activated.", HistoryEventType.SYSTEM)
        
        if (mode == HomeMode.AWAY) {
            // Turn off devices on Away Mode start (energy saving)
            turnDevicesOff()
            cancelAbsenceTimer()
            _securityAlertTriggered.value = false
        } else {
            _securityAlertTriggered.value = false
            _fallAlertTriggered.value = false
        }
    }

    fun setLight(on: Boolean) {
        _lightState.value = on
        historyEngine.addEvent("Light manually turned ${if (on) "ON" else "OFF"}.", HistoryEventType.AUTOMATION)
    }

    fun setFan(on: Boolean) {
        _fanState.value = on
        historyEngine.addEvent("Fan manually turned ${if (on) "ON" else "OFF"}.", HistoryEventType.AUTOMATION)
    }

    fun setAc(on: Boolean) {
        _acState.value = on
        historyEngine.addEvent("AC manually turned ${if (on) "ON" else "OFF"}.", HistoryEventType.AUTOMATION)
    }

    fun setAbsenceTimeout(seconds: Int) {
        this.timeoutSeconds = seconds
    }

    fun onPresenceStateChanged(state: PresenceState) {
        val mode = _homeMode.value
        val previousState = lastPresenceState
        lastPresenceState = state

        if (mode == HomeMode.HOME) {
            when (state) {
                PresenceState.PERSON_APPROACHING -> {
                    // Start waking up systems, cancel timer
                    cancelAbsenceTimer()
                }
                PresenceState.PERSON_PRESENT, PresenceState.PERSON_MOVING -> {
                    cancelAbsenceTimer()
                    if (!_lightState.value || !_fanState.value || !_acState.value) {
                        _lightState.value = true
                        _fanState.value = true
                        _acState.value = true
                        
                        historyEngine.addEvent("Person detected in Room.", HistoryEventType.AUTOMATION)
                        historyEngine.addEvent("Light automatically turned ON", HistoryEventType.AUTOMATION)
                        historyEngine.addEvent("Fan automatically turned ON", HistoryEventType.AUTOMATION)
                        historyEngine.addEvent("AC automatically turned ON", HistoryEventType.AUTOMATION)

                        notificationEngine.postNotification(
                            title = "🟢 HOME AUTOMATION",
                            message = "Person detected. Smart appliances activated.",
                            type = NotificationType.AUTOMATION
                        )
                    }
                }
                PresenceState.PERSON_LEAVING -> {
                    // Person is heading out, start absence timer proactively
                    if (previousState == PresenceState.PERSON_PRESENT || previousState == PresenceState.PERSON_MOVING) {
                        historyEngine.addEvent("Person leaving detected.", HistoryEventType.AUTOMATION)
                        startAbsenceTimer()
                    }
                }
                PresenceState.EMPTY -> {
                    if (previousState != PresenceState.PERSON_LEAVING && (_lightState.value || _fanState.value || _acState.value)) {
                        // Unexpected empty state, start timer
                        historyEngine.addEvent("No person detected.", HistoryEventType.AUTOMATION)
                        startAbsenceTimer()
                    }
                }
                PresenceState.POSSIBLE_FALL -> {
                    cancelAbsenceTimer()
                    _fallAlertTriggered.value = true
                    historyEngine.addEvent("Possible fall detected in Living Room!", HistoryEventType.SAFETY)
                    notificationEngine.postNotification(
                        title = "🚨 POSSIBLE FALL DETECTED",
                        message = "Sudden movement followed by inactivity. Room: Living Room.",
                        type = NotificationType.SAFETY_ALERT
                    )
                }
                PresenceState.UNEXPECTED_ACTIVITY -> {
                    // In Home Mode, unexpected activity is just classified as high movement
                    cancelAbsenceTimer()
                }
            }
        } else {
            // Away Mode
            when (state) {
                PresenceState.UNEXPECTED_ACTIVITY, PresenceState.PERSON_MOVING, PresenceState.PERSON_APPROACHING -> {
                    _securityAlertTriggered.value = true
                    historyEngine.addEvent("Unexpected activity detected in Away Mode.", HistoryEventType.SECURITY)
                    notificationEngine.postNotification(
                        title = "🚨 SECURITY ALERT",
                        message = "Movement detected while Away Mode is active.",
                        type = NotificationType.SECURITY_ALERT
                    )
                }
                else -> {
                    // Do nothing for empty, normal states in away mode
                }
            }
        }
    }

    private fun startAbsenceTimer() {
        timerJob?.cancel()
        _absenceTimerActive.value = true
        _absenceTimerValue.value = timeoutSeconds
        
        timerJob = coroutineScope.launch {
            while (_absenceTimerValue.value > 0) {
                delay(1000L)
                _absenceTimerValue.value -= 1
            }
            // Timer expired, turn off appliances
            withContext(Dispatchers.Main) {
                turnDevicesOff()
                _absenceTimerActive.value = false
                
                historyEngine.addEvent("Appliances switched OFF.", HistoryEventType.AUTOMATION)
                historyEngine.addEvent("Home switched to energy-saving state.", HistoryEventType.AUTOMATION)

                notificationEngine.postNotification(
                    title = "🔵 ENERGY SAVING",
                    message = "No person detected for $timeoutSeconds seconds. Unused appliances switched OFF.",
                    type = NotificationType.ENERGY_SAVING
                )
            }
        }
    }

    private fun cancelAbsenceTimer() {
        timerJob?.cancel()
        timerJob = null
        _absenceTimerActive.value = false
        _absenceTimerValue.value = 0
    }

    private fun turnDevicesOff() {
        _lightState.value = false
        _fanState.value = false
        _acState.value = false
    }

    fun dismissSecurityAlert() {
        _securityAlertTriggered.value = false
        notificationEngine.dismissNotification()
        historyEngine.addEvent("Security alert dismissed.", HistoryEventType.SECURITY)
    }

    fun dismissFallAlert() {
        _fallAlertTriggered.value = false
        notificationEngine.dismissNotification()
        historyEngine.addEvent("Fall alert resolved: occupant marked safe.", HistoryEventType.SAFETY)
    }

    fun sendFallEmergencyAlert() {
        _fallAlertTriggered.value = false
        notificationEngine.dismissNotification()
        historyEngine.addEvent("Fall alert escalation: Emergency services notified.", HistoryEventType.SAFETY)
    }

    fun resetDemo() {
        cancelAbsenceTimer()
        turnDevicesOff()
        _securityAlertTriggered.value = false
        _fallAlertTriggered.value = false
        lastPresenceState = null
    }
}
