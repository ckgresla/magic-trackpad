package io.github.ckgresla.magictrackpad.ui.components.customButtons

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import io.github.ckgresla.magictrackpad.common.utils.REMOTE_INPUT_NONE
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.RemoteButtonProperties
import io.github.ckgresla.magictrackpad.ui.theme.surfaceElevationMedium
import io.github.ckgresla.magictrackpad.ui.theme.surfaceElevationShadow

// ---- Surface Button ----

@Composable
fun EmptySurfaceButton(
    touchDown: () -> Unit,
    touchUp: () -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    elevation: Dp = surfaceElevationMedium(),
    shadowElevation: Dp = surfaceElevationShadow(),
) {
    SurfaceButton(
        touchDown = touchDown,
        touchUp = touchUp,
        modifier = modifier,
        shape = shape,
        elevation = elevation,
        shadowElevation = shadowElevation
    ) {
        Spacer(
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
fun RemoteEmptySurfaceButton(
    properties: RemoteButtonProperties,
    sendKeyReport: (ByteArray) -> Unit,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    elevation: Dp = surfaceElevationMedium(),
    shadowElevation: Dp = surfaceElevationShadow()
) {
    EmptySurfaceButton(
        touchDown = { sendKeyReport(properties.input) },
        touchUp = { sendKeyReport(REMOTE_INPUT_NONE) },
        modifier = modifier,
        shape = shape,
        elevation = elevation,
        shadowElevation = shadowElevation
    )
}