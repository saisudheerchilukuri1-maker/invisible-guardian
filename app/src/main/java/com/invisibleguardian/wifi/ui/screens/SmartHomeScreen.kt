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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.invisibleguardian.wifi.engine.HomeMode
import com.invisibleguardian.wifi.engine.PresenceState
import com.invisibleguardian.wifi.ui.theme.*

@Composable
fun SmartHomeScreen(
    viewModel: com.invisibleguardian.wifi.ui.viewmodel.MonitoringViewModel,
    modifier: Modifier = Modifier
) {
    val lightState by viewModel.lightState.collectAsState()
    val fanState by viewModel.fanState.collectAsState()
    val acState by viewModel.acState.collectAsState()
    val homeMode by viewModel.homeMode.collectAsState()
    val presenceState by viewModel.presenceState.collectAsState()
    val isMonitoring by viewModel.isMonitoring.collectAsState()
    val timerActive by viewModel.absenceTimerActive.collectAsState()
    val timerValue by viewModel.absenceTimerValue.collectAsState()
    val historyEvents by viewModel.historyEvents.collectAsState()
    val securityAlertTriggered by viewModel.securityAlertTriggered.collectAsState()

    val scrollState = rememberScrollState()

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
            text = "SMART AUTOMATION",
            color = PrimaryTech,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "Camera-Free Smart Appliance Controls",
            color = TextSecondary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Security Alert for Away Mode
        AnimatedVisibility(
            visible = securityAlertTriggered && homeMode == HomeMode.AWAY,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, StatusSuspected, RoundedCornerShape(16.dp))
                    .padding(bottom = 16.dp),
                colors = CardDefaults.cardColors(containerColor = StatusSuspected.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Alert",
                            tint = StatusSuspected,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = "🚨 UNEXPECTED ACTIVITY DETECTED",
                            color = StatusSuspected,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Movement detected while Away Mode is active.",
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { viewModel.dismissSecurityAlert() },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DarkBorder,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("DISMISS", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }

                        Button(
                            onClick = { /* Demo navigates to logs */ },
                            modifier = Modifier
                                .weight(1.3f)
                                .height(40.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = StatusSuspected,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("VIEW ACTIVITY", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // Mode Selection Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "SYSTEM CONTROLLER MODE",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val isHome = homeMode == HomeMode.HOME
                    val isAway = homeMode == HomeMode.AWAY

                    Button(
                        onClick = { viewModel.setHomeMode(HomeMode.HOME) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isHome) PrimaryTech else DarkBorder,
                            contentColor = if (isHome) Color.Black else TextSecondary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Home,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("HOME MODE", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Button(
                        onClick = { viewModel.setHomeMode(HomeMode.AWAY) },
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAway) StatusSuspected else DarkBorder,
                            contentColor = if (isAway) TextPrimary else TextSecondary
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("AWAY MODE", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = if (isHome) {
                        "Environmental human presence dynamically controls appliances (Lights, Fans, AC). Switch to Away Mode when leaving."
                    } else {
                        "🔒 Home monitoring active. Sensors will alert on unexpected entries. Energy saving is fully optimized."
                    },
                    color = TextMuted,
                    fontSize = 11.sp,
                    lineHeight = 15.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Room Status Panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(text = "ROOM MONITORING", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Text(text = "Living Room", color = TextPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "PRESENCE", color = TextMuted, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    val statusText = if (homeMode == HomeMode.AWAY) {
                        "🟢 HOME SECURE"
                    } else {
                        when (presenceState) {
                            PresenceState.EMPTY -> "🔴 EMPTY"
                            PresenceState.PERSON_PRESENT -> "🟢 PERSON PRESENT"
                            PresenceState.PERSON_MOVING -> "🟢 MOVEMENT DETECTED"
                            PresenceState.PERSON_APPROACHING -> "🟡 PERSON ENTERING"
                            PresenceState.PERSON_LEAVING -> "🟡 PERSON LEAVING"
                            PresenceState.UNEXPECTED_ACTIVITY -> "🚨 ALERT"
                            PresenceState.POSSIBLE_FALL -> "🚨 FALL ALERT"
                        }
                    }
                    Text(
                        text = statusText,
                        color = when {
                            homeMode == HomeMode.AWAY -> StatusStable
                            presenceState == PresenceState.EMPTY -> TextMuted
                            presenceState == PresenceState.PERSON_PRESENT || presenceState == PresenceState.PERSON_MOVING -> StatusStable
                            presenceState == PresenceState.UNEXPECTED_ACTIVITY || presenceState == PresenceState.POSSIBLE_FALL -> StatusSuspected
                            else -> StatusChanging
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Device Controls Card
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
                    Text(
                        text = "VIRTUAL DEVICES (SIMULATED)",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "AUTOMATION:",
                            color = TextMuted,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isMonitoring) "ACTIVE" else "PAUSED",
                            color = if (isMonitoring) StatusStable else TextMuted,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Countdown Timer Banner if active
                AnimatedVisibility(visible = timerActive) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(SecondaryTech.copy(alpha = 0.15f))
                            .border(1.dp, SecondaryTech.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Timer",
                                    tint = SecondaryTech,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "ABSENCE COUNTDOWN ACTIVE",
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${timerValue}s remaining",
                                color = SecondaryTech,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }

                // Individual Devices
                DeviceRow(
                    label = "💡 LIGHT",
                    isOn = lightState,
                    onToggle = { viewModel.toggleLight() },
                    isAutomated = isMonitoring && homeMode == HomeMode.HOME
                )

                Spacer(modifier = Modifier.height(8.dp))

                DeviceRow(
                    label = "🌀 FAN",
                    isOn = fanState,
                    onToggle = { viewModel.toggleFan() },
                    isAutomated = isMonitoring && homeMode == HomeMode.HOME
                )

                Spacer(modifier = Modifier.height(8.dp))

                DeviceRow(
                    label = "❄️ AIR CONDITIONER",
                    isOn = acState,
                    onToggle = { viewModel.toggleAc() },
                    isAutomated = isMonitoring && homeMode == HomeMode.HOME
                )

                Spacer(modifier = Modifier.height(16.dp))
                Divider(color = DarkBorder, thickness = 1.dp)
                Spacer(modifier = Modifier.height(12.dp))

                // Energy Saving Info
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Energy Saving Mode",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                    Text(
                        text = if (!lightState && !fanState && !acState) "OPTIMIZED (0W)" else "CONSUMPTION ACTIVE",
                        color = if (!lightState && !fanState && !acState) StatusStable else Color(0xFFFFB300),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Activity Logs Section
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "AUTOMATION ACTIVITY LOG",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Get top 4 newest automation logs
                val automationLogs = historyEvents.filter {
                    it.type == com.invisibleguardian.wifi.engine.HistoryEventType.AUTOMATION
                }.take(4)

                if (automationLogs.isEmpty()) {
                    Text(
                        text = "No automation events registered yet.",
                        color = TextMuted,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                } else {
                    automationLogs.forEach { log ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = log.message,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = log.timeFormatted,
                                color = TextMuted,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun DeviceRow(
    label: String,
    isOn: Boolean,
    onToggle: () -> Unit,
    isAutomated: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (isOn) PrimaryTech.copy(alpha = 0.08f) else Color.Transparent)
            .border(
                1.dp,
                if (isOn) PrimaryTech.copy(alpha = 0.4f) else DarkBorder.copy(alpha = 0.4f),
                RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = label,
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (isAutomated) "AI Auto-Sensing" else "Manual Control Override",
                color = TextMuted,
                fontSize = 10.sp
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isOn) StatusStable.copy(alpha = 0.15f) else TextMuted.copy(alpha = 0.15f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (isOn) "ON" else "OFF",
                    color = if (isOn) StatusStable else TextMuted,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Switch(
                checked = isOn,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PrimaryTech,
                    checkedTrackColor = PrimaryTech.copy(alpha = 0.3f),
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = DarkBorder
                )
            )
        }
    }
}
