package com.invisibleguardian.wifi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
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
import com.invisibleguardian.wifi.engine.PresenceState
import com.invisibleguardian.wifi.ui.theme.*

@Composable
fun DemoControlsScreen(
    viewModel: com.invisibleguardian.wifi.ui.viewmodel.MonitoringViewModel,
    modifier: Modifier = Modifier
) {
    val presenceState by viewModel.presenceState.collectAsState()
    val isMonitoring by viewModel.isMonitoring.collectAsState()
    val homeMode by viewModel.homeMode.collectAsState()

    var timeoutVal by remember { mutableStateOf(10) } // Default 10s for fast hackathon demo!

    val scrollState = rememberScrollState()

    // Keep automation timeout synced
    LaunchedEffect(timeoutVal) {
        viewModel.setAbsenceTimeout(timeoutVal)
    }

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
            text = "DEMO CONTROLS",
            color = PrimaryTech,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black,
            fontFamily = FontFamily.SansSerif,
            letterSpacing = 1.5.sp
        )
        Text(
            text = "Hackathon Interactive Simulation Panel",
            color = TextSecondary,
            fontSize = 11.sp,
            fontFamily = FontFamily.Monospace
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Demo Configuration Options
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "DEMO CONFIGURATION",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Absence Timer Timeout",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Adjust countdown duration for testing leaves",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { if (timeoutVal > 5) timeoutVal -= 5 },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(DarkBorder)
                        ) {
                            Text("-", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }

                        Text(
                            text = "${timeoutVal}s",
                            color = PrimaryTech,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )

                        IconButton(
                            onClick = { if (timeoutVal < 60) timeoutVal += 5 },
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(DarkBorder)
                        ) {
                            Text("+", color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Simulation Trigger Buttons
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, DarkBorder, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "ENVIRONMENT SIMULATION TRIGGERS",
                    color = TextSecondary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Current Context Readout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0F172A))
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Active Mode: ${homeMode.name}", color = TextSecondary, fontSize = 10.sp, fontFamily = FontFamily.Monospace)
                    Text(
                        text = "State: ${presenceState.displayName}",
                        color = PrimaryTech,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }

                if (!isMonitoring) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(StatusSuspected.copy(alpha = 0.1f))
                            .border(1.dp, StatusSuspected.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "⚠️ START MONITORING (ON DASHBOARD/BELOW) TO ENABLE SIMULATION TRIGGERS",
                            color = StatusSuspected,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Grid of Triggers
                Spacer(modifier = Modifier.height(8.dp))
                
                DemoTriggerRow(
                    title = "1. EMPTY ROOM",
                    description = "Sets presence to EMPTY. Signal stabilizes.",
                    enabled = isMonitoring,
                    onClick = { viewModel.simulateEmpty() }
                )

                Spacer(modifier = Modifier.height(8.dp))

                DemoTriggerRow(
                    title = "2. PERSON ENTERS",
                    description = "Fluctuates signal, then triggers smart lights, fan, and AC ON.",
                    enabled = isMonitoring,
                    onClick = { viewModel.simulatePersonEnters() }
                )

                Spacer(modifier = Modifier.height(8.dp))

                DemoTriggerRow(
                    title = "3. PERSON PRESENT",
                    description = "Stable body signal, slight absorption reduction.",
                    enabled = isMonitoring,
                    onClick = { viewModel.simulatePersonPresent() }
                )

                Spacer(modifier = Modifier.height(8.dp))

                DemoTriggerRow(
                    title = "4. PERSON MOVING",
                    description = "Active fluctuations indicating walking.",
                    enabled = isMonitoring,
                    onClick = { viewModel.simulatePersonMoving() }
                )

                Spacer(modifier = Modifier.height(8.dp))

                DemoTriggerRow(
                    title = "5. PERSON LEAVES",
                    description = "Fluctuates signal, departs room, and starts absence countdown.",
                    enabled = isMonitoring,
                    onClick = { viewModel.simulatePersonLeaves() }
                )

                Spacer(modifier = Modifier.height(8.dp))

                DemoTriggerRow(
                    title = "6. UNEXPECTED ACTIVITY",
                    description = "In AWAY MODE: triggers the 🚨 security alert notification.",
                    enabled = isMonitoring,
                    onClick = { viewModel.simulateUnexpectedActivity() }
                )

                Spacer(modifier = Modifier.height(8.dp))

                DemoTriggerRow(
                    title = "7. POSSIBLE FALL",
                    description = "Simulates sudden fall spike followed by flatline body stillness.",
                    enabled = isMonitoring,
                    onClick = { viewModel.simulatePossibleFall() }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reset Card
        Button(
            onClick = { viewModel.resetDemo() },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = StatusSuspected,
                contentColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("RESET DEMO SEQUENCE", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun DemoTriggerRow(
    title: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF0F172A),
            contentColor = TextPrimary,
            disabledContainerColor = Color(0xFF0F172A).copy(alpha = 0.5f),
            disabledContentColor = TextMuted
        ),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    color = if (enabled) PrimaryTech else TextMuted,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    color = if (enabled) TextSecondary else TextMuted,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
            Text("⚡ TRIGGER", color = if (enabled) SecondaryTech else TextMuted, fontSize = 10.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}
