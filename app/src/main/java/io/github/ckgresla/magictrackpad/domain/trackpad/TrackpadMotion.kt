package io.github.ckgresla.magictrackpad.domain.trackpad

import kotlin.math.hypot

internal class TrackpadMotion(
    private val speed: Float,
    private val scrollSpeed: Float,
    private val reverseScrollDirection: Boolean,
    private val acceleration: Boolean,
    private val pointerPixelsPerDp: Float = 1f,
    private val send: (Int, Int, Int, Int, Int) -> Unit
) {
    private var remainingX = 0f
    private var remainingY = 0f
    private var remainingWheel = 0f
    private var remainingPan = 0f
    private var buttons = 0

    fun move(dx: Float, dy: Float, elapsedMillis: Long) {
        val velocity = hypot(dx, dy) / elapsedMillis.coerceIn(4, 30)
        val gain = if (acceleration) 1f + (velocity * .18f).coerceIn(0f, 1f) else 1f
        val pointerGain = speed * gain * pointerPixelsPerDp
        remainingX += dx * pointerGain
        remainingY += dy * pointerGain
        emit()
    }

    fun scroll(dx: Float, dy: Float) {
        val direction = if (reverseScrollDirection) 1 else -1
        remainingWheel += dy * direction * scrollSpeed / 13f
        remainingPan -= dx * direction * scrollSpeed / 13f
        emit()
    }

    fun buttons(value: Int) {
        if (buttons == value) return
        buttons = value
        send(buttons, 0, 0, 0, 0)
    }

    fun resetScroll() {
        remainingWheel = 0f
        remainingPan = 0f
    }

    private fun emit() {
        val x = remainingX.toInt()
        val y = remainingY.toInt()
        val wheel = remainingWheel.toInt()
        val pan = remainingPan.toInt()
        // Preserve fractional motion. Clamp unusually large samples instead of queuing stale input.
        remainingX -= x
        remainingY -= y
        remainingWheel -= wheel
        remainingPan -= pan
        if (x != 0 || y != 0 || wheel != 0 || pan != 0) send(buttons, x, y, wheel, pan)
    }
}
