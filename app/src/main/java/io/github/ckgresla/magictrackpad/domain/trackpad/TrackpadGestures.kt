package io.github.ckgresla.magictrackpad.domain.trackpad

import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max

internal data class Touch(val id: Long, val x: Float, val y: Float)

internal enum class PointerMode { POINTER, SWIPE_ARROWS, SCROLL }

internal enum class ArrowKey(val usage: Int) {
    LEFT(0x50), UP(0x52), DOWN(0x51), RIGHT(0x4F)
}

internal enum class Gesture(val arrowKey: ArrowKey? = null) {
    THREE_TAP, THREE_LEFT, THREE_RIGHT, THREE_UP, THREE_DOWN,
    FOUR_TAP, FOUR_LEFT, FOUR_RIGHT, FOUR_UP, FOUR_DOWN,
    TWO_TAP, TWO_HOLD, TWO_LEFT, TWO_RIGHT, PINCH_IN, PINCH_OUT, ROTATE_LEFT, ROTATE_RIGHT, TWO_DOUBLE_TAP,
    SWIPE_LEFT(ArrowKey.RIGHT), SWIPE_RIGHT(ArrowKey.LEFT),
    SWIPE_UP(ArrowKey.DOWN), SWIPE_DOWN(ArrowKey.UP)
}

internal interface TrackpadOutput {
    fun move(x: Float, y: Float, elapsedMillis: Long)
    fun buttons(value: Int)
    fun scroll(x: Float, y: Float)
    fun gesture(value: Gesture)
}

