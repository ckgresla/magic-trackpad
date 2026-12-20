package io.github.ckgresla.magictrackpad.ui.views.trackpad

import android.view.MotionEvent
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.RequestDisallowInterceptTouchEvent
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.ckgresla.magictrackpad.domain.entities.settings.RemoteSettings
import io.github.ckgresla.magictrackpad.domain.trackpad.Gesture
import io.github.ckgresla.magictrackpad.domain.trackpad.PointerMode
import io.github.ckgresla.magictrackpad.domain.trackpad.Touch
import io.github.ckgresla.magictrackpad.domain.trackpad.TrackpadGestures
import io.github.ckgresla.magictrackpad.domain.trackpad.TrackpadMotion
import io.github.ckgresla.magictrackpad.domain.trackpad.TrackpadOutput
import io.github.ckgresla.magictrackpad.presentation.viewmodel.RemoteViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalComposeUiApi::class)
@Composable
internal fun TrackpadSurface(
    settings: RemoteSettings,
    options: TrackpadOptions,
    viewModel: RemoteViewModel,
    pointerMode: PointerMode,
    modifier: Modifier = Modifier,
    threeFingerMiddleClick: Boolean = false
) {
    val density = LocalDensity.current.density
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val keepGesture = remember { RequestDisallowInterceptTouchEvent() }
    val cueInk = MaterialTheme.colorScheme.onSurface
    val feedback = remember(scope) { TrackpadFeedback(scope) }
    val input = remember(settings, options, viewModel, view, scope, feedback, pointerMode, density, threeFingerMiddleClick) {
        val motion = TrackpadMotion(
            speed = settings.mouseSpeed,
            scrollSpeed = settings.mouseScrollSpeed,
            reverseScrollDirection = settings.shouldInvertMouseScrollingDirection,
            acceleration = options.acceleration,
            pointerPixelsPerDp = density,
            send = viewModel::sendTrackpadReport
        )
        TrackpadInput(
            motion = motion,
            options = options,
            haptics = TrackpadHaptics(view.context),
            feedback = feedback,
            scope = scope,
            pointerMode = pointerMode,
            threeFingerMiddleClick = threeFingerMiddleClick,
            shortcut = viewModel::sendShortcut
        )
    }

    DisposableEffect(input) { onDispose { input.cancel() } }
    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { input.cancel() }
    Box(
        modifier
            .drawBehind { with(feedback) { drawCue(cueInk) } }
            .pointerInteropFilter(requestDisallowInterceptTouchEvent = keepGesture) { event ->
                // A drag that starts on the pad stays with it when it crosses into the scrollable remote.
                if (event.actionMasked == MotionEvent.ACTION_DOWN) keepGesture(true)
                input.onTouch(event, density)
                if (event.actionMasked == MotionEvent.ACTION_UP || event.actionMasked == MotionEvent.ACTION_CANCEL) {
                    keepGesture(false)
                }
                true
            }
    )
}

private class TrackpadInput(
    private val motion: TrackpadMotion,
    private val options: TrackpadOptions,
    private val haptics: TrackpadHaptics,
    private val feedback: TrackpadFeedback,
    private val scope: CoroutineScope,
    pointerMode: PointerMode,
    private val threeFingerMiddleClick: Boolean,
    private val shortcut: (Int, Int) -> Unit
) {
    private var pendingClick: Job? = null
    private var pendingHold: Job? = null
    private var contactCenter = Offset.Unspecified
    private val gestures = TrackpadGestures(object : TrackpadOutput {
        override fun move(x: Float, y: Float, elapsedMillis: Long) = motion.move(x, y, elapsedMillis)
        override fun scroll(x: Float, y: Float) = motion.scroll(x, y)
        override fun buttons(value: Int) {
            motion.buttons(value)
            if (value != 0) {
                feedback.show(FeedbackKind.CLICK, contactCenter)
                if (options.haptics) haptics.click()
            }
        }

        override fun gesture(value: Gesture) {
            if (value == Gesture.TWO_TAP) {
                pendingClick?.cancel()
                val origin = contactCenter
                pendingClick = scope.launch {
                    if (options.appZoom) delay(300)
                    val button = if (options.twoFingerDoubleClick) 1 else 2
                    click(button, origin)
                    if (options.twoFingerDoubleClick) {
                        delay(65)
                        click(button, origin)
                    }
                }
                return
            }
            if (value == Gesture.TWO_DOUBLE_TAP) pendingClick?.cancel()
            val arrow = value.arrowKey
            if (arrow != null) {
                shortcut(0, arrow.usage)
            } else {
                val action = options.shortcut(value)
                if (action == MacCommand.NONE) {
                    if (value == Gesture.THREE_TAP && threeFingerMiddleClick) click(4, contactCenter)
                    return
                }
                shortcut(action.modifiers, action.key)
            }
            feedback.show(FeedbackKind.forGesture(value), contactCenter)
            if (options.haptics) haptics.click()
        }
    }, options.threeFingerDrag, options.browserNavigation, options.appZoom, options.twoFingerDoubleClick, pointerMode)

    private fun click(button: Int, origin: Offset) {
        motion.buttons(button)
        motion.buttons(0)
        feedback.show(FeedbackKind.CLICK, origin)
        if (options.haptics) haptics.click()
    }

    fun onTouch(event: MotionEvent, density: Float) {
        val action = event.actionMasked
        if (action == MotionEvent.ACTION_CANCEL ||
            (action == MotionEvent.ACTION_POINTER_UP && event.flags and MotionEvent.FLAG_CANCELED != 0)
        ) {
            cancel()
            return
        }
        if (action == MotionEvent.ACTION_DOWN) motion.resetScroll()

        val lifted = if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP) {
            event.actionIndex
        } else {
            -1
        }
        val contacts = buildList {
            for (index in 0 until event.pointerCount) {
                val tool = event.getToolType(index)
                if (index != lifted && (tool == MotionEvent.TOOL_TYPE_FINGER || tool == MotionEvent.TOOL_TYPE_STYLUS)) {
                    add(Touch(event.getPointerId(index).toLong(), event.getX(index) / density, event.getY(index) / density))
                }
            }
        }
        if (contacts.isNotEmpty() && action != MotionEvent.ACTION_POINTER_UP) {
            val x = contacts.sumOf { it.x.toDouble() }.toFloat() / contacts.size
            val y = contacts.sumOf { it.y.toDouble() }.toFloat() / contacts.size
            contactCenter = Offset(x * density, y * density)
        }
        gestures.update(event.eventTime, contacts)
        if (action != MotionEvent.ACTION_MOVE) {
            pendingHold?.cancel()
            if (options.twoFingerLookUp && action == MotionEvent.ACTION_POINTER_DOWN && contacts.size == 2) {
                pendingHold = scope.launch {
                    delay(480)
                    gestures.holdTwoFingers()
                }
            }
        }
    }

    fun cancel() {
        pendingClick?.cancel()
        pendingClick = null
        pendingHold?.cancel()
        pendingHold = null
        gestures.cancel()
        feedback.clear()
        motion.resetScroll()
    }
}
