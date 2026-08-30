package com.invisibleguardian.wifi.data.model

/**
 * Represents a single RSSI reading captured by the WifiRssiMonitor.
 * Exposes timestamps and features required for analysis and dataset exports.
 */
data class RssiSample(
    val timestamp: Long,
    val rssi: Int,
    val smoothedRssi: Double,
    val variation: Double,
    val label: String = "NONE"
)
