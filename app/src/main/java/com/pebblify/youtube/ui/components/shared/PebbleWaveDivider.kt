package com.pebblify.youtube.ui.components.shared

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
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
 * considered seam, where a tight wave reads as decoration. Drawn in a Canvas so it stretches to
 * any width without the crests thinning out.
 */
@Composable
fun PebbleWaveDivider(modifier: Modifier = Modifier) {
    val colour = pebble.hair
    Canvas(modifier = modifier.fillMaxWidth().height(WaveHeight)) {
        val amplitude = size.height / 2f
        val wavelength = WaveLength.toPx()
        val path = Path()
        path.moveTo(0f, amplitude)
        var x = 0f
        // Half a wavelength per segment: a quadratic through each crest and trough keeps the curve
        // smooth without sampling it point by point.
        while (x < size.width) {
            path.quadraticTo(
                x + wavelength / 4f,
                if (((x / (wavelength / 2f)).toInt()) % 2 == 0) 0f else size.height,
                x + wavelength / 2f,
                amplitude,
            )
            x += wavelength / 2f
        }
        drawPath(path, colour, style = Stroke(width = StrokeWidth.toPx()))
    }
}

private val WaveHeight = 4.dp
private val WaveLength = 56.dp
private val StrokeWidth = 1.dp
