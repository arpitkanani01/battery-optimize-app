package com.example.batterycoach.ui.components

import android.graphics.drawable.Drawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.example.batterycoach.domain.BatterySample
import com.example.batterycoach.ui.theme.Kiln
import com.example.batterycoach.ui.theme.KilnType

/** Rounded surface card. Light: 1 dp line border. Dark: filled. */
@Composable
fun KilnCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val k = Kiln.colors
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(k.surface)
            .let { if (!k.isDark) it.border(1.dp, k.line, shape) else it }
            .let { if (onClick != null) it.clickable(onClick = onClick) else it }
            .padding(18.dp),
        content = { content() },
    )
}

@Composable
fun SectionTitle(text: String, caption: String? = null) {
    val k = Kiln.colors
    Column {
        Text(text, style = KilnType.Section, color = k.ink)
        if (caption != null) Text(caption, style = KilnType.Caption, color = k.inkMuted)
    }
}

/** Two-option pill: the selected segment is filled with ink. */
@Composable
fun <T> Segmented(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
) {
    val k = Kiln.colors
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(k.surfaceHigh)
            .padding(3.dp),
    ) {
        options.forEach { (value, label) ->
            val isSelected = value == selected
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (isSelected) k.ink else Color.Transparent)
                    .clickable { onSelect(value) }
                    .padding(horizontal = 12.dp, vertical = 6.dp),
            ) {
                Text(
                    label,
                    style = KilnType.Caption,
                    color = if (isSelected) k.paper else k.inkMuted,
                )
            }
        }
    }
}

/** Small pill with a reason, e.g. "Used 3h · opened 1×". Colour comes from the flag severity. */
@Composable
fun FlagChip(text: String, color: Color) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(color.copy(alpha = 0.14f))
            .padding(horizontal = 8.dp, vertical = 2.dp),
    ) {
        Text(text, style = KilnType.Caption, color = color, maxLines = 1,
            overflow = TextOverflow.Ellipsis)
    }
}

/** App icon from the package manager, with a neutral placeholder if none exists. */
@Composable
fun AppIcon(drawable: Drawable?, modifier: Modifier = Modifier) {
    val k = Kiln.colors
    val shape = RoundedCornerShape(12.dp)
    if (drawable != null) {
        Image(
            bitmap = drawable.toBitmap(96, 96).asImageBitmap(),
            contentDescription = null,
            modifier = modifier.size(40.dp).clip(shape),
        )
    } else {
        Box(modifier = modifier.size(40.dp).clip(shape).background(k.surfaceHigh))
    }
}

/**
 * Ten-tick battery bar (design section 5). Ticks fill from the left; the colour follows
 * the level: moss normally, ochre below 30 %, ember below 15 %.
 */
@Composable
fun BatteryTicks(level: Int, modifier: Modifier = Modifier) {
    val k = Kiln.colors
    val color = when {
        level < 15 -> k.ember
        level < 30 -> k.ochre
        else -> k.moss
    }
    val filled = (level.coerceIn(0, 100) + 9) / 10
    Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(10) { i ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(if (i < filled) color else k.surfaceHigh),
            )
        }
    }
}

/**
 * Line chart of battery level over time. The x axis spans [from]..[to]; each sample is
 * placed by timestamp, so gaps show as gaps. Charging segments are drawn in moss.
 */
@Composable
fun DrainChart(
    samples: List<BatterySample>,
    from: Long,
    to: Long,
    modifier: Modifier = Modifier,
) {
    val k = Kiln.colors
    Canvas(modifier = modifier.fillMaxWidth().height(200.dp)) {
        val w = size.width
        val h = size.height
        val span = (to - from).coerceAtLeast(1L).toFloat()

        // Gridlines at 25 / 50 / 75 %.
        listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
            val y = h * (1f - frac)
            drawLine(
                color = k.inkMuted.copy(alpha = 0.35f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                    floatArrayOf(4.dp.toPx(), 6.dp.toPx())),
            )
        }

        if (samples.size < 2) return@Canvas

        val ordered = samples.sortedBy { it.timestamp }
        fun xOf(t: Long) = ((t - from) / span).coerceIn(0f, 1f) * w
        fun yOf(level: Int) = h * (1f - level.coerceIn(0, 100) / 100f)

        // Filled area under the whole line, then the stroke.
        val area = Path()
        val line = Path()
        ordered.forEachIndexed { i, s ->
            val x = xOf(s.timestamp)
            val y = yOf(s.level)
            if (i == 0) {
                area.moveTo(x, h); area.lineTo(x, y); line.moveTo(x, y)
            } else {
                area.lineTo(x, y); line.lineTo(x, y)
            }
        }
        area.lineTo(xOf(ordered.last().timestamp), h)
        area.close()
        drawPath(area, Brush.verticalGradient(
            listOf(k.ember.copy(alpha = 0.14f), k.ember.copy(alpha = 0f))))
        drawPath(line, k.ember, style = Stroke(width = 2.dp.toPx()))

        // Charging stretches in moss, drawn over the line.
        ordered.zipWithNext().forEach { (a, b) ->
            if (a.charging && b.charging) {
                drawChargingSegment(a, b, ::xOf, ::yOf, k.moss)
            }
        }
    }
}

private fun DrawScope.drawChargingSegment(
    a: BatterySample,
    b: BatterySample,
    xOf: (Long) -> Float,
    yOf: (Int) -> Float,
    color: Color,
) {
    drawLine(
        color = color,
        start = Offset(xOf(a.timestamp), yOf(a.level)),
        end = Offset(xOf(b.timestamp), yOf(b.level)),
        strokeWidth = 3.dp.toPx(),
    )
}

/** Status dot used in the checklist: moss = OK, ochre = fix suggested. */
@Composable
fun StatusDot(ok: Boolean) {
    val k = Kiln.colors
    Box(
        modifier = Modifier.size(10.dp).clip(CircleShape)
            .background(if (ok) k.moss else k.ochre),
    )
}

@Composable
fun OutlineButton(text: String, onClick: () -> Unit) {
    val k = Kiln.colors
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, k.line, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        Text(text, style = KilnType.Body.copy(fontSize = 14.sp), color = k.ink)
    }
}

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val k = Kiln.colors
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(k.ink)
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
    ) {
        Text(text, style = KilnType.Body.copy(fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold),
            color = k.paper)
    }
}

