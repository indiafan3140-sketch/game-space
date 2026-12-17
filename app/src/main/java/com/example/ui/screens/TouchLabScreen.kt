package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.GameProfile
import com.example.ui.GameSpaceUiState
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
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun TouchLabScreen(
    state: GameSpaceUiState,
    onUpdateProfile: ((GameProfile) -> GameProfile) -> Unit,
    onMeasurePing: () -> Unit
) {
    val profile = state.activeProfile
    val trailPoints = remember { mutableStateListOf<Offset>() }
    val tapTimestamps = remember { mutableStateListOf<Long>() }
    var scaledCursor by remember { mutableStateOf<Offset?>(null) }
    var lastRawTouch by remember { mutableStateOf<Offset?>(null) }
    var activeFingerCount by remember { mutableIntStateOf(0) }
    var swipeVelocityPxSec by remember { mutableFloatStateOf(0f) }
    var dragAngleDeg by remember { mutableIntStateOf(90) }
    var currentCps by remember { mutableFloatStateOf(0f) }
    var edgeBlockedCount by remember { mutableIntStateOf(0) }
    var lastMoveTimeMs by remember { mutableStateOf(0L) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            TacticalSectionHeader(
                title = "Touch & Swipe Calibration Lab",
                subtitle = "Test drag-headshot angle, tap speed (CPS) & live sensitivity feel",
                accentColor = ElectricCyan,
                trailing = {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CarbonCard,
                        border = BorderStroke(1.dp, CarbonBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                trailPoints.clear()
                                tapTimestamps.clear()
                                scaledCursor = null
                                swipeVelocityPxSec = 0f
                                currentCps = 0f
                                edgeBlockedCount = 0
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Clear pad", tint = ElectricCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Clear", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
                        }
                    }
                }
            )
        }

        // Quick inline Tap & Swipe sensitivity adjusters right above the test pad
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                InlineSencyPill(
                    label = "Swipe Sency",
                    valueText = String.format(Locale.US, "%.2fx", profile.swipeSensitivity),
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f),
                    onMinus = {
                        val next = (profile.swipeSensitivity - 0.10f).coerceIn(0.50f, 2.50f)
                        onUpdateProfile { it.copy(swipeSensitivity = next) }
                    },
                    onPlus = {
                        val next = (profile.swipeSensitivity + 0.10f).coerceIn(0.50f, 2.50f)
                        onUpdateProfile { it.copy(swipeSensitivity = next) }
                    }
                )
                InlineSencyPill(
                    label = "Tap Sency",
                    valueText = String.format(Locale.US, "%.2fx", profile.tapSensitivity),
                    accent = EmberOrange,
                    modifier = Modifier.weight(1f),
                    onMinus = {
                        val next = (profile.tapSensitivity - 0.10f).coerceIn(0.50f, 2.50f)
                        onUpdateProfile { it.copy(tapSensitivity = next) }
                    },
                    onPlus = {
                        val next = (profile.tapSensitivity + 0.10f).coerceIn(0.50f, 2.50f)
                        onUpdateProfile { it.copy(tapSensitivity = next) }
                    }
                )
            }
        }

        // Interactive Multi-Touch & Drag-Headshot Canvas
        item {
            val edgeDp = profile.mistouchEdgeDp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(290.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(CarbonCard)
                    .border(1.5.dp, ElectricCyan.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                    .testTag("touch_calibration_pad")
                    .pointerInput(profile.swipeSensitivity, profile.tapSensitivity, edgeDp) {
                        val edgePx = edgeDp.dp.toPx()
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val now = System.currentTimeMillis()
                                val activeChanges = event.changes.filter { it.pressed }
                                activeFingerCount = activeChanges.size

                                val primary = event.changes.firstOrNull()
                                if (primary != null) {
                                    val pos = primary.position
                                    val inEdgeZone = pos.x < edgePx || pos.x > (size.width - edgePx)

                                    when (event.type) {
                                        PointerEventType.Press -> {
                                            if (inEdgeZone && edgeDp > 0) {
                                                edgeBlockedCount++
                                            } else {
                                                tapTimestamps.add(now)
                                                tapTimestamps.removeAll { now - it > 1000L }
                                                currentCps = tapTimestamps.size * profile.tapSensitivity
                                                trailPoints.clear()
                                                trailPoints.add(pos)
                                                lastRawTouch = pos
                                                scaledCursor = pos
                                                lastMoveTimeMs = now
                                            }
                                            primary.consume()
                                        }
                                        PointerEventType.Move -> {
                                            if (!inEdgeZone || edgeDp == 0) {
                                                val prev = lastRawTouch ?: pos
                                                val dx = pos.x - prev.x
                                                val dy = pos.y - prev.y
                                                val dist = hypot(dx, dy)
                                                val dt = (now - lastMoveTimeMs).coerceAtLeast(8L)
                                                if (dist > 1f) {
                                                    val rawVel = (dist / dt) * 1000f
                                                    swipeVelocityPxSec = rawVel * profile.swipeSensitivity
                                                    val angle = Math.toDegrees(atan2((-dy).toDouble(), dx.toDouble())).roundToInt()
                                                    dragAngleDeg = angle
                                                }
                                                val currentScaled = scaledCursor ?: pos
                                                val nextScaled = Offset(
                                                    x = (currentScaled.x + dx * profile.swipeSensitivity).coerceIn(0f, size.width.toFloat()),
                                                    y = (currentScaled.y + dy * profile.swipeSensitivity).coerceIn(0f, size.height.toFloat())
                                                )
                                                scaledCursor = nextScaled
                                                lastRawTouch = pos
                                                lastMoveTimeMs = now
                                                trailPoints.add(nextScaled)
                                                if (trailPoints.size > 48) {
                                                    trailPoints.removeAt(0)
                                                }
                                            }
                                            primary.consume()
                                        }
                                        PointerEventType.Release -> {
                                            activeFingerCount = activeChanges.size
                                        }
                                    }
                                }
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Grid lines
                    val step = 36.dp.toPx()
                    var x = step
                    while (x < size.width) {
                        drawLine(CarbonBorder.copy(alpha = 0.45f), Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
                        x += step
                    }
                    var y = step
                    while (y < size.height) {
                        drawLine(CarbonBorder.copy(alpha = 0.45f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
                        y += step
                    }

                    // Mistouch Edge Zones
                    if (edgeDp > 0) {
                        val edgePx = edgeDp.dp.toPx()
                        drawRect(
                            color = EmberOrange.copy(alpha = 0.16f),
                            topLeft = Offset.Zero,
                            size = Size(edgePx, size.height)
                        )
                        drawRect(
                            color = EmberOrange.copy(alpha = 0.16f),
                            topLeft = Offset(size.width - edgePx, 0f),
                            size = Size(edgePx, size.height)
                        )
                    }

                    // Scaled swipe trail
                    if (trailPoints.size >= 2) {
                        val path = Path().apply {
                            moveTo(trailPoints.first().x, trailPoints.first().y)
                            for (i in 1 until trailPoints.size) {
                                lineTo(trailPoints[i].x, trailPoints[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            brush = Brush.linearGradient(listOf(EmberOrange, ElectricCyan)),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }

                    // Scaled Aim Reticle Cursor
                    scaledCursor?.let { cursor ->
                        drawCircle(
                            color = ElectricCyan.copy(alpha = 0.25f),
                            radius = 22.dp.toPx(),
                            center = cursor
                        )
                        drawCircle(
                            color = ElectricCyan,
                            radius = 12.dp.toPx(),
                            center = cursor,
                            style = Stroke(width = 2.dp.toPx())
                        )
                        drawCircle(
                            color = EmberOrange,
                            radius = 4.dp.toPx(),
                            center = cursor
                        )
                    }
                }

                if (trailPoints.isEmpty()) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.TouchApp,
                            contentDescription = "Swipe or tap here",
                            tint = ElectricCyan.copy(alpha = 0.7f),
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "SWIPE UP TO TEST DRAG HEADSHOT",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Text(
                            text = "Orange side bars show active ${edgeDp}dp Mistouch Guard",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        // Live Lab Readouts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LabStatCard(
                    label = "SWIPE VELOCITY",
                    value = "${swipeVelocityPxSec.roundToInt()} px/s",
                    accent = ElectricCyan,
                    modifier = Modifier.weight(1f)
                )
                LabStatCard(
                    label = "TAP SPEED",
                    value = String.format(Locale.US, "%.1f CPS", currentCps),
                    accent = EmberOrange,
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LabStatCard(
                    label = "DRAG ANGLE",
                    value = "${dragAngleDeg}° ${if (dragAngleDeg in 65..115) "(Headshot!)" else ""}",
                    accent = TurboGreen,
                    modifier = Modifier.weight(1f)
                )
                LabStatCard(
                    label = "FINGERS / EDGE",
                    value = "$activeFingerCount touch • $edgeBlockedCount blocked",
                    accent = VoltAmber,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Network Ping & Jitter Analyzer
        item {
            TacticalSectionHeader(
                title = "Network Latency & Ping Guard",
                subtitle = "${state.telemetry.networkType} • Live packet round-trip monitor",
                accentColor = TurboGreen
            )
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = CarbonCard,
                border = BorderStroke(1.dp, CarbonBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val pings = state.telemetry.pingHistory
                    val avgPing = if (pings.isNotEmpty()) pings.average().roundToInt() else null
                    val jitter = if (pings.size >= 2) {
                        pings.zipWithNext { a, b -> abs(a - b) }.average().roundToInt()
                    } else 0

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = state.telemetry.pingMs?.let { "${it} ms" } ?: "-- ms",
                                style = MaterialTheme.typography.displayLarge,
                                color = when {
                                    (state.telemetry.pingMs ?: 999) < 55 -> TurboGreen
                                    (state.telemetry.pingMs ?: 999) < 110 -> VoltAmber
                                    else -> EmberOrange
                                }
                            )
                            Text(
                                text = "Avg ${avgPing ?: "--"}ms • Jitter ${jitter}ms",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary
                            )
                        }
                        Button(
                            onClick = onMeasurePing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TurboGreen.copy(alpha = 0.2f),
                                contentColor = TurboGreen
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Default.NetworkCheck, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ping Now", style = MaterialTheme.typography.labelLarge)
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Sparkline
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CarbonElevated)
                    ) {
                        if (pings.size >= 2) {
                            val maxPing = (pings.maxOrNull() ?: 100).coerceAtLeast(60).toFloat()
                            val dx = size.width / (pings.size - 1).coerceAtLeast(1)
                            val path = Path()
                            pings.forEachIndexed { idx, p ->
                                val xPos = idx * dx
                                val yPos = size.height - ((p / maxPing) * (size.height - 16.dp.toPx())) - 8.dp.toPx()
                                if (idx == 0) path.moveTo(xPos, yPos) else path.lineTo(xPos, yPos)
                            }
                            drawPath(
                                path = path,
                                color = TurboGreen,
                                style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineSencyPill(
    label: String,
    valueText: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onMinus: () -> Unit,
    onPlus: () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CarbonCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onMinus) {
                    Icon(Icons.Default.Remove, contentDescription = "Decrease $label", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onPlus) {
                    Icon(Icons.Default.Add, contentDescription = "Increase $label", tint = TextPrimary, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun LabStatCard(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = CarbonCard,
        border = BorderStroke(1.dp, CarbonBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}
