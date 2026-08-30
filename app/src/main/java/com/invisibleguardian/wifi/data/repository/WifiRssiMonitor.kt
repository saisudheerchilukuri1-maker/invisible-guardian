package com.invisibleguardian.wifi.data.repository

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Defines the Wi-Fi connection states.
 */
sealed class WifiConnectionStatus {
    object Disconnected : WifiConnectionStatus()
    data class Connected(val ssid: String, val rssi: Int) : WifiConnectionStatus()
}

/**
 * Handles monitoring the currently connected Wi-Fi networks, using modern
 * ConnectivityManager.NetworkCallback APIs and legacy fallbacks.
 */
class WifiRssiMonitor(private val context: Context) {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    private val wifiManager =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    /**
     * Listens to the current Wi-Fi connection capabilities and signals.
     */
    @SuppressLint("MissingPermission")
    fun observeWifiConnection(): Flow<WifiConnectionStatus> = callbackFlow {
        val listener = object : WifiConnectionListener {
            override fun onUpdate(ssid: String, rssi: Int) {
                if (rssi == -127) {
                    trySend(WifiConnectionStatus.Disconnected)
                } else {
                    trySend(WifiConnectionStatus.Connected(ssid, rssi))
                }
            }

            override fun onLost() {
                trySend(WifiConnectionStatus.Disconnected)
            }
        }

        val callback = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            Api31NetworkCallback(listener, wifiManager)
        } else {
            LegacyNetworkCallback(listener, wifiManager)
        }

        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
            .build()

        try {
            connectivityManager.registerNetworkCallback(request, callback)
            
            // Emit current initial status
            val currentRssi = getCurrentRssiDirectly()
            val currentSsid = getCurrentSsidDirectly()
            if (currentRssi != -127 && currentSsid != "Unknown SSID") {
                trySend(WifiConnectionStatus.Connected(currentSsid, currentRssi))
            } else {
                trySend(WifiConnectionStatus.Disconnected)
            }
        } catch (e: Exception) {
            Log.e("WifiRssiMonitor", "Error registering network callback", e)
            trySend(WifiConnectionStatus.Disconnected)
        }

        awaitClose {
            try {
                connectivityManager.unregisterNetworkCallback(callback)
            } catch (e: Exception) {
                Log.e("WifiRssiMonitor", "Error unregistering network callback", e)
            }
        }
    }

    interface WifiConnectionListener {
        fun onUpdate(ssid: String, rssi: Int)
        fun onLost()
    }

    @RequiresApi(Build.VERSION_CODES.S)
    private class Api31NetworkCallback(
        private val listener: WifiConnectionListener,
        private val wifiManager: WifiManager
    ) : ConnectivityManager.NetworkCallback(FLAG_INCLUDE_LOCATION_INFO) {

        @SuppressLint("MissingPermission")
        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            val info = capabilities.transportInfo
            if (info is WifiInfo) {
                val rssi = info.rssi
                var ssid = info.ssid
                if (ssid == WifiManager.UNKNOWN_SSID || ssid.isNullOrBlank()) {
                    ssid = wifiManager.connectionInfo.ssid ?: "Connected Wi-Fi"
                }
                listener.onUpdate(ssid.trim('"'), rssi)
            }
        }

        override fun onLost(network: Network) {
            listener.onLost()
        }
    }

    private class LegacyNetworkCallback(
        private val listener: WifiConnectionListener,
        private val wifiManager: WifiManager
    ) : ConnectivityManager.NetworkCallback() {

        @SuppressLint("MissingPermission")
        override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
            val info = capabilities.transportInfo
            if (info is WifiInfo) {
                val rssi = info.rssi
                var ssid = info.ssid
                if (ssid == WifiManager.UNKNOWN_SSID || ssid.isNullOrBlank()) {
                    ssid = wifiManager.connectionInfo.ssid ?: "Connected Wi-Fi"
                }
                listener.onUpdate(ssid.trim('"'), rssi)
            }
        }

        override fun onLost(network: Network) {
            listener.onLost()
        }
    }

    /**
     * Safe immediate check for RSSI (in dBm).
     */
    @SuppressLint("MissingPermission")
    fun getCurrentRssiDirectly(): Int {
        return try {
            val info = wifiManager.connectionInfo
            if (info != null && info.networkId != -1) {
                info.rssi
            } else {
                -127
            }
        } catch (e: Exception) {
            Log.e("WifiRssiMonitor", "Failed to retrieve current RSSI directly", e)
            -127
        }
    }

    /**
     * Safe immediate check for SSID.
     */
    @SuppressLint("MissingPermission")
    fun getCurrentSsidDirectly(): String {
        return try {
            val info = wifiManager.connectionInfo
            if (info != null && info.networkId != -1) {
                val ssid = info.ssid
                if (ssid != WifiManager.UNKNOWN_SSID && !ssid.isNullOrBlank()) {
                    ssid.trim('"')
                } else {
                    "Connected Wi-Fi"
                }
            } else {
                "Unknown SSID"
            }
        } catch (e: Exception) {
            "Unknown SSID"
        }
    }
}
