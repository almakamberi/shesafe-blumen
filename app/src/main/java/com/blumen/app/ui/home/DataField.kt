package com.blumen.app.ui.home

import android.provider.Settings
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.blumen.app.ui.theme.BlumenColors
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * The signature move: the nearby helper network drawn as a field of hairline bars.
 * Bar density follows the helper count; the field drifts slowly (one pass per minute)
 * and never flashes. Under the system "Remove animations" setting it holds still.
 *
 * Purely decorative: the count and readout beside it carry the meaning in text, so the
 * Canvas has no semantics of its own (the parent supplies the content description).
 */
@Composable
fun DataField(
    helpers: Int,
    active: Boolean,
    modifier: Modifier = Modifier,
    /** Size (px) of the figure in the top-left corner; bars fade in below it instead of being cut. */
    clearance: IntSize = IntSize.Zero,
) {
    val bars = remember(helpers) { barsFor(helpers) }
    val phase = rememberDriftPhase()

    Box(modifier) {
        Canvas(Modifier.matchParentSize()) {
            // Bluetooth off: nothing to draw; the field's bottom rule is its baseline.
            if (!active) return@Canvas
            // Liveness follows the count: with no helpers the whole field, sine included, dims.
            val dim = if (helpers == 0) 0.22f else 1f
            drawBars(bars, phase.value, dim, clearance)
            drawSine(phase.value, dim, clearance)
        }
    }
}

private class Bar(val x: Float, val width: Float, val alpha: Float)

/** Deterministic bars so the field is stable for a given count (no random reshuffle on recomposition). */
private fun barsFor(helpers: Int): List<Bar> {
    // 0 helpers still shows a faint, sparse field: the network exists, just not near her.
    val count = (24 + helpers * 4).coerceAtMost(160)
    val rnd = Random(seed = 0x6B6C)
    return List(count) {
        Bar(
            x = rnd.nextFloat(),
            width = listOf(1f, 1f, 1f, 2f, 3f)[rnd.nextInt(5)],
            alpha = 0.55f + rnd.nextFloat() * 0.45f,
        )
    }
}

@Composable
private fun rememberDriftPhase(): State<Float> {
    val context = LocalContext.current
    val animationsOff = remember {
        Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    if (animationsOff) return remember { mutableFloatStateOf(0.25f) }
    val transition = rememberInfiniteTransition(label = "drift")
    return transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(60_000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )
}

/** Vertical fade so the bars read as a band, not a box. */
private fun fade(height: Float) = Brush.verticalGradient(
    0f to Color.Transparent,
    0.28f to Color.White,
    0.72f to Color.White,
    1f to Color.Transparent,
    startY = 0f,
    endY = height,
)

private fun DrawScope.drawBars(bars: List<Bar>, phase: Float, dim: Float, clearance: IntSize) {
    val brush = fade(size.height)
    val px = 1.dp.toPx()
    // Under the figure, bars start lower and fade in over 32 dp: no hard tops, no opaque box.
    val clearTop = clearance.height.toFloat().coerceAtMost(size.height * 0.85f)
    val clearBrush = Brush.verticalGradient(
        0f to Color.Transparent,
        0.18f to Color.White,
        0.72f to Color.White,
        1f to Color.Transparent,
        startY = clearTop,
        endY = size.height,
    )
    for (bar in bars) {
        val x = ((bar.x + phase) % 1f) * size.width
        val underFigure = x < clearance.width
        drawRect(
            brush = if (underFigure) clearBrush else brush,
            topLeft = Offset(x, if (underFigure) clearTop else 0f),
            size = Size(bar.width * px, if (underFigure) size.height - clearTop else size.height),
            alpha = bar.alpha * dim,
        )
    }
}

private fun DrawScope.drawSine(phase: Float, dim: Float, clearance: IntSize) {
    val path = Path()
    val amp = size.height * 0.12f
    // Keep the wave below the figure when large text makes the figure tall.
    val mid = maxOf(size.height * 0.6f, clearance.height + amp + 8.dp.toPx())
        .coerceAtMost(size.height - amp - 2.dp.toPx())
    val steps = 64
    for (i in 0..steps) {
        val t = i / steps.toFloat()
        val y = mid + amp * sin((t * 2.5f + phase) * 2f * PI.toFloat())
        if (i == 0) path.moveTo(0f, y) else path.lineTo(t * size.width, y)
    }
    drawPath(path, BlumenColors.Ink, alpha = dim, style = Stroke(width = 1.2.dp.toPx()))
}
