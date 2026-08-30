package com.invisibleguardian.wifi.engine

import com.invisibleguardian.wifi.data.model.RssiSample
import kotlinx.coroutines.flow.StateFlow

interface WifiSensingEngine {
    val signalStrength: StateFlow<Int>
    val signalStability: StateFlow<Int> // stability percentage: 0-100%
    val signalVariation: StateFlow<Double>
    val presenceState: StateFlow<PresenceState>
    val activityLevel: StateFlow<String> // "LOW", "MEDIUM", "HIGH"
    val chartSamples: StateFlow<List<RssiSample>>
    val monitoringActive: StateFlow<Boolean>

    fun startMonitoring()
    fun stopMonitoring()
    fun simulateEmpty()
    fun simulatePersonEnters(onEntersComplete: () -> Unit = {})
    fun simulatePersonPresent()
    fun simulatePersonMoving()
    fun simulatePersonLeaves(onLeavesComplete: () -> Unit = {})
    fun simulateUnexpectedActivity()
    fun simulatePossibleFall()
    fun resetDemo()
}
