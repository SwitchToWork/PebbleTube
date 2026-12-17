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
    // Every scribble starts and ends flat, the way a pen enters and leaves a rule, and the mark
    // sits in the middle of it. Without the tails the shape reads as a border, not a stroke.
    val tail = width * TailFraction
    val from = tail
    val to = width - tail
    path.moveTo(0f, middle)
    path.lineTo(from, middle)

    when (variant) {
        ScribbleVariant.Wave -> {
            val step = (to - from) / 7f
            var x = from
            var up = true
            while (x < to) {
                val next = minOf(x + step, to)
                path.quadraticTo((x + next) / 2f, if (up) middle - WaveAmplitude else middle + WaveAmplitude, next, middle)
                up = !up
                x = next
            }
        }

        ScribbleVariant.Zigzag -> {
            val step = (to - from) / 16f
            var x = from
            var up = true
            while (x < to) {
                val next = minOf(x + step, to)
                path.lineTo(minOf((x + next) / 2f, to), if (up) middle - ZigAmplitude else middle + ZigAmplitude)
                path.lineTo(next, middle)
                up = !up
                x = next
            }
        }

        ScribbleVariant.Loop -> {
            path.lineTo(to, middle)
            val loopAt = from + (to - from) * 0.45f
            path.moveTo(loopAt, middle)
            path.cubicTo(
                loopAt + LoopRadius, middle - LoopRadius,
                loopAt + LoopRadius * 2f, middle - LoopRadius,
                loopAt + LoopRadius * 2f, middle,
            )
            path.cubicTo(
                loopAt + LoopRadius * 2f, middle + LoopRadius,
                loopAt, middle + LoopRadius,
                loopAt, middle,
            )
            path.moveTo(loopAt + LoopRadius * 2f, middle)
            path.lineTo(to, middle)
            path.lineTo(width, middle)
            return path
        }

        ScribbleVariant.Comb -> {
            val step = (to - from) / 40f
            var x = from
            var up = true
            while (x < to) {
                path.lineTo(minOf(x + step / 2f, to), if (up) middle - CombAmplitude else middle + CombAmplitude)
                up = !up
                x += step
            }
            path.lineTo(to, middle)
        }

        ScribbleVariant.Drift -> {
            val points = 24
            for (i in 1..points) {
                val x = from + (to - from) * i / points
                val y = middle + (sin(i * PI / 5.0) * DriftAmplitude).toFloat()
                path.lineTo(x, y)
            }
        }
    }
    path.lineTo(width, middle)
    return path
}

private val LineHeight = 34.dp
private val LineGutter = 16.dp
private val LineThickness = 3.6.dp
private const val WaveAmplitude = 11f
private const val CombAmplitude = 13f
private const val ZigAmplitude = 13f
private const val DriftAmplitude = 8f
private const val TailFraction = 0.09f
private const val LoopRadius = 13f
