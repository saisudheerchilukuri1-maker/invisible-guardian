package com.invisibleguardian.wifi.processing

import kotlin.math.sqrt

/**
 * Handles signal-processing pipeline tasks:
 * 1. Maintains the sliding window of recent RSSI readings.
 * 2. Computes the moving average (smoothing).
 * 3. Computes the standard deviation (variation) of the window.
 */
class SignalProcessor(private val maxWindowSize: Int = 15) {

    private val sampleWindow = mutableListOf<Int>()

    /**
     * Adds a raw RSSI reading to the sliding window, and returns the smoothed RSSI.
     */
    @Synchronized
    fun addSampleAndGetSmoothed(rssi: Int): Double {
        sampleWindow.add(rssi)
        if (sampleWindow.size > maxWindowSize) {
            sampleWindow.removeAt(0)
        }
        return getSmoothedRssi()
    }

    /**
     * Calculates the Simple Moving Average (SMA) of the current window.
     */
    @Synchronized
    fun getSmoothedRssi(): Double {
        if (sampleWindow.isEmpty()) return 0.0
        return sampleWindow.average()
    }

    /**
     * Calculates the standard deviation (signal variation) of raw RSSI values
     * currently in the sliding window.
     */
    @Synchronized
    fun calculateSignalVariation(): Double {
        if (sampleWindow.size < 2) return 0.0
        val mean = sampleWindow.average()
        val sumOfSquaredDiffs = sampleWindow.sumOf { (it - mean) * (it - mean) }
        // Using standard deviation of the window
        return sqrt(sumOfSquaredDiffs / sampleWindow.size)
    }

    /**
     * Resets/clears the internal sliding window.
     */
    @Synchronized
    fun clear() {
        sampleWindow.clear()
    }

    /**
     * Returns a read-only snapshot copy of the current sliding window.
     */
    @Synchronized
    fun getWindowCopy(): List<Int> {
        return sampleWindow.toList()
    }

    @Synchronized
    fun getWindowSize(): Int {
        return sampleWindow.size
    }
}
