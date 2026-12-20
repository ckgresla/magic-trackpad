package io.github.ckgresla.magictrackpad.ui.views.trackpad

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.isSpecified
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import io.github.ckgresla.magictrackpad.domain.trackpad.Gesture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

internal enum class FeedbackKind(val direction: Offset = Offset.Zero) {
    CLICK, ZOOM_IN, ZOOM_OUT, ACTION,
    LEFT(Offset(-1f, 0f)), RIGHT(Offset(1f, 0f)),
    UP(Offset(0f, -1f)), DOWN(Offset(0f, 1f));

    companion object {
        fun forGesture(gesture: Gesture): FeedbackKind = when (gesture) {
            Gesture.TWO_LEFT, Gesture.THREE_LEFT, Gesture.FOUR_LEFT, Gesture.SWIPE_LEFT -> LEFT
            Gesture.TWO_RIGHT, Gesture.THREE_RIGHT, Gesture.FOUR_RIGHT, Gesture.SWIPE_RIGHT -> RIGHT
            Gesture.THREE_UP, Gesture.FOUR_UP, Gesture.SWIPE_UP -> UP
            Gesture.THREE_DOWN, Gesture.FOUR_DOWN, Gesture.SWIPE_DOWN -> DOWN
            Gesture.PINCH_OUT -> ZOOM_IN
            Gesture.PINCH_IN -> ZOOM_OUT
            else -> ACTION
        }
    }
}

internal class TrackpadFeedback(private val scope: CoroutineScope) {
    private data class Cue(val kind: FeedbackKind, val position: Offset)

    private var cue by mutableStateOf<Cue?>(null)
    private val progress = Animatable(1f)
    private var animation: Job? = null

    fun show(kind: FeedbackKind, position: Offset) {
        if (!position.isSpecified) return
        animation?.cancel()
        animation = scope.launch {
            progress.snapTo(0f)
            cue = Cue(kind, position)
            progress.animateTo(1f, tween(durationMillis = 210, easing = FastOutSlowInEasing))
            cue = null
        }
    }

    fun clear() {
        animation?.cancel()
        cue = null
    }

    fun DrawScope.drawCue(ink: Color) {
        val cue = cue ?: return
        val amount = progress.value
        val color = ink.copy(alpha = .22f * (1f - amount))
        val direction = cue.kind.direction
        if (direction != Offset.Zero) {
            val center = cue.position + direction * lerp(3.dp.toPx(), 28.dp.toPx(), amount)
            val tail = center - direction * lerp(7.dp.toPx(), 20.dp.toPx(), amount)
            drawLine(
                color = color,
                start = tail,
                end = center,
                strokeWidth = 2.dp.toPx(),
                cap = StrokeCap.Round
            )
            return
        }

        val radius = when (cue.kind) {
            FeedbackKind.ZOOM_IN -> lerp(12f, 29f, amount)
            FeedbackKind.ZOOM_OUT -> lerp(28f, 11f, amount)
            else -> lerp(6f, 15f, amount)
        }.dp.toPx()
        drawCircle(color, radius, cue.position, style = Stroke(1.25.dp.toPx()))
    }
}
