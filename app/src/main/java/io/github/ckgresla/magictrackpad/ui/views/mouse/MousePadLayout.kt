package io.github.ckgresla.magictrackpad.ui.views.mouse

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.AbsoluteRoundedCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.ckgresla.magictrackpad.R
import io.github.ckgresla.magictrackpad.common.utils.AppIcons
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.MouseAction
import io.github.ckgresla.magictrackpad.domain.entities.settings.RemoteSettings
import io.github.ckgresla.magictrackpad.domain.trackpad.PointerMode
import io.github.ckgresla.magictrackpad.presentation.viewmodel.RemoteViewModel
import io.github.ckgresla.magictrackpad.ui.components.DefaultElevatedCard
import io.github.ckgresla.magictrackpad.ui.views.trackpad.TrackpadOptions
import io.github.ckgresla.magictrackpad.ui.views.trackpad.TrackpadSurface
import io.github.ckgresla.magictrackpad.ui.components.customButtons.EmptySurfaceButton
import io.github.ckgresla.magictrackpad.ui.components.customButtons.IconHoldButton

@Composable
internal fun MousePadLayout(
    settings: RemoteSettings,
    options: TrackpadOptions,
    viewModel: RemoteViewModel,
    modifier: Modifier = Modifier
) {
    DisposableEffect(viewModel) { onDispose { viewModel.clearRemoteMouseButtons() } }

    if (settings.useGyroscope) {
        MouseGyroscope(
            mouseSpeed = settings.mouseSpeed,
            onMousePositionChange = viewModel::moveRemotePointer
        )
    }

    val seam = dimensionResource(R.dimen.padding_min)
    Column(modifier) {
        Row(Modifier.weight(0.8f).padding(bottom = seam)) {
            DefaultElevatedCard(
                modifier = Modifier.weight(0.85f).padding(end = seam),
                shape = RoundedCornerShape(topStart = dimensionResource(R.dimen.card_corner_radius))
            ) {
                TrackpadSurface(
                    settings = settings,
                    options = options,
                    viewModel = viewModel,
                    pointerMode = PointerMode.POINTER,
                    modifier = Modifier.fillMaxSize(),
                    threeFingerMiddleClick = true
                )
            }

            ScrollMouseButtonsLayout(
                scrollSpeed = settings.mouseScrollSpeed,
                sendMouseScroll = viewModel::scrollRemoteWheel,
                modifier = Modifier.weight(0.15f).padding(start = seam)
            )
        }

        MouseButtonsLayout(
            onButton = viewModel::setRemoteMouseButton,
            modifier = Modifier.fillMaxWidth().weight(0.2f).padding(top = seam)
        )
    }
}

// ---- Mouse buttons ----

@Composable
private fun MouseButtonsLayout(
    onButton: (MouseAction, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(modifier = modifier, horizontalArrangement = Arrangement.Absolute.Left) {

        // Start
        EmptySurfaceButton(
            touchDown = { onButton(MouseAction.MOUSE_CLICK_LEFT, true) },
            touchUp = { onButton(MouseAction.MOUSE_CLICK_LEFT, false) },
            modifier = Modifier
                .weight(0.38f)
                .fillMaxHeight()
                .absolutePadding(right = dimensionResource(id = R.dimen.padding_min)),
            shape = AbsoluteRoundedCornerShape(
                topLeft = 0.dp,
                topRight = 0.dp,
                bottomRight = 0.dp,
                bottomLeft = dimensionResource(id = R.dimen.card_corner_radius)
            )
        )

        // Center
        EmptySurfaceButton(
            touchDown = { onButton(MouseAction.MOUSE_CLICK_MIDDLE, true) },
            touchUp = { onButton(MouseAction.MOUSE_CLICK_MIDDLE, false) },
            modifier = Modifier
                .weight(0.24f)
                .fillMaxHeight()
                .padding(
                    horizontal = dimensionResource(id = R.dimen.padding_min)
                ),
            shape = RectangleShape
        )

        // End
        EmptySurfaceButton(
            touchDown = { onButton(MouseAction.MOUSE_CLICK_RIGHT, true) },
            touchUp = { onButton(MouseAction.MOUSE_CLICK_RIGHT, false) },
            modifier = Modifier
                .weight(0.38f)
                .fillMaxHeight()
                .absolutePadding(left = dimensionResource(id = R.dimen.padding_min)),
            shape = AbsoluteRoundedCornerShape(
                topLeft = 0.dp,
                topRight = 0.dp,
                bottomRight = dimensionResource(id = R.dimen.card_corner_radius),
                bottomLeft = 0.dp
            )
        )
    }
}

// ---- Scroll Up/Down buttons ----

@Composable
private fun ScrollMouseButtonsLayout(
    scrollSpeed: Float,
    sendMouseScroll: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        IconHoldButton(
            image = AppIcons.MouseScrollUp,
            contentDescription = stringResource(id = R.string.mouse_wheel_up),
            onHold = {
                sendMouseScroll(1)
            },
            onRelease = {
                sendMouseScroll(0)
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.5f)
                .padding(bottom = dimensionResource(id = R.dimen.padding_min)),
            durationBetweenRepeatsInMillis = getScrollDurationBetweenRepeats(scrollSpeed),
            shape = RoundedCornerShape(topEnd = dimensionResource(id = R.dimen.card_corner_radius))
        )

        IconHoldButton(
            image = AppIcons.MouseScrollDown,
            contentDescription = stringResource(id = R.string.mouse_wheel_down),
            onHold = {
                sendMouseScroll(-1)
            },
            onRelease = {
                sendMouseScroll(0)
            },
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.5f)
                .padding(top = dimensionResource(id = R.dimen.padding_min)),
            durationBetweenRepeatsInMillis = getScrollDurationBetweenRepeats(scrollSpeed),
            shape = RectangleShape
        )
    }
}

private fun getScrollDurationBetweenRepeats(speed: Float): Long = speed.takeIf { it > 0f }?.let { (100f / it).toLong().coerceIn(16L, 200L) } ?: 100L