/** Each contact is tracked in dp using Android's stable touch identifier. */
internal class TrackpadGestures(
    private val output: TrackpadOutput,
    private val threeFingerDrag: Boolean,
    private val horizontalNavigation: Boolean,
    private val doubleTapZoom: Boolean,
    private val twoFingerDoubleClick: Boolean = false,
    private val pointerMode: PointerMode = PointerMode.POINTER
) {
    private enum class Mode { WAITING, POINTER, DRAG, SCROLL, PINCH, ROTATE, DONE }
    private enum class ScrollAxis { HORIZONTAL, VERTICAL, BOTH }

    private var previous = emptyList<Touch>()
    private var anchor = emptyList<Touch>()
    private var started = 0L
    private var lastFrame = 0L
    private var maximumContacts = 0
    private var mode = Mode.WAITING
    private var scrollAxis = ScrollAxis.BOTH
    private var drift = 0f
    private var lastTap = -1_000L
    private var lastTwoTap = -1_000L
    private var tapDrag = false
    private var held = false

    fun update(time: Long, contacts: List<Touch>) {
        if (contacts.isEmpty()) {
            if (previous.isNotEmpty()) finish(time)
            return
        }

        val current = contacts.sortedBy(Touch::id)
        if (previous.isEmpty()) {
            started = time
            tapDrag = time - lastTap <= 300
        }

        maximumContacts = max(maximumContacts, current.size)
        if (current.size != previous.size || current.indices.any { current[it].id != previous[it].id }) {
            if (mode == Mode.DRAG || (mode != Mode.WAITING && mode != Mode.POINTER)) {
                release()
                mode = Mode.DONE
            }
            if (current.size < maximumContacts) mode = Mode.DONE
            anchor = current
            previous = current
            lastFrame = time
            return
        }

        val dx = current.meanX() - previous.meanX()
        val dy = current.meanY() - previous.meanY()
        val travelX = current.meanX() - anchor.meanX()
        val travelY = current.meanY() - anchor.meanY()
        val travel = hypot(travelX, travelY)
        current.indices.forEach { index ->
            drift = max(drift, hypot(current[index].x - anchor[index].x, current[index].y - anchor[index].y))
        }

        when (current.size) {
            1 -> when (pointerMode) {
                PointerMode.SCROLL -> scrollWithOneFinger(dx, dy, travelX, travelY, travel)
                PointerMode.SWIPE_ARROWS -> {
                    if (mode == Mode.WAITING && max(abs(travelX), abs(travelY)) >= 32f) {
                        val direction = if (abs(travelX) >= abs(travelY)) {
                            if (travelX < 0) Gesture.SWIPE_LEFT else Gesture.SWIPE_RIGHT
                        } else {
                            if (travelY < 0) Gesture.SWIPE_UP else Gesture.SWIPE_DOWN
                        }
                        output.gesture(direction)
                        mode = Mode.DONE
                    }
                }
                PointerMode.POINTER -> {
                    val startingMotion = mode == Mode.WAITING && travel >= 4f
                    if (travel >= 4f && (startingMotion || mode == Mode.POINTER) &&
                        (tapDrag || (startingMotion && time - started >= 260))
                    ) {
                        output.buttons(1)
                        held = true
                        mode = Mode.DRAG
                        lastTap = -1_000L
                    } else if (startingMotion) {
                        mode = Mode.POINTER
                    }
                    if (startingMotion) {
                        // The tap threshold classifies the gesture without swallowing its first movement.
                        output.move(travelX, travelY, time - started)
                    } else if (mode == Mode.POINTER || mode == Mode.DRAG) {
                        output.move(dx, dy, time - lastFrame)
                    }
                }
            }
            2 -> twoFingers(current, dx, dy, travelX, travelY, travel)
            3, 4 -> {
                if (mode == Mode.WAITING && current.size == 3 && threeFingerDrag && travel >= 8f) {
                    output.buttons(1)
                    held = true
                    mode = Mode.DRAG
                }
                if (mode == Mode.DRAG) {
                    output.move(dx, dy, time - lastFrame)
                } else if (mode == Mode.WAITING && travel >= 36f) {
                    output.gesture(swipe(current.size, travelX, travelY))
                    mode = Mode.DONE
                }
            }
            else -> {
                release()
                mode = Mode.DONE
            }
        }
        previous = current
        lastFrame = time
    }

    fun holdTwoFingers() {
        if (previous.size == 2 && maximumContacts == 2 && mode == Mode.WAITING && drift < 7f) {
            output.gesture(Gesture.TWO_HOLD)
            mode = Mode.DONE
        }
    }

    fun cancel() {
        release()
        reset()
        lastTap = -1_000L
        lastTwoTap = -1_000L
    }

    private fun scrollWithOneFinger(dx: Float, dy: Float, tx: Float, ty: Float, travel: Float) {
        val starting = mode == Mode.WAITING && travel >= 5f
        if (starting) {
            scrollAxis = when {
                abs(tx) >= abs(ty) * 1.6f -> ScrollAxis.HORIZONTAL
                abs(ty) >= abs(tx) * 1.6f -> ScrollAxis.VERTICAL
                else -> ScrollAxis.BOTH
            }
            mode = Mode.SCROLL
        }

        if (mode == Mode.SCROLL) {
            val x = if (starting) tx else dx
            val y = if (starting) ty else dy
            output.scroll(
                if (scrollAxis == ScrollAxis.VERTICAL) 0f else x,
                if (scrollAxis == ScrollAxis.HORIZONTAL) 0f else y
            )
        }
    }

    private fun twoFingers(current: List<Touch>, dx: Float, dy: Float, tx: Float, ty: Float, travel: Float) {
        val separationChange = current.separation() - anchor.separation()
        val angle = current.angle() - anchor.angle()
        val angleChange = atan2(kotlin.math.sin(angle), kotlin.math.cos(angle))
        if (mode == Mode.WAITING || mode == Mode.POINTER) {
            when {
                abs(separationChange) >= max(12f, travel * 1.35f) -> {
                    output.gesture(if (separationChange < 0) Gesture.PINCH_IN else Gesture.PINCH_OUT)
                    mode = Mode.PINCH
                }
                anchor.separation() >= 28f && abs(angleChange) >= .38f && travel <= 18f -> {
                    output.gesture(if (angleChange < 0) Gesture.ROTATE_LEFT else Gesture.ROTATE_RIGHT)
                    mode = Mode.ROTATE
                }
                horizontalNavigation && abs(tx) >= abs(ty) * 1.55f && abs(tx) >= 32f -> {
                    output.gesture(if (tx < 0) Gesture.TWO_LEFT else Gesture.TWO_RIGHT)
                    mode = Mode.DONE
                }
                travel >= 8f && (!horizontalNavigation || abs(tx) < abs(ty) * 1.55f) -> mode = Mode.SCROLL
            }
        }
        if (mode == Mode.SCROLL) output.scroll(dx, dy)
    }

    private fun finish(time: Long) {
        release()
        // A staggered lift ends a tap candidate without converting it into pointer motion.
        if ((mode == Mode.WAITING || (mode == Mode.DONE && maximumContacts in 2..4)) &&
            drift < 7f && time - started <= 220
        ) {
            when (maximumContacts) {
                1 -> {
                    click(1)
                    lastTap = time
                }
                2 -> {
                    if (doubleTapZoom && time - lastTwoTap <= 300) {
                        output.gesture(Gesture.TWO_DOUBLE_TAP)
                        lastTwoTap = -1_000L
                    } else if (doubleTapZoom) {
                        lastTwoTap = time
                        output.gesture(Gesture.TWO_TAP)
                    } else if (twoFingerDoubleClick) {
                        output.gesture(Gesture.TWO_TAP)
                    } else {
                        click(2)
                    }
                }
                3 -> output.gesture(Gesture.THREE_TAP)
                4 -> output.gesture(Gesture.FOUR_TAP)
            }
        }
        reset()
    }

    private fun click(button: Int) {
        output.buttons(button)
        output.buttons(0)
    }

    private fun release() {
        if (held) {
            output.buttons(0)
            held = false
        }
    }

    private fun reset() {
        previous = emptyList()
        anchor = emptyList()
        maximumContacts = 0
        drift = 0f
        mode = Mode.WAITING
    }
}

private fun List<Touch>.meanX() = sumOf { it.x.toDouble() }.toFloat() / size
private fun List<Touch>.meanY() = sumOf { it.y.toDouble() }.toFloat() / size
private fun List<Touch>.separation() = hypot(this[1].x - this[0].x, this[1].y - this[0].y)
private fun List<Touch>.angle() = atan2(this[1].y - this[0].y, this[1].x - this[0].x)

private fun swipe(fingers: Int, x: Float, y: Float): Gesture {
    val horizontal = abs(x) >= abs(y)
    return if (fingers == 3) {
        when {
            horizontal && x < 0 -> Gesture.THREE_LEFT
            horizontal -> Gesture.THREE_RIGHT
            y < 0 -> Gesture.THREE_UP
            else -> Gesture.THREE_DOWN
        }
    } else {
        when {
            horizontal && x < 0 -> Gesture.FOUR_LEFT
            horizontal -> Gesture.FOUR_RIGHT
            y < 0 -> Gesture.FOUR_UP
            else -> Gesture.FOUR_DOWN
        }
    }
}
