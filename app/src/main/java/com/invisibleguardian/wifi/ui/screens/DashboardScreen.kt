package com.invisibleguardian.wifi.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.invisibleguardian.wifi.engine.NotificationType
import com.invisibleguardian.wifi.engine.PresenceState
import com.invisibleguardian.wifi.ui.components.LiveRssiChart
import com.invisibleguardian.wifi.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: com.invisibleguardian.wifi.ui.viewmodel.MonitoringViewModel,
    modifier: Modifier = Modifier
) {
    val signalStrength by viewModel.signalStrength.collectAsState()
    val signalStability by viewModel.signalStability.collectAsState()
    val activityLevel by viewModel.activityLevel.collectAsState()
    val presenceState by viewModel.presenceState.collectAsState()
    val isMonitoring by viewModel.isMonitoring.collectAsState()
    val chartSamples by viewModel.chartSamples.collectAsState()
    val activeNotification by viewModel.activeNotification.collectAsState()
    val fallAlertTriggered by viewModel.fallAlertTriggered.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D1A)) // Ultra premium dark blue-black
            .padding(16.dp)
            .verticalScroll(scrollState),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App Header
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "INVISIBLE GUARDIAN",
            color = PrimaryTech,
            fontSize = 24.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 2.sp
        )
        Text(
            text = "AI-Powered Camera-Free Smart Home",
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
            letterSpacing = 0.5.sp
        )

        // Demo Mode Banner
        Spacer(modifier = Modifier.height(12.dp))
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFFFFB300).copy(alpha = 0.15f))
                .border(1.dp, Color(0xFFFFB300).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Demo Mode",
                    tint = Color(0xFFFFB300),
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "SIMULATION / DEMO MODE ACTIVE",
                    color = Color(0xFFFFB300),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Slide-in in-app alert/notification simulation cards
        AnimatedVisibility(
            visible = activeNotification != null,
            enter = slideInVertically() + fadeIn(),
            exit = slideOutVertically() + fadeOut(),
            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
        ) {
            activeNotification?.let { notif ->
                val cardColor = when (notif.type) {
                    NotificationType.AUTOMATION -> StatusStable
                    NotificationType.ENERGY_SAVING -> SecondaryTech
                    NotificationType.SECURITY_ALERT -> StatusSuspected
                    NotificationType.SAFETY_ALERT -> Color(0xFFF59E0B)
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, cardColor.copy(alpha = 0.7f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(cardColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = when (notif.type) {
                                    NotificationType.AUTOMATION -> Icons.Default.Check
                                    NotificationType.ENERGY_SAVING -> Icons.Default.Refresh
                                    NotificationType.SECURITY_ALERT -> Icons.Default.Lock
                                    NotificationType.SAFETY_ALERT -> Icons.Default.Warning
                                },
                                contentDescription = null,
                                tint = cardColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = notif.title,
                                color = cardColor,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = notif.message,
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(onClick = { viewModel.dismissNotification() }) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss",
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Wi-Fi Sensing Status Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "📡 WI-FI SENSING",
                            color = TextPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (isMonitoring) StatusStable.copy(alpha = 0.15f)
                                else TextMuted.copy(alpha = 0.15f)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(if (isMonitoring) StatusStable else TextMuted)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isMonitoring) "ACTIVE" else "INACTIVE",
                                color = if (isMonitoring) StatusStable else TextMuted,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Scrollable/Scrolling simulated graph
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .border(1.dp, DarkBorder.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                ) {
                    LiveRssiChart(
                        samples = chartSamples,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Signal Metrics Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "RSSI", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Text(
                            text = if (isMonitoring) "$signalStrength dBm" else "--- dBm",
                            color = PrimaryTech,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(DarkBorder)
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "STABILITY", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Text(
                            text = if (isMonitoring) "$signalStability%" else "---%",
                            color = SecondaryTech,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(30.dp)
                            .background(DarkBorder)
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(text = "ACTIVITY", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                        Text(
                            text = if (isMonitoring) activityLevel else "OFFLINE",
                            color = when (activityLevel) {
                                "HIGH" -> StatusSuspected
                                "MEDIUM" -> StatusChanging
                                "LOW" -> StatusStable
                                else -> TextMuted
                            },
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Dynamic State Status Card
        val statusColor = when (presenceState) {
            PresenceState.EMPTY -> TextMuted
            PresenceState.PERSON_APPROACHING -> StatusChanging
            PresenceState.PERSON_PRESENT -> StatusStable
            PresenceState.PERSON_MOVING -> PrimaryTech
            PresenceState.PERSON_LEAVING -> StatusChanging
            PresenceState.UNEXPECTED_ACTIVITY -> StatusSuspected
            PresenceState.POSSIBLE_FALL -> Color(0xFFF59E0B)
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, statusColor.copy(alpha = 0.8f), RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "DETECTION STATUS",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = if (isMonitoring) presenceState.displayName.uppercase() else "SYSTEM STANDBY",
                    color = if (isMonitoring) statusColor else TextMuted,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Safety Monitoring Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    if (fallAlertTriggered) Color(0xFFF59E0B) else DarkBorder,
                    RoundedCornerShape(16.dp)
                ),
            colors = CardDefaults.cardColors(
                containerColor = if (fallAlertTriggered) Color(0xFFF59E0B).copy(alpha = 0.08f) else DarkSurface
            ),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "SAFETY MONITORING",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (fallAlertTriggered) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(Color(0xFFF59E0B).copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = "Fall Alert",
                                tint = Color(0xFFF59E0B)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "🚨 POSSIBLE FALL DETECTED",
                                color = Color(0xFFF59E0B),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Room: Living Room\nActivity: Sudden movement followed by inactivity",
                                color = TextPrimary,
                                fontSize = 12.sp,
                                lineHeight = 16.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.dismissFallAlert() },
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusStable,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("MARK SAFE", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { viewModel.sendFallEmergencyAlert() },
                            modifier = Modifier
                                .weight(1.2f)
                                .height(42.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFF59E0B),
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("SEND ALERT", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "*This is a simulated safety demonstration. Not for medical use.",
                        color = TextMuted,
                        fontSize = 9.sp,
                        fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                    )
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(StatusStable)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MONITORING ACTIVE: NORMAL ACTIVITY",
                            color = StatusStable,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Control Toggle (Monitoring Switch)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    if (isMonitoring) viewModel.stopMonitoring() else viewModel.startMonitoring()
                },
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isMonitoring) StatusSuspected else PrimaryTech,
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (isMonitoring) "STOP MONITORING" else "START MONITORING",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            OutlinedButton(
                onClick = { viewModel.resetDemo() },
                modifier = Modifier
                    .weight(0.6f)
                    .height(50.dp)
                    .border(1.dp, DarkBorder, RoundedCornerShape(12.dp)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextSecondary),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "RESET DEMO",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}
