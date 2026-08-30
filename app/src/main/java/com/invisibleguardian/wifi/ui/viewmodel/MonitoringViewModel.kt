package com.invisibleguardian.wifi.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.invisibleguardian.wifi.data.model.RssiSample
import com.invisibleguardian.wifi.engine.*
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MonitoringViewModel(application: Application) : AndroidViewModel(application) {

    // Instantiate core engines
    private val historyEngine = ActivityHistoryEngine()
    private val notificationEngine = NotificationEngine()
    private val automationEngine = AutomationEngine(historyEngine, notificationEngine)
    private val sensingEngine: WifiSensingEngine = SimulatedSensingEngine()

    // Expose sensing flows
    val signalStrength: StateFlow<Int> = sensingEngine.signalStrength
    val signalStability: StateFlow<Int> = sensingEngine.signalStability
    val signalVariation: StateFlow<Double> = sensingEngine.signalVariation
    val presenceState: StateFlow<PresenceState> = sensingEngine.presenceState
    val activityLevel: StateFlow<String> = sensingEngine.activityLevel
    val chartSamples: StateFlow<List<RssiSample>> = sensingEngine.chartSamples
    val isMonitoring: StateFlow<Boolean> = sensingEngine.monitoringActive

    // Expose automation flows
    val lightState: StateFlow<Boolean> = automationEngine.lightState
    val fanState: StateFlow<Boolean> = automationEngine.fanState
    val acState: StateFlow<Boolean> = automationEngine.acState
    val homeMode: StateFlow<HomeMode> = automationEngine.homeMode
    val absenceTimerValue: StateFlow<Int> = automationEngine.absenceTimerValue
    val absenceTimerActive: StateFlow<Boolean> = automationEngine.absenceTimerActive
    val securityAlertTriggered: StateFlow<Boolean> = automationEngine.securityAlertTriggered
    val fallAlertTriggered: StateFlow<Boolean> = automationEngine.fallAlertTriggered

    // Expose notifications and history flows
    val activeNotification: StateFlow<SimulatedNotification?> = notificationEngine.activeNotification
    val historyEvents: StateFlow<List<HistoryEvent>> = historyEngine.events

    init {
        // Core orchestration: Pipe sensing updates into the automation engine
        viewModelScope.launch {
            sensingEngine.presenceState.collect { presence ->
                automationEngine.onPresenceStateChanged(presence)
            }
        }
    }

    // Monitoring controls
    fun startMonitoring() {
        sensingEngine.startMonitoring()
    }

    fun stopMonitoring() {
        sensingEngine.stopMonitoring()
    }

    // Mode controls
    fun setHomeMode(mode: HomeMode) {
        automationEngine.setHomeMode(mode)
    }

    // Manual smart home controls
    fun toggleLight() {
        automationEngine.setLight(!lightState.value)
    }

    fun toggleFan() {
        automationEngine.setFan(!fanState.value)
    }

    fun toggleAc() {
        automationEngine.setAc(!acState.value)
    }

    // Alarm / Alert controls
    fun dismissSecurityAlert() {
        automationEngine.dismissSecurityAlert()
    }

    fun dismissFallAlert() {
        automationEngine.dismissFallAlert()
    }

    fun sendFallEmergencyAlert() {
        automationEngine.sendFallEmergencyAlert()
    }

    fun dismissNotification() {
        notificationEngine.dismissNotification()
    }

    // Settings config
    fun setAbsenceTimeout(seconds: Int) {
        automationEngine.setAbsenceTimeout(seconds)
    }

    // Hackathon demo triggers
    fun simulateEmpty() {
        sensingEngine.simulateEmpty()
    }

    fun simulatePersonEnters() {
        // Enters trigger: start sensing fluctuations, then toggle smart devices
        sensingEngine.simulatePersonEnters()
    }

    fun simulatePersonPresent() {
        sensingEngine.simulatePersonPresent()
    }

    fun simulatePersonMoving() {
        sensingEngine.simulatePersonMoving()
    }

    fun simulatePersonLeaves() {
        // Leaves trigger: start timer, then turn devices OFF on expiry
        sensingEngine.simulatePersonLeaves()
    }

    fun simulateUnexpectedActivity() {
        sensingEngine.simulateUnexpectedActivity()
    }

    fun simulatePossibleFall() {
        sensingEngine.simulatePossibleFall()
    }

    fun resetDemo() {
        sensingEngine.resetDemo()
        automationEngine.resetDemo()
        notificationEngine.dismissNotification()
        historyEngine.addEvent("Demo state reset.", HistoryEventType.SYSTEM)
    }

    fun clearHistory() {
        historyEngine.clearHistory()
    }
}
