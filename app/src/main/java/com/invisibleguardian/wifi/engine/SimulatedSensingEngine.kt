package com.invisibleguardian.wifi.engine

import com.invisibleguardian.wifi.data.model.RssiSample
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.sin
import kotlin.random.Random

class SimulatedSensingEngine : WifiSensingEngine {

    private val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var simulationJob: Job? = null

    private val _signalStrength = MutableStateFlow(-52)
    override val signalStrength: StateFlow<Int> = _signalStrength.asStateFlow()

    private val _signalStability = MutableStateFlow(95)
    override val signalStability: StateFlow<Int> = _signalStability.asStateFlow()

    private val _signalVariation = MutableStateFlow(0.2)
    override val signalVariation: StateFlow<Double> = _signalVariation.asStateFlow()

    private val _presenceState = MutableStateFlow(PresenceState.EMPTY)
    override val presenceState: StateFlow<PresenceState> = _presenceState.asStateFlow()

    private val _activityLevel = MutableStateFlow("LOW")
    override val activityLevel: StateFlow<String> = _activityLevel.asStateFlow()

    private val _chartSamples = MutableStateFlow<List<RssiSample>>(emptyList())
    override val chartSamples: StateFlow<List<RssiSample>> = _chartSamples.asStateFlow()

    private val _monitoringActive = MutableStateFlow(false)
    override val monitoringActive: StateFlow<Boolean> = _monitoringActive.asStateFlow()

    private var tickCount = 0L
    private var transitionJob: Job? = null

    // For fall detection: tracks when a fall starts to simulate the sudden spike followed by flatline
    private var fallTicks = -1
    private val baseRssi = -52

    override fun startMonitoring() {
        if (_monitoringActive.value) return
        _monitoringActive.value = true
        _chartSamples.value = emptyList()
        tickCount = 0L
        
        simulationJob = coroutineScope.launch {
            while (isActive) {
                updateSimulation()
                delay(500L) // Update every 500ms for smooth live feed
            }
        }
    }

    override fun stopMonitoring() {
        _monitoringActive.value = false
        simulationJob?.cancel()
        simulationJob = null
        transitionJob?.cancel()
        transitionJob = null
    }

    override fun simulateEmpty() {
        transitionJob?.cancel()
        _presenceState.value = PresenceState.EMPTY
    }

    override fun simulatePersonEnters(onEntersComplete: () -> Unit) {
        transitionJob?.cancel()
        _presenceState.value = PresenceState.PERSON_APPROACHING
        
        // Auto transition to PERSON_PRESENT after a short delay
        transitionJob = coroutineScope.launch {
            delay(4000L) // 4 seconds of entering
            _presenceState.value = PresenceState.PERSON_PRESENT
            withContext(Dispatchers.Main) {
                onEntersComplete()
            }
        }
    }

    override fun simulatePersonPresent() {
        transitionJob?.cancel()
        _presenceState.value = PresenceState.PERSON_PRESENT
    }

    override fun simulatePersonMoving() {
        transitionJob?.cancel()
        _presenceState.value = PresenceState.PERSON_MOVING
    }

    override fun simulatePersonLeaves(onLeavesComplete: () -> Unit) {
        transitionJob?.cancel()
        _presenceState.value = PresenceState.PERSON_LEAVING
        
        // Auto transition to EMPTY after a short delay
        transitionJob = coroutineScope.launch {
            delay(5000L) // 5 seconds of leaving
            _presenceState.value = PresenceState.EMPTY
            withContext(Dispatchers.Main) {
                onLeavesComplete()
            }
        }
    }

    override fun simulateUnexpectedActivity() {
        transitionJob?.cancel()
        _presenceState.value = PresenceState.UNEXPECTED_ACTIVITY
    }

    override fun simulatePossibleFall() {
        transitionJob?.cancel()
        _presenceState.value = PresenceState.POSSIBLE_FALL
        fallTicks = 0 // start fall simulation ticks
    }

    override fun resetDemo() {
        transitionJob?.cancel()
        _presenceState.value = PresenceState.EMPTY
        fallTicks = -1
    }

