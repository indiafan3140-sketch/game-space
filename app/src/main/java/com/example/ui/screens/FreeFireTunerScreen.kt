package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameProfile
import com.example.data.VisionFilter
import com.example.ui.FreeFirePreset
import com.example.ui.GameSpaceUiState
import com.example.ui.components.CrosshairPreviewCanvas
import com.example.ui.components.IntStepperSliderCard
import com.example.ui.components.StepperSliderCard
import com.example.ui.components.TacticalSectionHeader
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TurboGreen
import com.example.ui.theme.VoltAmber
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun FreeFireTunerScreen(
    state: GameSpaceUiState,
    onUpdateProfile: ((GameProfile) -> GameProfile) -> Unit,
    onApplyPreset: (FreeFirePreset) -> Unit,
    onCopyConfig: () -> Unit,
    onOpenDpiSettings: () -> Unit,
    onToggleOverlay: (Boolean) -> Unit
) {
    val profile = state.activeProfile
    var activeSectionFilter by remember { mutableIntStateOf(0) } // 0=All, 1=Touch/Swipe, 2=FF 200x, 3=Display/Aim

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Tactical Banner Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(155.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_tactical_banner_1797515122016),
                    contentDescription = "Free Fire Sensitivity Studio",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ObsidianBg.copy(alpha = 0.35f),
                                    ObsidianBg.copy(alpha = 0.85f),
                                    ObsidianBg
                                )
                            )
                        )
                )
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "PRO TUNER // ${profile.displayName.uppercase()}",
                            style = MaterialTheme.typography.headlineLarge,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Touch response, drag-headshot speed, DPI & crosshair",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ElectricCyan
                        )
                    }
                    Button(
                        onClick = onCopyConfig,
                        modifier = Modifier.testTag("copy_ff_config_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = EmberOrange,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Setup",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Setup", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Quick-Jump Filter Chips
        item {
            val sections = listOf("All Controls", "Touch & Tap/Swipe", "Free Fire 200x", "Display & Crosshair")
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sections.indices.toList()) { idx ->
                    val selected = activeSectionFilter == idx
                    FilterChip(
                        selected = selected,
                        onClick = { activeSectionFilter = idx },
                        label = {
                            Text(
                                text = sections[idx],
                                style = MaterialTheme.typography.labelLarge
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                            selectedLabelColor = ElectricCyan,
                            containerColor = CarbonCard,
                            labelColor = TextSecondary
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = CarbonBorder,
                            selectedBorderColor = ElectricCyan
                        )
                    )
                }
            }
        }

        // Pro Presets Carousel
        if (activeSectionFilter == 0 || activeSectionFilter == 2) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    TacticalSectionHeader(
                        title = "One-Tap Pro Presets",
                        subtitle = "Instant Free Fire & touch curves for every playstyle",
                        accentColor = EmberOrange
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(FreeFirePreset.entries) { preset ->
                            Surface(
                                modifier = Modifier
                                    .width(210.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onApplyPreset(preset) }
                                    .testTag("preset_${preset.name.lowercase()}"),
                                shape = RoundedCornerShape(16.dp),
                                color = CarbonCard,
                                border = BorderStroke(1.dp, EmberOrange.copy(alpha = 0.45f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Text(
                                        text = preset.badge.uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmberOrange
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = preset.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = preset.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = String.format(
                                            Locale.US,
                                            "Swipe %.2fx • Tap %.2fx • DPI %d",
                                            preset.swipeSens,
                                            preset.tapSens,
                                            preset.recommendedDpi
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ElectricCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // SECTION 1: Touch, Tap & Swipe Engine
        if (activeSectionFilter == 0 || activeSectionFilter == 1) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TacticalSectionHeader(
                        title = "Touch, Tap & Swipe Engine",
                        subtitle = "Increase or decrease drag speed, tap response & deadzones",
                        accentColor = ElectricCyan,
                        trailing = {
                            OutlinedButton(
                                onClick = {
                                    onUpdateProfile {
                                        it.copy(
                                            swipeSensitivity = 1.0f,
                                            tapSensitivity = 1.0f,
                                            touchSamplingBoost = 75,
                                            swipeAcceleration = 50,
                                            mistouchEdgeDp = 12,
                                            touchHoldDelayMs = 80
                                        )
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset touch", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    )

                    StepperSliderCard(
                        title = "Swipe & Drag Sensitivity",
                        subtitle = "Controls upward drag-headshot speed and 360° gloo flicks",
                        valueText = String.format(Locale.US, "%.2fx", profile.swipeSensitivity),
                        value = profile.swipeSensitivity,
                        valueRange = 0.50f..2.50f,
                        step = 0.05f,
                        accentColor = ElectricCyan,
                        onValueChange = { v ->
                            val rounded = (v * 20f).roundToInt() / 20f
                            onUpdateProfile { it.copy(swipeSensitivity = rounded) }
                        }
                    )

                    StepperSliderCard(
                        title = "Tap & Fire Response",
                        subtitle = "Adjusts fire button tap registration & quick-switch snap",
                        valueText = String.format(Locale.US, "%.2fx", profile.tapSensitivity),
                        value = profile.tapSensitivity,
                        valueRange = 0.50f..2.50f,
                        step = 0.05f,
                        accentColor = EmberOrange,
                        onValueChange = { v ->
                            val rounded = (v * 20f).roundToInt() / 20f
                            onUpdateProfile { it.copy(tapSensitivity = rounded) }
                        }
                    )

                    IntStepperSliderCard(
                        title = "Touch Sampling Curve",
                        subtitle = "Reduces micro-stutter on fast consecutive swipes",
                        unitSuffix = "%",
                        value = profile.touchSamplingBoost,
                        range = 0..100,
                        step = 5,
                        accentColor = TurboGreen,
                        onValueChange = { v -> onUpdateProfile { it.copy(touchSamplingBoost = v) } }
                    )

                    IntStepperSliderCard(
                        title = "Swipe Acceleration Boost",
                        subtitle = "Extra velocity multiplier during rapid flick gestures",
                        unitSuffix = "%",
                        value = profile.swipeAcceleration,
                        range = 0..100,
                        step = 5,
                        accentColor = VoltAmber,
                        onValueChange = { v -> onUpdateProfile { it.copy(swipeAcceleration = v) } }
                    )

                    IntStepperSliderCard(
                        title = "Edge Mistouch Prevention",
                        subtitle = "Ignores accidental palm touches along screen borders",
                        unitSuffix = " dp",
                        value = profile.mistouchEdgeDp,
                        range = 0..32,
                        step = 2,
                        accentColor = CyberViolet,
                        onValueChange = { v -> onUpdateProfile { it.copy(mistouchEdgeDp = v) } }
                    )

                    IntStepperSliderCard(
                        title = "Tap Hold Delay",
                        subtitle = "Lower ms = faster scope-in & crouch-gloo tap trigger",
                        unitSuffix = " ms",
                        value = profile.touchHoldDelayMs,
                        range = 40..250,
                        step = 5,
                        accentColor = ElectricCyan,
                        onValueChange = { v -> onUpdateProfile { it.copy(touchHoldDelayMs = v) } }
                    )
                }
            }
        }

        // SECTION 2: Free Fire 6-Axis Matrix (0-200) & DPI Planner
        if (activeSectionFilter == 0 || activeSectionFilter == 2) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TacticalSectionHeader(
                        title = "Free Fire 200-Scale Matrix",
                        subtitle = "Match these values inside Free Fire Settings > Sensitivity",
                        accentColor = EmberOrange
                    )

                    IntStepperSliderCard(
                        title = "General Sensitivity",
                        subtitle = "Camera movement & close-range hip-fire drag",
                        value = profile.ffGeneral,
                        range = 0..200,
                        step = 2,
                        accentColor = EmberOrange,
                        onValueChange = { v -> onUpdateProfile { it.copy(ffGeneral = v) } }
                    )
                    IntStepperSliderCard(
                        title = "Red Dot",
                        subtitle = "SMG & AR iron-sight / red-dot drag headshot",
                        value = profile.ffRedDot,
                        range = 0..200,
                        step = 2,
                        accentColor = ElectricCyan,
                        onValueChange = { v -> onUpdateProfile { it.copy(ffRedDot = v) } }
                    )
                    IntStepperSliderCard(
                        title = "2x Scope",
                        subtitle = "Mid-range AR tracking & burst headshot",
                        value = profile.ffScope2x,
                        range = 0..200,
                        step = 2,
                        accentColor = ElectricCyan,
                        onValueChange = { v -> onUpdateProfile { it.copy(ffScope2x = v) } }
                    )
                    IntStepperSliderCard(
                        title = "4x Scope",
                        subtitle = "Long-range DMR & M14 precision drag",
                        value = profile.ffScope4x,
                        range = 0..200,
                        step = 2,
                        accentColor = VoltAmber,
                        onValueChange = { v -> onUpdateProfile { it.copy(ffScope4x = v) } }
                    )
                    IntStepperSliderCard(
                        title = "Sniper Scope (AWM / M82B)",
                        subtitle = "Micro-flick aim stability while scoped in",
                        value = profile.ffSniperScope,
                        range = 0..200,
                        step = 2,
                        accentColor = TurboGreen,
                        onValueChange = { v -> onUpdateProfile { it.copy(ffSniperScope = v) } }
                    )
                    IntStepperSliderCard(
                        title = "Free Look",
                        subtitle = "360° awareness eye-button rotation speed",
                        value = profile.ffFreeLook,
                        range = 0..200,
                        step = 2,
                        accentColor = CyberViolet,
                        onValueChange = { v -> onUpdateProfile { it.copy(ffFreeLook = v) } }
                    )

                    // Fire Button Size & Live Preview
                    IntStepperSliderCard(
                        title = "Fire Button Size",
                        subtitle = "Sweet spot 42%–52% gives more upward drag room",
                        unitSuffix = "%",
                        value = profile.ffFireButtonSize,
                        range = 30..85,
                        step = 1,
                        accentColor = EmberOrange,
                        onValueChange = { v -> onUpdateProfile { it.copy(ffFireButtonSize = v) } }
                    )

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CarbonCard,
                        border = BorderStroke(1.dp, CarbonBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Fire Button Size Preview",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Current phone DPI: ${state.telemetry.currentSmallestWidthDp}dp • Target DPI: ${profile.ffRecommendedDpi}dp",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ElectricCyan
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = onOpenDpiSettings,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Default.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("System DPI / Display", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Box(
                                modifier = Modifier
                                    .size(74.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(CarbonElevated),
                                contentAlignment = Alignment.Center
                            ) {
                                val visualDp = (22 + (profile.ffFireButtonSize - 30) * 0.65f).dp
                                Box(
                                    modifier = Modifier
                                        .size(visualDp)
                                        .clip(CircleShape)
                                        .background(EmberOrange.copy(alpha = 0.28f))
                                        .border(2.dp, EmberOrange, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${profile.ffFireButtonSize}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    IntStepperSliderCard(
                        title = "Target DPI Planner",
                        subtitle = "Set in Android Developer Options > Smallest width",
                        unitSuffix = " dp",
                        value = profile.ffRecommendedDpi,
                        range = 360..960,
                        step = 10,
                        accentColor = ElectricCyan,
                        onValueChange = { v -> onUpdateProfile { it.copy(ffRecommendedDpi = v) } }
                    )
                }
            }
        }

        // SECTION 3: Display Refresh Rate, Vision Filters & Crosshair Studio
        if (activeSectionFilter == 0 || activeSectionFilter == 3) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TacticalSectionHeader(
                        title = "Display, FPS & Crosshair Studio",
                        subtitle = "Hardware refresh rate modes, vision filters & tactical reticle",
                        accentColor = TurboGreen
                    )

                    // Refresh Rate Selector
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CarbonCard,
                        border = BorderStroke(1.dp, CarbonBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Target Refresh Rate",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            Text(
                                text = "Phone supports: ${state.telemetry.supportedRefreshRates.joinToString(" / ") { "${it}Hz" }}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ElectricCyan
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            val rateOptions = (listOf(0) + state.telemetry.supportedRefreshRates + listOf(60, 90, 120, 144)).distinct().sorted()
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(rateOptions) { hz ->
                                    val selected = profile.targetRefreshRate == hz
                                    val supported = hz == 0 || hz in state.telemetry.supportedRefreshRates
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onUpdateProfile { it.copy(targetRefreshRate = hz) } },
                                        label = {
                                            Text(
                                                text = if (hz == 0) "Auto" else "${hz}Hz",
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = TurboGreen.copy(alpha = 0.2f),
                                            selectedLabelColor = TurboGreen,
                                            labelColor = if (supported) TextPrimary else TextSecondary.copy(alpha = 0.55f)
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Vision Color Filters
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CarbonCard,
                        border = BorderStroke(1.dp, CarbonBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Game Vision Color Filter",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary
                            )
                            val activeFilter = VisionFilter.fromId(profile.visionFilter)
                            Text(
                                text = activeFilter.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(VisionFilter.entries) { filter ->
                                    val selected = filter.id == profile.visionFilter
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onUpdateProfile { it.copy(visionFilter = filter.id) } },
                                        label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = ElectricCyan.copy(alpha = 0.2f),
                                            selectedLabelColor = ElectricCyan
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Brightness Lock Slider
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = CarbonCard,
                        border = BorderStroke(1.dp, CarbonBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Screen Brightness Lock", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                Text("Prevents sudden auto-dimming in clutch moments", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                            Switch(
                                checked = profile.brightnessLock,
                                onCheckedChange = { locked -> onUpdateProfile { it.copy(brightnessLock = locked) } },
                                colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = VoltAmber)
                            )
                        }
                    }
                    if (profile.brightnessLock) {
                        IntStepperSliderCard(
                            title = "Locked Brightness Level",
                            subtitle = "Applied to active gaming session window",
                            unitSuffix = "%",
                            value = profile.brightnessLevel,
                            range = 20..100,
                            step = 5,
                            accentColor = VoltAmber,
                            onValueChange = { v -> onUpdateProfile { it.copy(brightnessLevel = v) } }
                        )
                    }

                    // Tactical Crosshair Studio
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = CarbonCard,
                        border = BorderStroke(1.dp, if (profile.showCrosshair) EmberOrange.copy(alpha = 0.65f) else CarbonBorder)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Tactical AWM Crosshair Overlay", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                                    Text("Floating center reticle for quick-scope & hipfire aim", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                                Switch(
                                    checked = profile.showCrosshair,
                                    onCheckedChange = { enabled ->
                                        onUpdateProfile { it.copy(showCrosshair = enabled) }
                                        if (enabled && !state.isOverlayActive) {
                                            onToggleOverlay(true)
                                        }
                                    },
                                    colors = SwitchDefaults.colors(checkedThumbColor = ObsidianBg, checkedTrackColor = EmberOrange)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(86.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(ObsidianBg)
                                        .border(1.dp, CarbonBorder, RoundedCornerShape(14.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CrosshairPreviewCanvas(
                                        style = profile.crosshairStyle,
                                        color = Color(profile.crosshairColorHex),
                                        sizeDp = profile.crosshairSizeDp,
                                        modifier = Modifier.size(70.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("Cross", "Ring", "AWM", "Dot").forEachIndexed { idx, name ->
                                            val sel = profile.crosshairStyle == idx
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .clickable { onUpdateProfile { it.copy(crosshairStyle = idx) } },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (sel) ElectricCyan.copy(alpha = 0.2f) else CarbonElevated,
                                                border = BorderStroke(1.dp, if (sel) ElectricCyan else CarbonBorder)
                                            ) {
                                                Text(
                                                    text = name,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (sel) ElectricCyan else TextPrimary,
                                                    modifier = Modifier.padding(vertical = 8.dp),
                                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                                )
                                            }
                                        }
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        val palette = listOf(0xFF00E5FFL, 0xFFFF5A1FL, 0xFF00E676L, 0xFFFFB300L, 0xFFFF3D57L)
                                        palette.forEach { colorHex ->
                                            val sel = profile.crosshairColorHex == colorHex
                                            Box(
                                                modifier = Modifier
                                                    .size(30.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(colorHex))
                                                    .border(
                                                        width = if (sel) 3.dp else 1.dp,
                                                        color = if (sel) Color.White else CarbonBorder,
                                                        shape = CircleShape
                                                    )
                                                    .clickable {
                                                        onUpdateProfile { it.copy(crosshairColorHex = colorHex) }
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    IntStepperSliderCard(
                        title = "Crosshair Size",
                        subtitle = "Diameter of floating center reticle",
                        unitSuffix = " dp",
                        value = profile.crosshairSizeDp,
                        range = 14..40,
                        step = 2,
                        accentColor = EmberOrange,
                        onValueChange = { v -> onUpdateProfile { it.copy(crosshairSizeDp = v) } }
                    )
                }
            }
        }
    }
}
