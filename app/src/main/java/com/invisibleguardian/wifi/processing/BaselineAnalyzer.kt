package com.invisibleguardian.wifi.processing

import android.util.Log

/**
 * Represents the classified states of Wi-Fi sensing.
 */
enum class SensingStatus {
    STABLE,
    SIGNAL_CHANGING,
    MOVEMENT_SUSPECTED
}

/**
 * Handles baseline calibration and active classification of signal variation.
 * Uses a noise floor and dynamic thresholds to avoid false triggers in silent environments.
 */
class BaselineAnalyzer(private val baselineSampleCount: Int = 10) {

    private val baselineSamples = mutableListOf<Double>()
    
    var isCalibrated: Boolean = false
        private set

    var baselineAverage: Double = 0.0
        private set

    var baselineVariation: Double = 0.0
        private set

    // Minimum noise threshold in dBm standard deviation to prevent high sensitivity in quiet zones
    private val MIN_BASELINE_VARIATION = 0.4

    /**
     * Adds a sample to the calibration queue. Calibrates automatically when full.
     */
    @Synchronized
    fun addBaselineSample(variation: Double) {
        if (isCalibrated) return
        
        baselineSamples.add(variation)
        if (baselineSamples.size >= baselineSampleCount) {
            calibrate()
        }
    }

    @Synchronized
    private fun calibrate() {
        if (baselineSamples.isEmpty()) return
        
        baselineAverage = baselineSamples.average()
        
        // Use average of baseline variations as our baseline variation factor
        val avgVar = baselineSamples.average()
        baselineVariation = if (avgVar < MIN_BASELINE_VARIATION) MIN_BASELINE_VARIATION else avgVar
        
        isCalibrated = true
        Log.d("BaselineAnalyzer", "Calibrated! Avg variation: $baselineAverage, reference noise variation: $baselineVariation")
    }

    /**
     * Compares the active window variation with calibrated baseline variance.
     */
    @Synchronized
    fun analyze(currentVariation: Double): SensingStatus {
        if (!isCalibrated) {
            return SensingStatus.STABLE
        }

        val ratio = if (baselineVariation > 0.0) currentVariation / baselineVariation else 1.0

        return when {
            ratio >= 2.5 -> SensingStatus.MOVEMENT_SUSPECTED
            ratio >= 1.5 -> SensingStatus.SIGNAL_CHANGING
            else -> SensingStatus.STABLE
        }
    }

    /**
     * Resets the calibration status.
     */
    @Synchronized
    fun reset() {
        baselineSamples.clear()
        baselineAverage = 0.0
        baselineVariation = 0.0
        isCalibrated = false
    }

    @Synchronized
    fun getProgressPercent(): Float {
        if (isCalibrated) return 1.0f
        if (baselineSampleCount == 0) return 1.0f
        return baselineSamples.size.toFloat() / baselineSampleCount.toFloat()
    }
    
    @Synchronized
    fun getBaselineSampleCount(): Int = baselineSampleCount
    
    @Synchronized
    fun getCurrentCollectedCount(): Int = baselineSamples.size
}
