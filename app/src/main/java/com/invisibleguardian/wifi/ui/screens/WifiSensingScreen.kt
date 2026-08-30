package com.invisibleguardian.wifi.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.invisibleguardian.wifi.engine.PresenceState
import com.invisibleguardian.wifi.ui.components.LiveRssiChart
import com.invisibleguardian.wifi.ui.theme.*
import java.util.Locale

@Composable
fun WifiSensingScreen(
    viewModel: com.invisibleguardian.wifi.ui.viewmodel.MonitoringViewModel,
    modifier: Modifier = Modifier
) {
    val signalStrength by viewModel.signalStrength.collectAsState()
    val signalStability by viewModel.signalStability.collectAsState()
    val signalVariation by viewModel.signalVariation.collectAsState()
    val presenceState by viewModel.presenceState.collectAsState()
    val activityLevel by viewModel.activityLevel.collectAsState()
    val isMonitoring by viewModel.isMonitoring.collectAsState()
    val chartSamples by viewModel.chartSamples.collectAsState()

    val scrollState = rememberScrollState()

    // Animation for Wi-Fi waves
    val infiniteTransition = rememberInfiniteTransition(label = "wifi_waves")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 40f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_offset"
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D1A))
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "WI-FI SENSING METRICS",
            color = PrimaryTech,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "Physical Layer Signal Analysis (Simulated)",
            color = TextSecondary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Large Live Graph
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "📡 RSSI SIGNAL OSCILLOSCOPE",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                LiveRssiChart(
                    samples = chartSamples,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Telemetry Details Grid
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "TELEMETRY READOUTS",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Current Signal", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = if (isMonitoring) "$signalStrength dBm" else "--- dBm",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Baseline (Quiet)", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = "-49.0 dBm",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Standard Deviation (Variation)", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = if (isMonitoring) String.format(Locale.US, "%.2f dB", signalVariation) else "0.00 dB",
                            color = SecondaryTech,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = "Environmental Activity", color = TextMuted, fontSize = 11.sp)
                        Text(
                            text = if (isMonitoring) activityLevel else "STANDBY",
                            color = when (activityLevel) {
                                "HIGH" -> StatusSuspected
                                "MEDIUM" -> StatusChanging
                                "LOW" -> StatusStable
                                else -> TextMuted
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Divider(color = DarkBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "DETECTION STATE:",
                        color = TextMuted,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                    val statusColor = when (presenceState) {
                        PresenceState.EMPTY -> TextMuted
                        PresenceState.PERSON_PRESENT -> StatusStable
                        PresenceState.POSSIBLE_FALL -> Color(0xFFF59E0B)
                        PresenceState.UNEXPECTED_ACTIVITY -> StatusSuspected
                        else -> StatusChanging
                    }
                    Text(
                        text = if (isMonitoring) presenceState.displayName.uppercase() else "OFFLINE",
                        color = if (isMonitoring) statusColor else TextMuted,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Visual Sensing Diagram Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "PROPAGATION SCHEMATIC",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.align(Alignment.Start)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Draw Wi-Fi Tx -> Human -> Rx Graphic
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val activeColor = if (isMonitoring) PrimaryTech else TextMuted
                    val waveColor = if (isMonitoring) {
                        when (presenceState) {
                            PresenceState.EMPTY -> PrimaryTech.copy(alpha = 0.25f)
                            PresenceState.PERSON_PRESENT -> StatusStable.copy(alpha = 0.35f)
                            PresenceState.PERSON_MOVING -> SecondaryTech.copy(alpha = 0.5f)
                            else -> StatusChanging.copy(alpha = 0.4f)
                        }
                    } else TextMuted.copy(alpha = 0.15f)

                    val occupantPresent = presenceState != PresenceState.EMPTY

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val canvasW = size.width
                        val canvasH = size.height

                        val txX = 50f
                        val rxX = canvasW - 50f
                        val centerY = canvasH / 2

                        // Draw Tx Node
                        drawCircle(color = activeColor, radius = 12.dp.toPx(), center = Offset(txX, centerY))
                        // Draw Rx Node
                        drawCircle(color = activeColor, radius = 12.dp.toPx(), center = Offset(rxX, centerY))

                        // Draw Waves (moving outward from Tx to center and center to Rx)
                        val maxWaves = 4
                        for (i in 0 until maxWaves) {
                            val radius = ((waveOffset + i * 30) % 120)
                            if (radius > 10) {
                                // Tx Waves
                                drawCircle(
                                    color = waveColor,
                                    radius = radius,
                                    center = Offset(txX, centerY),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                                // Rx Waves (reflecting/receiving)
                                drawCircle(
                                    color = waveColor,
                                    radius = radius,
                                    center = Offset(rxX, centerY),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            }
                        }

                        // Draw Text Labels on Canvas
                        // Tx/Rx are drawn, lets overlay icons in Compose inside Box instead of drawing full stickman on canvas
                    }

                    // Let's overlay composable icons for clean design
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📡", fontSize = 24.sp)
                            Text("TX (Router)", color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }

                        // Occupant / Subject
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(bottom = 12.dp)
                        ) {
                            if (occupantPresent && isMonitoring) {
                                Text(
                                    text = if (presenceState == PresenceState.POSSIBLE_FALL) "🛌" else "👤",
                                    fontSize = 32.sp
                                )
                                Text(
                                    text = if (presenceState == PresenceState.POSSIBLE_FALL) "FALL DETECTED" else "OCCUPANT",
                                    color = if (presenceState == PresenceState.POSSIBLE_FALL) StatusSuspected else StatusStable,
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.Monospace
                                )
                            } else {
                                Text("🛋️", fontSize = 28.sp)
                                Text("EMPTY ZONE", color = TextMuted, fontSize = 9.sp, fontFamily = FontFamily.Monospace)
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("📲", fontSize = 24.sp)
                            Text("RX (Receiver)", color = TextPrimary, fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "System analyzes RF disturbances (multipath fading) between Tx and Rx nodes to estimate human movements and breathing without visual cameras.",
                    color = TextMuted,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
