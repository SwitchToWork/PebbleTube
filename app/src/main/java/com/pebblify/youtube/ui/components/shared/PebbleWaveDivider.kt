package com.pebblify.youtube.ui.components.shared

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.ui.pebble.pebble
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * The rule between things, drawn by hand rather than ruled.
 *
 * A straight hairline between two cards looks like a table row; a scribble looks drawn. There are
 * five shapes because one repeated everywhere reads as a pattern, and the point of a scribble is
 * that it does not. [ScribbleVariant.forIndex] picks one from a stable number so a list alternates
 * without flickering as it scrolls.
 */
enum class ScribbleVariant {
    Wave,
    Zigzag,
    Loop,
    Comb,
    Drift,
    ;

    companion object {
        /** Stable for a given index, so the same row draws the same shape every recomposition. */
        fun forIndex(index: Int): ScribbleVariant = entries[abs(index) % entries.size]
    }
}

@Composable
fun PebbleWaveDivider(
    modifier: Modifier = Modifier,
    variant: ScribbleVariant = ScribbleVariant.Wave,
) {
    val colour = pebble.hair
    val settle = remember { Animatable(0f) }
    LaunchedEffect(variant) {
        settle.snapTo(0f)
        settle.animateTo(1f, tween(durationMillis = 600, easing = FastOutSlowInEasing))
    }

    Canvas(modifier = modifier.fillMaxWidth().padding(horizontal = LineGutter).height(LineHeight)) {
        val middle = size.height / 2f
        val path = scribblePath(variant, size.width, middle)
        // The draw-on is a clip rather than a partial path: every variant then reveals the same way.
        clipRect(right = size.width * settle.value) {
            drawPath(
                path = path,
                color = colour,
                style =
                    androidx.compose.ui.graphics.drawscope.Stroke(
                        width = LineThickness.toPx(),
                        cap = StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round,
                    ),
            )
        }
    }
}

private fun scribblePath(variant: ScribbleVariant, width: Float, middle: Float): Path {
    val path = Path()
    path.moveTo(0f, middle)
    when (variant) {
        ScribbleVariant.Wave -> {
            val step = width / 18f
            var x = 0f
            var up = true
            while (x < width) {
                val next = minOf(x + step, width)
                path.quadraticTo((x + next) / 2f, if (up) middle - WaveAmplitude else middle + WaveAmplitude, next, middle)
                up = !up
                x = next
            }
        }

        ScribbleVariant.Zigzag -> {
            val step = width / 24f
            var x = 0f
            var up = true
            while (x < width) {
                val next = minOf(x + step, width)
                path.lineTo((x + next) / 2f, if (up) middle - ZigAmplitude else middle + ZigAmplitude)
                path.lineTo(next, middle)
                up = !up
                x = next
            }
        }

        ScribbleVariant.Loop -> {
            val step = width / 12f
            var x = 0f
            while (x < width) {
                val next = minOf(x + step, width)
                path.quadraticTo((x + next) / 2f, middle - WaveAmplitude, next, middle)
                x = next
            }
            // One loop, the way a pen doubles back, so this variant is not a plain wave.
            val loopAt = width * 0.42f
            path.addOval(
                androidx.compose.ui.geometry.Rect(
                    left = loopAt,
                    top = middle - LoopRadius,
                    right = loopAt + LoopRadius * 2f,
                    bottom = middle + LoopRadius,
                ),
            )
        }

        ScribbleVariant.Comb -> {
            val step = width / 60f
            var x = 0f
            var up = true
            while (x < width) {
                path.quadraticTo(
                    x + step / 2f,
                    if (up) middle - CombAmplitude else middle + CombAmplitude,
                    x + step,
                    middle,
                )
                up = !up
                x += step
            }
        }

        ScribbleVariant.Drift -> {
            val points = 40
            for (i in 1..points) {
                val x = width * i / points
                val y = middle + (sin(i * PI / 9.0) * DriftAmplitude).toFloat()
                path.lineTo(x, y)
            }
        }
    }
    return path
}

private val LineHeight = 22.dp
private val LineGutter = 16.dp
private val LineThickness = 3.2.dp
private const val WaveAmplitude = 7f
private const val CombAmplitude = 8f
private const val ZigAmplitude = 8f
private const val DriftAmplitude = 5f
private const val LoopRadius = 6.5f
