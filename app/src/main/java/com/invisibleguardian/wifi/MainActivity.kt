package com.invisibleguardian.wifi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewmodel.compose.viewModel
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.invisibleguardian.wifi.ui.screens.*
import com.invisibleguardian.wifi.ui.theme.*
import com.invisibleguardian.wifi.ui.viewmodel.MonitoringViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            InvisibleGuardianTheme {
                MainAppScreen()
            }
        }
    }
}

/**
 * Main application navigation wrapper and scaffold.
 */
@Composable
fun MainAppScreen() {
    val navController = rememberNavController()
    val viewModel: MonitoringViewModel = viewModel()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF090D1A), // Dark themed bottom navigation
                tonalElevation = 8.dp,
                modifier = Modifier
                    .height(72.dp)
                    .border(top = 1.dp, color = DarkBorder)
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                // 1. Dashboard Tab
                NavigationBarItem(
                    selected = currentRoute == "dashboard",
                    onClick = {
                        if (currentRoute != "dashboard") {
                            navController.navigate("dashboard") {
                                popUpTo("dashboard") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Dashboard") },
                    label = { Text("Dashboard", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryTech,
                        selectedTextColor = PrimaryTech,
                        indicatorColor = DarkSurface,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )

                // 2. Wi-Fi Tab
                NavigationBarItem(
                    selected = currentRoute == "wifi_sensing",
                    onClick = {
                        if (currentRoute != "wifi_sensing") {
                            navController.navigate("wifi_sensing") {
                                popUpTo("dashboard") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = { Icon(Icons.Default.Info, contentDescription = "Wi-Fi Sensing") },
                    label = { Text("Wi-Fi", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryTech,
                        selectedTextColor = PrimaryTech,
                        indicatorColor = DarkSurface,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )

                // 3. Smart Home Tab
                NavigationBarItem(
                    selected = currentRoute == "smart_home",
                    onClick = {
                        if (currentRoute != "smart_home") {
                            navController.navigate("smart_home") {
                                popUpTo("dashboard") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = { Icon(Icons.Default.Check, contentDescription = "Smart Home") }, // Check or custom representing active devices
                    label = { Text("Smart Home", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryTech,
                        selectedTextColor = PrimaryTech,
                        indicatorColor = DarkSurface,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )

                // 4. History Tab
                NavigationBarItem(
                    selected = currentRoute == "history",
                    onClick = {
                        if (currentRoute != "history") {
                            navController.navigate("history") {
                                popUpTo("dashboard") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = { Icon(Icons.Default.List, contentDescription = "History") },
                    label = { Text("History", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryTech,
                        selectedTextColor = PrimaryTech,
                        indicatorColor = DarkSurface,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )

                // 5. Settings / Demo Tab
                NavigationBarItem(
                    selected = currentRoute == "settings_demo",
                    onClick = {
                        if (currentRoute != "settings_demo") {
                            navController.navigate("settings_demo") {
                                popUpTo("dashboard") { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Demo Controls") },
                    label = { Text("Demo Settings", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = PrimaryTech,
                        selectedTextColor = PrimaryTech,
                        indicatorColor = DarkSurface,
                        unselectedIconColor = TextMuted,
                        unselectedTextColor = TextMuted
                    )
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("dashboard") {
                DashboardScreen(viewModel = viewModel)
            }
            composable("wifi_sensing") {
                WifiSensingScreen(viewModel = viewModel)
            }
            composable("smart_home") {
                SmartHomeScreen(viewModel = viewModel)
            }
            composable("history") {
                HistoryScreen(viewModel = viewModel)
            }
            composable("settings_demo") {
                DemoControlsScreen(viewModel = viewModel)
            }
        }
    }
}
