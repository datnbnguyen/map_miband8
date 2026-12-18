package com.band8nav

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DisplaySettings
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Watch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.band8nav.data.NavigationRuntimeState
import com.band8nav.data.SettingsRepository
import com.band8nav.simulator.NavigationSimulator
import com.band8nav.ui.screens.DeviceScreen
import com.band8nav.ui.screens.DisplayScreen
import com.band8nav.ui.screens.HomeScreen
import com.band8nav.ui.screens.SettingsScreen
import com.band8nav.ui.theme.Band8NavTheme
import com.band8nav.ui.theme.BgDark
import com.band8nav.ui.theme.CardDark
import com.band8nav.ui.theme.TextPrimary
import com.band8nav.util.PermissionHelper

private enum class NavTab(val label: String, val icon: ImageVector) {
    HOME("Chỉ đường", Icons.Default.Navigation),
    DISPLAY("Màn hình", Icons.Default.DisplaySettings),
    DEVICE("Thiết bị", Icons.Default.Watch),
    SETTINGS("Cài đặt", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {

    private lateinit var settingsRepository: SettingsRepository
    private lateinit var simulator: NavigationSimulator

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        settingsRepository = SettingsRepository.getInstance(applicationContext)
        simulator = NavigationSimulator(applicationContext)

        setContent {
            Band8NavTheme {
                val context = LocalContext.current
                val lifecycleOwner = LocalLifecycleOwner.current

                val settings by settingsRepository.settings.collectAsState()
                val isListenerConnected by NavigationRuntimeState.isListenerConnected.collectAsState()
                val isSimulating by NavigationRuntimeState.isSimulating.collectAsState()
                val lastPayload by NavigationRuntimeState.lastAlertPayload.collectAsState()
                val recentLogs by NavigationRuntimeState.recentLogs.collectAsState()

                var currentTab by remember { mutableStateOf(NavTab.HOME) }
                var permissionStatus by remember { mutableStateOf(PermissionHelper.checkStatus(context)) }

                val postNotificationLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) {
                    permissionStatus = PermissionHelper.checkStatus(context)
                }

                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            permissionStatus = PermissionHelper.checkStatus(context)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                Scaffold(
                    containerColor = BgDark,
                    topBar = {
                        TopAppBar(
                            title = {
                                Text(
                                    text = "Band8Nav · ${currentTab.label}",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark)
                        )
                    },
                    bottomBar = {
                        NavigationBar(containerColor = CardDark) {
                            NavTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    selected = currentTab == tab,
                                    onClick = { currentTab = tab },
                                    icon = { Icon(tab.icon, contentDescription = tab.label) },
                                    label = { Text(tab.label) }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentTab) {
                            NavTab.HOME -> HomeScreen(
                                settings = settings,
                                permissionStatus = permissionStatus,
                                isListenerConnected = isListenerConnected,
                                isSimulating = isSimulating,
                                lastPayload = lastPayload,
                                recentLogs = recentLogs,
                                onSendTestAlert = { simulator.sendSingleTestAlert() },
                                onToggleSimulation = { simulator.toggleSimulation() },
                                onOpenDeviceTab = { currentTab = NavTab.DEVICE }
                            )

                            NavTab.DISPLAY -> DisplayScreen(
                                settings = settings,
                                lastPayload = lastPayload,
                                onUpdateSettings = { settingsRepository.update(it) }
                            )

                            NavTab.DEVICE -> DeviceScreen(
                                settings = settings,
                                permissionStatus = permissionStatus,
                                onRequestPostNotificationPermission = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        postNotificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    } else {
                                        PermissionHelper.openAppDetailsSettings(context)
                                    }
                                },
                                onUpdateSettings = { settingsRepository.update(it) }
                            )

                            NavTab.SETTINGS -> SettingsScreen(
                                settings = settings,
                                onUpdateSettings = { settingsRepository.update(it) }
                            )
                        }
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        simulator.stopSimulation()
        super.onDestroy()
    }
}
