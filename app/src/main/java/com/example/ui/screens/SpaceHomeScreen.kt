package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BrightnessHigh
import androidx.compose.material.icons.filled.CenterFocusStrong
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoNotDisturbOn
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.NetworkPing
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameProfile
import com.example.data.InstalledAppInfo
import com.example.data.PerformanceMode
import com.example.ui.GameSpaceUiState
import com.example.ui.components.AppDrawableIcon
import com.example.ui.components.TacticalSectionHeader
import com.example.ui.components.TelemetryRingGauge
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboGreen
import com.example.ui.theme.VoltAmber
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpaceHomeScreen(
    state: GameSpaceUiState,
    onSelectGame: (String) -> Unit,
    onAddApp: (InstalledAppInfo) -> Unit,
    onRemoveGame: (String) -> Unit,
    onRefreshApps: () -> Unit,
    onSetPerformanceMode: (PerformanceMode) -> Unit,
    onTriggerBoost: () -> Unit,
    onLaunchGame: () -> Unit,
    onOpenTuner: () -> Unit,
    onToggleDnd: (Boolean) -> Unit,
    onToggleFloatingSidebar: (Boolean) -> Unit,
    onToggleBrightnessLock: (Boolean) -> Unit,
    onToggleCrosshair: (Boolean) -> Unit,
    loadAppDrawable: (String) -> android.graphics.drawable.Drawable?
) {
    var showAddAppSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Hero Banner & Live Telemetry Strip
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(210.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_arena_hero_1797515122346),
                    contentDescription = "Game Space Arena backdrop",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    ObsidianBg.copy(alpha = 0.45f),
                                    ObsidianBg.copy(alpha = 0.85f),
                                    ObsidianBg
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "GAME SPACE",
                                style = MaterialTheme.typography.displayLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "${state.telemetry.deviceModel} • ${state.telemetry.currentRefreshRate}Hz Display",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElectricCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = CarbonCard.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.NetworkPing,
                                    contentDescription = "Ping",
                                    tint = TurboGreen,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = state.telemetry.pingMs?.let { "${it} ms" } ?: "-- ms",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    // Live Hardware Pill Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HeroMetricChip(
                            icon = Icons.Default.Memory,
                            label = "RAM",
                            value = "${state.telemetry.usedRamPercent}%",
                            tint = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricChip(
                            icon = Icons.Default.Thermostat,
                            label = "TEMP",
                            value = String.format(Locale.US, "%.1f°C", state.telemetry.batteryTempCelsius),
                            tint = if (state.telemetry.batteryTempCelsius >= 41f) EmberOrange else TurboGreen,
                            modifier = Modifier.weight(1f)
                        )
                        HeroMetricChip(
                            icon = Icons.Default.Speed,
                            label = "DPI",
                            value = "${state.telemetry.currentSmallestWidthDp}",
                            tint = VoltAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Game Vault Carousel + Add Game button
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                TacticalSectionHeader(
                    title = "Game Vault",
                    subtitle = "Tap a title to load its touch & HUD profile",
                    trailing = {
                        OutlinedButton(
                            onClick = {
                                onRefreshApps()
                                showAddAppSheet = true
                            },
                            modifier = Modifier.testTag("add_game_button"),
                            border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add game",
                                tint = ElectricCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Add App",
                                style = MaterialTheme.typography.labelLarge,
                                color = ElectricCyan
                            )
                        }
                    }
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(state.profiles, key = { it.packageName }) { profile ->
                        val isSelected = profile.packageName == state.activeProfile.packageName
                        GameVaultCard(
                            profile = profile,
                            isSelected = isSelected,
                            drawable = remember(profile.packageName) { loadAppDrawable(profile.packageName) },
                            canRemove = state.profiles.size > 1,
                            onSelect = { onSelectGame(profile.packageName) },
                            onRemove = { onRemoveGame(profile.packageName) }
                        )
                    }
                }
            }
        }

        // Active Game Launch & Performance Turbine Engine
        item {
            val active = state.activeProfile
            val activeMode = PerformanceMode.fromId(active.performanceMode)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                color = CarbonCard,
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (activeMode == PerformanceMode.X_BOOST) EmberOrange.copy(alpha = 0.65f) else CarbonBorder
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TelemetryRingGauge(
                            progress = when (activeMode) {
                                PerformanceMode.ECO -> 0.42f
                                PerformanceMode.BALANCED -> 0.68f
                                PerformanceMode.PRO_GAMER -> 0.88f
                                PerformanceMode.X_BOOST -> 1.0f
                            },
                            centerPrimary = "${active.touchSamplingBoost}%",
                            centerSecondary = "TOUCH BOOST",
                            accentColor = if (activeMode == PerformanceMode.X_BOOST) EmberOrange else ElectricCyan,
                            secondaryAccent = if (activeMode == PerformanceMode.X_BOOST) VoltAmber else EmberOrange,
                            size = 114.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = active.displayName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${activeMode.label} • ${activeMode.cpuTargetLabel}",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (activeMode == PerformanceMode.X_BOOST) EmberOrange else ElectricCyan
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = String.format(
                                    Locale.US,
                                    "Swipe %.2fx • Tap %.2fx • FF Gen %d",
                                    active.swipeSensitivity,
                                    active.tapSensitivity,
                                    active.ffGeneral
                                ),
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = onTriggerBoost,
                                    modifier = Modifier.testTag("boost_ram_button"),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    border = BorderStroke(1.dp, TurboGreen.copy(alpha = 0.6f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Bolt,
                                        contentDescription = "Boost RAM",
                                        tint = TurboGreen,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (state.isBoosting) "Cleaning..." else "Boost RAM",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TurboGreen
                                    )
                                }
                                OutlinedButton(
                                    onClick = onOpenTuner,
                                    modifier = Modifier.testTag("open_tuner_shortcut"),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.6f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = "Customize",
                                        tint = ElectricCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Tune",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ElectricCyan
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 4-Mode Performance Selector (Realme / Infinix style)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PerformanceMode.entries.forEach { mode ->
                            val selected = mode == activeMode
                            val chipColor = when {
                                selected && mode == PerformanceMode.X_BOOST -> EmberOrange
                                selected -> ElectricCyan
                                else -> CarbonElevated
                            }
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { onSetPerformanceMode(mode) }
                                    .testTag("mode_${mode.id.lowercase()}"),
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) chipColor.copy(alpha = 0.18f) else CarbonElevated,
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = if (selected) chipColor else CarbonBorder
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = mode.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) chipColor else TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = mode.cpuTargetLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Primary Launch Action
                    Button(
                        onClick = onLaunchGame,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("boost_and_launch_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activeMode == PerformanceMode.X_BOOST) EmberOrange else ElectricCyan,
                            contentColor = Color(0xFF050A12)
                        )
                    ) {
                        Icon(
                            imageVector = if (state.isActiveGameInstalled) Icons.Default.RocketLaunch else Icons.Default.PlayArrow,
                            contentDescription = "Boost and launch",
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (state.isActiveGameInstalled) {
                                "BOOST & LAUNCH ${active.displayName.uppercase()}"
                            } else {
                                "GET ${active.displayName.uppercase()} / APPLY PROFILE"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Quick Tactical Shields
        item {
            val active = state.activeProfile
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                TacticalSectionHeader(
                    title = "In-Game Shields",
                    subtitle = "Instant toggles for uninterrupted Free Fire rank push",
                    accentColor = EmberOrange
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickShieldTile(
                        icon = Icons.Default.DoNotDisturbOn,
                        title = "DND Shield",
                        subtitle = if (state.telemetry.isDndCurrentlyActive) "Silencing alerts" else "Tap to block alerts",
                        active = active.dndShield,
                        accent = ElectricCyan,
                        modifier = Modifier.weight(1f).testTag("shield_dnd"),
                        onClick = { onToggleDnd(!active.dndShield) }
                    )
                    QuickShieldTile(
                        icon = Icons.Default.Layers,
                        title = "Floating HUD",
                        subtitle = if (state.isOverlayActive) "Sidebar active" else "In-game dock",
                        active = state.isOverlayActive,
                        accent = TurboGreen,
                        modifier = Modifier.weight(1f).testTag("shield_overlay"),
                        onClick = { onToggleFloatingSidebar(!state.isOverlayActive) }
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickShieldTile(
                        icon = Icons.Default.BrightnessHigh,
                        title = "Brightness Lock",
                        subtitle = if (active.brightnessLock) "Locked at ${active.brightnessLevel}%" else "Auto brightness",
                        active = active.brightnessLock,
                        accent = VoltAmber,
                        modifier = Modifier.weight(1f).testTag("shield_brightness"),
                        onClick = { onToggleBrightnessLock(!active.brightnessLock) }
                    )
                    QuickShieldTile(
                        icon = Icons.Default.CenterFocusStrong,
                        title = "Crosshair Aim",
                        subtitle = if (active.showCrosshair) "Reticle active" else "Off-screen sniper aid",
                        active = active.showCrosshair,
                        accent = EmberOrange,
                        modifier = Modifier.weight(1f).testTag("shield_crosshair"),
                        onClick = { onToggleCrosshair(!active.showCrosshair) }
                    )
                }
            }
        }
    }

    if (showAddAppSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var searchQuery by remember { mutableStateOf("") }
        var gamesOnly by remember { mutableStateOf(false) }

        ModalBottomSheet(
            onDismissRequest = { showAddAppSheet = false },
            sheetState = sheetState,
            containerColor = MidnightSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "ADD GAME OR APP TO SPACE",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary
                )
                Text(
                    text = "Works with any app installed on your phone",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(12.dp))
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search installed apps...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !gamesOnly,
                        onClick = { gamesOnly = false },
                        label = { Text("All Apps") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ElectricCyan.copy(alpha = 0.2f))
                    )
                    FilterChip(
                        selected = gamesOnly,
                        onClick = { gamesOnly = true },
                        label = { Text("Detected Games") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmberOrange.copy(alpha = 0.2f))
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                val filteredApps = remember(state.installedApps, searchQuery, gamesOnly) {
                    state.installedApps.filter { app ->
                        (!gamesOnly || app.isLikelyGame) &&
                            (searchQuery.isBlank() || app.label.contains(searchQuery, ignoreCase = true) ||
                                app.packageName.contains(searchQuery, ignoreCase = true))
                    }
                }
                if (filteredApps.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (state.isScanningApps) "Scanning installed apps..." else "No matching apps found",
                            style = MaterialTheme.typography.bodyLarge,
                            color = TextSecondary
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(340.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredApps, key = { it.packageName }) { app ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = CarbonCard,
                                border = BorderStroke(1.dp, if (app.isAddedToSpace) ElectricCyan.copy(alpha = 0.5f) else CarbonBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onAddApp(app)
                                        showAddAppSheet = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    AppDrawableIcon(
                                        drawable = app.icon,
                                        contentDescription = app.label,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = app.label,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (app.isAddedToSpace) "In Vault • Tap to select" else app.packageName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (app.isAddedToSpace) ElectricCyan else TextSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Add,
                                        contentDescription = "Add ${app.label}",
                                        tint = ElectricCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroMetricChip(
    icon: ImageVector,
    label: String,
    value: String,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = CarbonCard.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, CarbonBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = tint,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Text(text = value, style = MaterialTheme.typography.labelMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun GameVaultCard(
    profile: GameProfile,
    isSelected: Boolean,
    drawable: android.graphics.drawable.Drawable?,
    canRemove: Boolean,
    onSelect: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        modifier = Modifier
            .width(178.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onSelect)
            .testTag("game_card_${profile.packageName}"),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) CarbonElevated else CarbonCard,
        border = BorderStroke(
            width = if (isSelected) 1.6.dp else 1.dp,
            color = if (isSelected) ElectricCyan else CarbonBorder
        )
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                AppDrawableIcon(
                    drawable = drawable,
                    contentDescription = profile.displayName,
                    modifier = Modifier.size(48.dp),
                    fallbackTint = if (isSelected) ElectricCyan else EmberOrange
                )
                AnimatedVisibility(visible = canRemove && !profile.packageName.startsWith("com.dts.freefire")) {
                    IconButton(onClick = onRemove) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Remove ${profile.displayName}",
                            tint = TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = profile.displayName,
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = PerformanceMode.fromId(profile.performanceMode).label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) ElectricCyan else TextSecondary
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(if (isSelected) TurboGreen else TextSecondary)
                )
                Text(
                    text = String.format(Locale.US, "Swipe %.2fx", profile.swipeSensitivity),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
private fun QuickShieldTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    active: Boolean,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (active) accent.copy(alpha = 0.14f) else CarbonCard,
        border = BorderStroke(1.dp, if (active) accent.copy(alpha = 0.7f) else CarbonBorder)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (active) accent.copy(alpha = 0.22f) else CarbonElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (active) accent else TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) accent else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
