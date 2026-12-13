package com.pebblify.youtube.ui.components.shared

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.ui.pebble.pebble

/**
 * A divider drawn like the setup progress: one fat segment, the rest flat, all with round ends.
 *
 * It rolls in once, when it first comes into view, and then holds still — a divider that keeps
 * moving is a thing asking for attention, and this one only has to say where the shelf ends.
 */
@Composable
fun PebbleWaveDivider(modifier: Modifier = Modifier) {
    val colour = pebble.hair
    // A lazy list composes an item as it nears the viewport, so this running on first composition
    // is the same moment the reader scrolls up to it.
    val settle = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        settle.animateTo(1f, tween(durationMillis = 600, easing = FastOutSlowInEasing))
    }

    Canvas(modifier = modifier.fillMaxWidth().height(TrackHeight)) {
        val gap = Gap.toPx()
        val fatWidth = FatSegment.toPx()
        val segments = SegmentCount
        val thinWidth = ((size.width - fatWidth - gap * (segments - 1)) / (segments - 1)).coerceAtLeast(0f)
        val middle = size.height / 2f
        // Each segment draws on as the wave of the animation reaches it, left to right.
        var x = 0f
        repeat(segments) { index ->
            val width = if (index == 0) fatWidth else thinWidth
            val progress = ((settle.value * segments) - index).coerceIn(0f, 1f)
            if (progress > 0f) {
                drawLine(
                    color = colour,
                    start = Offset(x, middle),
                    end = Offset(x + width * progress, middle),
                    strokeWidth = (if (index == 0) FatThickness else ThinThickness).toPx(),
                    cap = StrokeCap.Round,
                )
            }
            x += width + gap
        }
    }
}

private val TrackHeight = 8.dp
private val FatSegment = 88.dp
private val FatThickness = 6.dp
private val ThinThickness = 2.dp
private val Gap = 10.dp
private const val SegmentCount = 5
