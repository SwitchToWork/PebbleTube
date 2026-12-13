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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.ui.pebble.pebble

/**
 * A divider that rolls rather than rules.
 *
 * Material 3's expressive language replaces the straight rule with a wave where two blocks of
 * content meet. Kept shallow on purpose: at a long wavelength and 4dp of travel it reads as a
 * considered seam, where a tight wave reads as decoration.
 *
 * It rolls **once**, when it first comes into view, and then holds still. A divider that keeps
 * moving is a thing asking for attention; this one only has to say "here is where the shelf ends",
 * and it says that once.
 */
@Composable
fun PebbleWaveDivider(modifier: Modifier = Modifier) {
    val colour = pebble.hair
    // A lazy list only composes an item when it comes near the viewport, so this effect running on
    // first composition is the same moment the reader scrolls up to it.
    val settle = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        settle.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        )
    }

    Canvas(modifier = modifier.fillMaxWidth().height(WaveHeight)) {
        val amplitude = size.height / 2f
        val wavelength = WaveLength.toPx()
        // One crest of travel, easing to a stop: the wave arrives rather than loops.
        val travel = settle.value * wavelength
        val path = Path()
        path.moveTo(-wavelength + travel, amplitude)
        var x = -wavelength
        while (x < size.width) {
            path.quadraticTo(
                x + travel + wavelength / 4f,
                if (((x / (wavelength / 2f)).toInt()) % 2 == 0) 0f else size.height,
                x + travel + wavelength / 2f,
                amplitude,
            )
            x += wavelength / 2f
        }
        drawPath(path, colour, style = Stroke(width = StrokeWidth.toPx()))
    }
}

private val WaveHeight = 4.dp
private val WaveLength = 24.dp
private val StrokeWidth = 1.dp
