package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeveloperBoard
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.PerformanceMode
import com.example.ui.GameSpaceUiState
import com.example.ui.components.IntStepperSliderCard
import com.example.ui.components.TacticalSectionHeader
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboGreen
import com.example.ui.theme.VoltAmber
import java.util.Locale

@Composable
fun SystemToolboxScreen(
    state: GameSpaceUiState,
    onToggleOverlay: (Boolean) -> Unit,
    onOpenOverlaySettings: () -> Unit,
    onOpenDndSettings: () -> Unit,
    onOpenDpiSettings: () -> Unit,
    onSetPerformanceMode: (PerformanceMode) -> Unit,
    onUpdateGlobalBool: (String, Boolean) -> Unit,
    onUpdateSidebarOpacity: (Int) -> Unit,
    onTriggerBoost: () -> Unit
) {
    val context = LocalContext.current
    val telemetry = state.telemetry
    var previewSidebarOpen by remember { mutableStateOf(false) }

    val hasNotificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    } else {
        true
    }

    val notificationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && telemetry.canDrawOverlays) {
            onToggleOverlay(true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Floating In-Game Sidebar & Permissions Hub
        item {
            TacticalSectionHeader(
                title = "Floating In-Game Sidebar",
                subtitle = "Works over Free Fire & any game on all Android phones",
                accentColor = ElectricCyan
            )
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CarbonCard,
                border = BorderStroke(1.dp, if (state.isOverlayActive) TurboGreen.copy(alpha = 0.65f) else CarbonBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (state.isOverlayActive) "Floating HUD Active" else "Enable Floating Sidebar",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "Draggable pill with live Temp, Ping, Tap/Swipe +/- & Crosshair",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                        Switch(
                            checked = state.isOverlayActive,
                            onCheckedChange = { enable ->
                                if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                                    notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    onToggleOverlay(enable)
                                }
                            },
                            modifier = Modifier.testTag("toolbox_overlay_switch"),
                            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = TurboGreen)
                        )
                    }

                    // Permission Readiness Rows
                    PermissionStatusRow(
                        icon = Icons.Default.Layers,
                        title = "Display Over Other Apps",
                        granted = telemetry.canDrawOverlays,
                        actionLabel = if (telemetry.canDrawOverlays) "Granted" else "Grant",
                        onAction = onOpenOverlaySettings
                    )
                    PermissionStatusRow(
                        icon = Icons.Default.DoNotDisturbOn,
                        title = "Do Not Disturb Shield Access",
                        granted = telemetry.hasDndPolicyAccess,
                        actionLabel = if (telemetry.hasDndPolicyAccess) "Granted" else "Allow",
                        onAction = onOpenDndSettings
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        PermissionStatusRow(
                            icon = Icons.Default.Notifications,
                            title = "Foreground HUD Notification",
                            granted = hasNotificationPermission,
                            actionLabel = if (hasNotificationPermission) "Granted" else "Allow",
                            onAction = { notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }
                        )
                    }

                    // Interactive In-App Preview of the Floating Dock
                    OutlinedButton(
                        onClick = { previewSidebarOpen = !previewSidebarOpen },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (previewSidebarOpen) "Hide In-App Dock Preview" else "Preview Floating Dock Style",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    AnimatedVisibility(visible = previewSidebarOpen) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = ObsidianBg.copy(alpha = state.settings.sidebarOpacityPercent / 100f),
                            border = BorderStroke(1.5.dp, ElectricCyan.copy(alpha = 0.7f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "GAME SPACE // ${state.activeProfile.displayName.uppercase()}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ElectricCyan
                                )
                                Text(
                                    text = "RAM ${telemetry.usedRamPercent}% • ${String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius)} • ${telemetry.currentRefreshRate}Hz",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PerformanceMode.entries.take(3).forEach { mode ->
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onSetPerformanceMode(mode) },
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (state.activeProfile.performanceMode == mode.id) ElectricCyan.copy(alpha = 0.2f) else CarbonCard,
                                            border = BorderStroke(1.dp, CarbonBorder)
                                        ) {
                                            Text(
                                                text = mode.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextPrimary,
                                                modifier = Modifier.padding(vertical = 6.dp),
                                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                            )
                                        }
                                    }
                                }
                                Button(
                                    onClick = onTriggerBoost,
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(containerColor = TurboGreen, contentColor = ObsidianBg)
                                ) {
                                    Text("Quick Boost Memory", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Global Game Space Customization
        item {
            TacticalSectionHeader(
                title = "Game Space Behavior",
                subtitle = "Customize sidebar opacity, launch automation & HUD stats",
                accentColor = EmberOrange
            )
            Spacer(modifier = Modifier.height(10.dp))

            IntStepperSliderCard(
                title = "Floating Sidebar Opacity",
                subtitle = "Adjust transparency of the in-game overlay panel",
                unitSuffix = "%",
                value = state.settings.sidebarOpacityPercent,
                range = 45..100,
                step = 5,
                accentColor = ElectricCyan,
                onValueChange = onUpdateSidebarOpacity
            )
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = CarbonCard,
                border = BorderStroke(1.dp, CarbonBorder)
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    SettingSwitchRow(
                        title = "Auto-Clean RAM on Game Launch",
                        subtitle = "Stabilizes memory before Free Fire opens",
                        checked = state.settings.autoCleanRamOnLaunch,
                        onCheckedChange = { onUpdateGlobalBool("auto_clean", it) }
                    )
                    SettingSwitchRow(
                        title = "Show Temperature in HUD",
                        subtitle = "Displays live battery thermal status",
                        checked = state.settings.showTempInHud,
                        onCheckedChange = { onUpdateGlobalBool("temp_hud", it) }
                    )
                    SettingSwitchRow(
                        title = "Show Live Ping in HUD",
                        subtitle = "Monitors Wi-Fi / 5G latency spikes",
                        checked = state.settings.showPingInHud,
                        onCheckedChange = { onUpdateGlobalBool("ping_hud", it) }
                    )
                    SettingSwitchRow(
                        title = "Tactical Haptic Feedback",
                        subtitle = "Subtle vibration when switching engine modes",
                        checked = state.settings.hapticsEnabled,
                        onCheckedChange = { onUpdateGlobalBool("haptics", it) }
                    )
                }
            }
        }

        // Hardware Inspector (All Android Compatibility)
        item {
            TacticalSectionHeader(
                title = "Phone Hardware Inspector",
                subtitle = "Real-time diagnostics read directly from your Android device",
                accentColor = VoltAmber
            )
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CarbonCard,
                border = BorderStroke(1.dp, CarbonBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhoneAndroid, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(22.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(telemetry.deviceModel, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(telemetry.androidVersion, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        }
                    }

                    // RAM Bar
                    Column {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("System Memory (RAM)", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                            Text(
                                "${telemetry.totalRamMb - telemetry.availableRamMb} / ${telemetry.totalRamMb} MB (${telemetry.usedRamPercent}%)",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        LinearProgressIndicator(
                            progress = { telemetry.usedRamPercent / 100f },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = ElectricCyan,
                            trackColor = CarbonElevated
                        )
                    }

                    HardwareSpecRow("CPU Architecture", "${telemetry.cpuCores} Cores${telemetry.cpuFreqMhz?.let { " @ ${it}MHz" } ?: ""}")
                    HardwareSpecRow("Display Resolution", "${telemetry.screenResolution} (${telemetry.densityDpi} dpi)")
                    HardwareSpecRow("Supported Refresh Rates", telemetry.supportedRefreshRates.joinToString(", ") { "${it}Hz" })
                    HardwareSpecRow("Smallest Width (DPI)", "${telemetry.currentSmallestWidthDp} dp")
                    HardwareSpecRow("Battery & Thermal", "${telemetry.batteryPercent}% • ${String.format(Locale.US, "%.1f°C", telemetry.batteryTempCelsius)} (${telemetry.thermalStatusLabel}) • ${telemetry.batteryVoltageMv}mV")

                    OutlinedButton(
                        onClick = onOpenDpiSettings,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.DeveloperBoard, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Display / Developer DPI Settings")
                    }
                }
            }
        }
    }
}

@Composable
private fun PermissionStatusRow(
    icon: ImageVector,
    title: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(CarbonElevated)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
                imageVector = if (granted) Icons.Default.CheckCircle else Icons.Default.WarningAmber,
                contentDescription = null,
                tint = if (granted) TurboGreen else VoltAmber,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(icon, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onAction),
            shape = RoundedCornerShape(8.dp),
            color = if (granted) TurboGreen.copy(alpha = 0.16f) else ElectricCyan.copy(alpha = 0.18f)
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = if (granted) TurboGreen else ElectricCyan,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = ElectricCyan)
        )
    }
}

@Composable
private fun HardwareSpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(value, style = MaterialTheme.typography.labelMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
    }
}
