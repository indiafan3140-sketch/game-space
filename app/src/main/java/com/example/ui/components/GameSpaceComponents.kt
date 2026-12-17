package com.example.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.drawable.Drawable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CarbonBorder
import com.example.ui.theme.CarbonCard
import com.example.ui.theme.CarbonElevated
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun TacticalSectionHeader(
    title: String,
    subtitle: String? = null,
    accentColor: Color = ElectricCyan,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun TelemetryRingGauge(
    progress: Float,
    centerPrimary: String,
    centerSecondary: String,
    accentColor: Color = ElectricCyan,
    secondaryAccent: Color = EmberOrange,
    size: Dp = 128.dp
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = 220f),
        label = "gauge_progress"
    )
    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val strokePx = 11.dp.toPx()
            val inset = strokePx / 2f
            val arcSize = Size(this.size.width - strokePx, this.size.height - strokePx)
            val topLeft = Offset(inset, inset)

            // Track arc (260 degrees)
            drawArc(
                color = CarbonElevated,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )

            // Active gradient arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(accentColor, secondaryAccent, accentColor)
                ),
                startAngle = 140f,
                sweepAngle = 260f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerPrimary,
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary
            )
            Text(
                text = centerSecondary,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
        }
    }
}

@Composable
fun StepperSliderCard(
    title: String,
    subtitle: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    step: Float,
    accentColor: Color = ElectricCyan,
    onValueChange: (Float) -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = CarbonCard,
        border = BorderStroke(1.dp, CarbonBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = accentColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = valueText,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        val next = (value - step).coerceIn(valueRange.start, valueRange.endInclusive)
                        onValueChange(next)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Decrease $title",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Slider(
                    value = value.coerceIn(valueRange.start, valueRange.endInclusive),
                    onValueChange = onValueChange,
                    valueRange = valueRange,
                    modifier = Modifier.weight(1f),
                    colors = SliderDefaults.colors(
                        thumbColor = accentColor,
                        activeTrackColor = accentColor,
                        inactiveTrackColor = CarbonElevated
                    )
                )
                IconButton(
                    onClick = {
                        val next = (value + step).coerceIn(valueRange.start, valueRange.endInclusive)
                        onValueChange(next)
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Increase $title",
                        tint = TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun IntStepperSliderCard(
    title: String,
    subtitle: String,
    unitSuffix: String = "",
    value: Int,
    range: IntRange,
    step: Int = 1,
    accentColor: Color = ElectricCyan,
    onValueChange: (Int) -> Unit
) {
    StepperSliderCard(
        title = title,
        subtitle = subtitle,
        valueText = "$value$unitSuffix",
        value = value.toFloat(),
        valueRange = range.first.toFloat()..range.last.toFloat(),
        step = step.toFloat(),
        accentColor = accentColor,
        onValueChange = { onValueChange(it.roundToInt().coerceIn(range.first, range.last)) }
    )
}

@Composable
fun CrosshairPreviewCanvas(
    style: Int,
    color: Color,
    sizeDp: Int,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = (sizeDp.dp.toPx() / 2f).coerceAtMost(size.minDimension * 0.42f)
        val gap = r * 0.34f
        val strokeWidth = 2.5.dp.toPx()

        when (style % 4) {
            0 -> {
                drawCircle(color = color, radius = 3.dp.toPx(), center = Offset(cx, cy))
                drawLine(color, Offset(cx - r, cy), Offset(cx - gap, cy), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(cx + gap, cy), Offset(cx + r, cy), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(cx, cy - r), Offset(cx, cy - gap), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(cx, cy + gap), Offset(cx, cy + r), strokeWidth = strokeWidth, cap = StrokeCap.Round)
            }
            1 -> {
                drawCircle(color = color, radius = 3.5.dp.toPx(), center = Offset(cx, cy))
                drawCircle(
                    color = color,
                    radius = r * 0.85f,
                    center = Offset(cx, cy),
                    style = Stroke(width = strokeWidth)
                )
            }
            2 -> {
                drawCircle(color = color, radius = 2.5.dp.toPx(), center = Offset(cx, cy))
                drawLine(color, Offset(cx, cy - r), Offset(cx + r, cy), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(cx + r, cy), Offset(cx, cy + r), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(cx, cy + r), Offset(cx - r, cy), strokeWidth = strokeWidth, cap = StrokeCap.Round)
                drawLine(color, Offset(cx - r, cy), Offset(cx, cy - r), strokeWidth = strokeWidth, cap = StrokeCap.Round)
            }
            else -> {
                drawCircle(color = color, radius = 5.dp.toPx(), center = Offset(cx, cy))
            }
        }
    }
}

@Composable
fun AppDrawableIcon(
    drawable: Drawable?,
    contentDescription: String,
    modifier: Modifier = Modifier,
    fallbackTint: Color = ElectricCyan
) {
    val bitmap = remember(drawable) {
        drawable?.let { d ->
            try {
                val w = d.intrinsicWidth.takeIf { it > 0 } ?: 96
                val h = d.intrinsicHeight.takeIf { it > 0 } ?: 96
                val bmp = Bitmap.createBitmap(w.coerceAtMost(192), h.coerceAtMost(192), Bitmap.Config.ARGB_8888)
                val canvas = AndroidCanvas(bmp)
                d.setBounds(0, 0, canvas.width, canvas.height)
                d.draw(canvas)
                bmp.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        }
    }
    if (bitmap != null) {
        Image(
            bitmap = bitmap,
            contentDescription = contentDescription,
            modifier = modifier.clip(RoundedCornerShape(12.dp))
        )
    } else {
        Box(
            modifier = modifier
                .clip(RoundedCornerShape(12.dp))
                .background(CarbonElevated)
                .border(1.dp, CarbonBorder, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.SportsEsports,
                contentDescription = contentDescription,
                tint = fallbackTint,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
