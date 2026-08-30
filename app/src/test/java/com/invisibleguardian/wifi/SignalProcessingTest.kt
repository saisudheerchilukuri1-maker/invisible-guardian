package com.invisibleguardian.wifi

import com.invisibleguardian.wifi.processing.BaselineAnalyzer
import com.invisibleguardian.wifi.processing.SensingStatus
import com.invisibleguardian.wifi.processing.SignalProcessor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Validates the core mathematical algorithms of Invisible Guardian's Wi-Fi sensing pipeline
 * (Moving averages, standard deviations, and baseline ratio classifications).
 */
class SignalProcessingTest {

    @Test
    fun testSignalProcessorSlidingWindow() {
        val processor = SignalProcessor(maxWindowSize = 5)
        assertEquals(0, processor.getWindowSize())

        processor.addSampleAndGetSmoothed(-50)
        processor.addSampleAndGetSmoothed(-52)
        processor.addSampleAndGetSmoothed(-48)
        assertEquals(3, processor.getWindowSize())

        processor.addSampleAndGetSmoothed(-55)
        processor.addSampleAndGetSmoothed(-51)
        // Adding 6th element should evict the first (-50)
        processor.addSampleAndGetSmoothed(-49)
        assertEquals(5, processor.getWindowSize())
        
        val window = processor.getWindowCopy()
        assertFalse(window.contains(-50))
        assertTrue(window.contains(-49))
    }

    @Test
    fun testSignalProcessorSmoothing() {
        val processor = SignalProcessor(maxWindowSize = 3)
        processor.addSampleAndGetSmoothed(-50)
        processor.addSampleAndGetSmoothed(-60)
        val smoothed = processor.addSampleAndGetSmoothed(-70)

        // Simple Moving Average of -50, -60, -70 is -60.0
        assertEquals(-60.0, smoothed, 0.01)
    }

    @Test
    fun testSignalProcessorVariation() {
        val processor = SignalProcessor(maxWindowSize = 4)
        processor.addSampleAndGetSmoothed(-50)
        processor.addSampleAndGetSmoothed(-50)
        processor.addSampleAndGetSmoothed(-50)
        processor.addSampleAndGetSmoothed(-50)

        // A perfectly constant signal has 0 variation
        assertEquals(0.0, processor.calculateSignalVariation(), 0.01)

        processor.clear()
        processor.addSampleAndGetSmoothed(10)
        processor.addSampleAndGetSmoothed(20)
        
        // Mean = 15
        // Sum of squares = (10-15)^2 + (20-15)^2 = 25 + 25 = 50
        // Variance = 50 / 2 = 25
        // Standard Deviation = sqrt(25) = 5.0
        assertEquals(5.0, processor.calculateSignalVariation(), 0.01)
    }

    @Test
    fun testBaselineAnalyzerCalibration() {
        val analyzer = BaselineAnalyzer(baselineSampleCount = 5)
        assertFalse(analyzer.isCalibrated)
        assertEquals(0f, analyzer.getProgressPercent(), 0.01f)

        analyzer.addBaselineSample(0.2)
        analyzer.addBaselineSample(0.2)
        analyzer.addBaselineSample(0.2)
        analyzer.addBaselineSample(0.2)
        
        assertEquals(0.8f, analyzer.getProgressPercent(), 0.01f)
        assertFalse(analyzer.isCalibrated)

        // The 5th sample triggers automatic calibration
        analyzer.addBaselineSample(0.2)
        
        assertTrue(analyzer.isCalibrated)
        assertEquals(1.0f, analyzer.getProgressPercent(), 0.01f)
        assertEquals(0.2, analyzer.baselineAverage, 0.01)
        
        // Baseline variation should be capped to the MIN_BASELINE_VARIATION floor (0.4) since avg (0.2) < 0.4
        assertEquals(0.4, analyzer.baselineVariation, 0.01)
    }

    @Test
    fun testBaselineAnalyzerCategorization() {
        val analyzer = BaselineAnalyzer(baselineSampleCount = 3)
        // Calibrate with small variation (0.2) -> will be capped to 0.4 noise floor
        analyzer.addBaselineSample(0.2)
        analyzer.addBaselineSample(0.2)
        analyzer.addBaselineSample(0.2)

        assertTrue(analyzer.isCalibrated)
        
        // 1. Current variation: 0.3. Ratio = 0.3 / 0.4 = 0.75 <= 1.5 -> STABLE
        assertEquals(SensingStatus.STABLE, analyzer.analyze(0.3))

        // 2. Current variation: 0.7. Ratio = 0.7 / 0.4 = 1.75 (between 1.5 and 2.5) -> SIGNAL CHANGING
        assertEquals(SensingStatus.SIGNAL_CHANGING, analyzer.analyze(0.7))

        // 3. Current variation: 1.2. Ratio = 1.2 / 0.4 = 3.0 >= 2.5 -> MOVEMENT SUSPECTED
        assertEquals(SensingStatus.MOVEMENT_SUSPECTED, analyzer.analyze(1.2))
    }
}
