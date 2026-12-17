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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.unit.dp
import com.pebblify.youtube.ui.pebble.pebble
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * The rule between things, drawn by hand rather than ruled.
 *
 * Five shapes, because one repeated everywhere reads as a pattern and the point of a scribble is
 * that it does not. Every one enters and leaves flat, the way a pen reaches a rule before it
 * starts: without the tails the mark looks like a border.
 */
enum class ScribbleVariant {
    /** A coil: tall turns packed close, the way a pen scribbles a spring. */
    Spring,

    /** The same coil, tighter and shorter, so it reads as a comb. */
    Comb,

    /** A slow hand, a few wide turns. */
    Wave,

    /** A straight rule the pen looped once on its way across. */
    Loop,

    /** A rule that stepped up and carried on. */
    Step,
    ;

    companion object {
        /** Stable for a given index, so the same row draws the same shape every recomposition. */
        fun forIndex(index: Int): ScribbleVariant = entries[abs(index) % entries.size]
    }
}

@Composable
fun PebbleWaveDivider(
    modifier: Modifier = Modifier,
    variant: ScribbleVariant = ScribbleVariant.Spring,
) {
    val colour = pebble.hair
    val settle = remember { Animatable(0f) }
    LaunchedEffect(variant) {
        settle.snapTo(0f)
        settle.animateTo(1f, tween(durationMillis = 600, easing = FastOutSlowInEasing))
    }

    Canvas(modifier = modifier.fillMaxWidth().padding(horizontal = LineGutter).height(LineHeight)) {
        val middle = size.height / 2f
        val path = scribblePath(variant, size.width, middle, size.height)
        // The draw-on is a clip rather than a partial path, so every shape reveals the same way.
        clipRect(right = size.width * settle.value) {
            drawPath(
                path = path,
                color = colour,
                style = Stroke(width = LineThickness.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
    }
}

private fun scribblePath(variant: ScribbleVariant, width: Float, middle: Float, height: Float): Path {
    val path = Path()
    val tail = width * TailFraction
    val from = tail
    val to = width - tail
    val tall = height * 0.38f
    val short = height * 0.26f

    path.moveTo(0f, middle)
    path.lineTo(from, middle)

    when (variant) {
        ScribbleVariant.Spring -> coil(path, from, to, middle, cycles = 8, amplitude = tall)
        ScribbleVariant.Comb -> coil(path, from, to, middle, cycles = 26, amplitude = tall)
        ScribbleVariant.Wave -> coil(path, from, to, middle, cycles = 3, amplitude = short, smooth = true)

        ScribbleVariant.Loop -> {
            // Straight across, with one cursive loop lifted above the line.
            path.lineTo(to, middle)
            val at = from + (to - from) * 0.42f
            val r = height * 0.3f
            path.moveTo(at, middle)
            path.cubicTo(at + r * 0.4f, middle - r * 1.7f, at + r * 2.1f, middle - r * 1.5f, at + r * 1.6f, middle - r * 0.15f)
            path.cubicTo(at + r * 1.2f, middle + r * 0.75f, at + r * 0.2f, middle + r * 0.4f, at, middle)
            path.moveTo(at + r * 1.6f, middle)
            path.lineTo(width, middle)
            return path
        }

        ScribbleVariant.Step -> {
            // Two small rises near the left, then straight: a pen that caught on the paper.
            val stepAt = from + (to - from) * 0.12f
            val lift = height * 0.16f
            path.lineTo(stepAt, middle)
            path.lineTo(stepAt + width * 0.006f, middle - lift)
            path.lineTo(stepAt + width * 0.024f, middle - lift)
            path.lineTo(stepAt + width * 0.03f, middle)
            path.lineTo(to, middle)
        }
    }

    path.lineTo(width, middle)
    return path
}

/**
 * A pen going up and down as it crosses: the turns are wide at the top of the stroke and the pen
 * never stops, which is what separates a scribble from a sawtooth.
 */
private fun coil(
    path: Path,
    from: Float,
    to: Float,
    middle: Float,
    cycles: Int,
    amplitude: Float,
    smooth: Boolean = false,
) {
    val span = to - from
    val turns = cycles * 2
    val dx = span / turns
    for (i in 1..turns) {
        val x = from + dx * i
        val peak = if (i % 2 == 1) middle - amplitude else middle + amplitude
        if (smooth) {
            path.quadraticTo(x - dx / 2f, peak, x, middle)
        } else {
            // Up and back down within one turn: the near-vertical sides of a coil.
            path.quadraticTo(x - dx * 0.42f, peak, x, middle)
        }
    }
    path.lineTo(to, middle)
}

private val LineHeight = 34.dp
private val LineGutter = 16.dp
private val LineThickness = 3.6.dp
private const val TailFraction = 0.07f