    private fun updateSimulation() {
        tickCount++
        val state = _presenceState.value
        
        var targetRssi = baseRssi
        var noiseAmplitude = 0.5
        var varVal = 0.2
        var stabVal = 95
        var actLevel = "LOW"

        when (state) {
            PresenceState.EMPTY -> {
                targetRssi = -52
                noiseAmplitude = 0.6
                varVal = Random.nextDouble(0.12, 0.28)
                stabVal = Random.nextInt(94, 98)
                actLevel = "LOW"
            }
            PresenceState.PERSON_APPROACHING -> {
                // Signal fluctuations start increasing
                targetRssi = -54 + (sin(tickCount * 0.8) * 3).toInt()
                noiseAmplitude = 2.5
                varVal = Random.nextDouble(2.2, 3.8)
                stabVal = Random.nextInt(75, 83)
                actLevel = "MEDIUM"
            }
            PresenceState.PERSON_PRESENT -> {
                // Absorbed signal level, relatively stable but slightly noisier than empty
                targetRssi = -56
                noiseAmplitude = 1.0
                varVal = Random.nextDouble(0.4, 0.9)
                stabVal = Random.nextInt(86, 92)
                actLevel = "LOW"
            }
            PresenceState.PERSON_MOVING -> {
                // Large variations
                targetRssi = -55 + (sin(tickCount * 1.2) * 5).toInt()
                noiseAmplitude = 4.0
                varVal = Random.nextDouble(4.1, 5.8)
                stabVal = Random.nextInt(64, 76)
                actLevel = "HIGH"
            }
            PresenceState.PERSON_LEAVING -> {
                // Gradual decay back to empty level
                targetRssi = -53 + (sin(tickCount * 0.6) * 2).toInt()
                noiseAmplitude = 1.8
                varVal = Random.nextDouble(1.2, 2.4)
                stabVal = Random.nextInt(80, 87)
                actLevel = "MEDIUM"
            }
            PresenceState.UNEXPECTED_ACTIVITY -> {
                // Extreme spikes
                targetRssi = -57 + (sin(tickCount * 1.5) * 7).toInt()
                noiseAmplitude = 6.0
                varVal = Random.nextDouble(5.8, 8.2)
                stabVal = Random.nextInt(48, 62)
                actLevel = "HIGH"
            }
            PresenceState.POSSIBLE_FALL -> {
                if (fallTicks in 0..6) {
                    // Sudden extreme movement (the fall event)
                    targetRssi = -64 + (sin(fallTicks * 2.0) * 12).toInt()
                    noiseAmplitude = 9.0
                    varVal = Random.nextDouble(8.5, 11.5)
                    stabVal = Random.nextInt(30, 45)
                    actLevel = "HIGH"
                    fallTicks++
                } else {
                    // Sudden complete flatline/inactivity (lying on the floor)
                    targetRssi = -59 // human body absorbing signal near floor
                    noiseAmplitude = 0.15
                    varVal = Random.nextDouble(0.04, 0.12)
                    stabVal = Random.nextInt(97, 100)
                    actLevel = "STABLE"
                }
            }
        }

        // Add small random perturbation to RSSI
        val noise = (Random.nextGaussian() * noiseAmplitude).toInt()
        val finalRssi = (targetRssi + noise).coerceIn(-100, -30)
        
        _signalStrength.value = finalRssi
        _signalStability.value = stabVal
        _signalVariation.value = varVal
        _activityLevel.value = actLevel

        // Generate sample and update list
        val currentSamples = _chartSamples.value.toMutableList()
        val sample = RssiSample(
            timestamp = System.currentTimeMillis(),
            rssi = finalRssi,
            smoothedRssi = finalRssi.toDouble(), // Simple smoothing for simulated feed
            variation = varVal,
            label = state.name
        )
        currentSamples.add(sample)
        if (currentSamples.size > 60) {
            currentSamples.removeAt(0)
        }
        _chartSamples.value = currentSamples
    }
}
