package io.github.ckgresla.magictrackpad.ui.views.trackpad

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Swipe
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.ckgresla.magictrackpad.common.utils.AppIcons
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.MouseAction
import io.github.ckgresla.magictrackpad.domain.trackpad.ArrowKey
import io.github.ckgresla.magictrackpad.domain.trackpad.PointerMode

internal enum class DockPanel { CONNECTION, MOVEMENT, REMOTE }

@Composable
internal fun TrackpadDock(
    panel: DockPanel?,
    connected: Boolean,
    hostName: String,
    fullRemote: Boolean,
    pointerMode: PointerMode,
    onToggleMode: (PointerMode) -> Unit,
    onConnection: () -> Unit,
    onPanel: (DockPanel) -> Unit,
    onSettings: () -> Unit,
    onDisconnect: () -> Unit,
    onArrow: (ArrowKey) -> Unit,
    onClickMouse: (MouseAction) -> Unit,
    onMedia: (Int) -> Unit,
    onKeyboard: () -> Unit,
    onFullRemote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val feedback = LocalTrackpadButtonFeedback.current
    val dark = colors.surface.luminance() < .3f
    val dotColor = if (connected) {
        if (dark) Color(0xFF95D7A7) else Color(0xFF4F8A67)
    } else {
        if (dark) Color(0xFFF28FAD) else Color(0xFFC85F65)
    }

    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        AnimatedVisibility(
            visible = connected && panel != null,
            enter = expandVertically(tween(220), expandFrom = Alignment.Bottom) + fadeIn(tween(160)),
            exit = shrinkVertically(tween(180), shrinkTowards = Alignment.Bottom) + fadeOut(tween(120))
        ) {
            Surface(
                modifier = Modifier.padding(bottom = 7.dp),
                color = colors.surfaceContainerLow,
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, colors.outlineVariant)
            ) {
                // Keep the last panel mounted during the dock's exit animation.
                val visiblePanel = remember { mutableStateOf(panel ?: DockPanel.CONNECTION) }
                SideEffect { if (panel != null) visiblePanel.value = panel }
                AnimatedContent(
                    targetState = panel ?: visiblePanel.value,
                    transitionSpec = { fadeIn(tween(160)) togetherWith fadeOut(tween(100)) },
                    label = "Dock panel"
                ) { current ->
                    when (current) {
                        DockPanel.CONNECTION -> ConnectionPanel(hostName, onDisconnect)
                        DockPanel.MOVEMENT -> MovementPanel(pointerMode, onToggleMode, onArrow, onClickMouse)
                        DockPanel.REMOTE -> RemotePanel(onMedia, onKeyboard, onFullRemote)
                    }
                }
            }
        }

        Surface(shape = CircleShape, color = colors.surfaceContainer) {
            Row(
                Modifier.padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val connectionLabel = if (connected) "Connected to ${hostName.ifBlank { "Mac" }}" else "Connect to a Mac"
                if (connected) {
                    DockButton(connectionLabel, selected = panel == DockPanel.CONNECTION, onClick = onConnection) {
                        Box(Modifier.size(8.dp).background(dotColor, CircleShape))
                    }
                } else {
                    TextButton(
                        onClick = {
                            feedback()
                            onConnection()
                        },
                        modifier = Modifier.semantics { contentDescription = connectionLabel }
                    ) {
                        Box(Modifier.size(7.dp).background(dotColor, CircleShape))
                        Text("Connect", modifier = Modifier.padding(start = 7.dp))
                    }
                }
                DockButton("Trackpad keys", selected = panel == DockPanel.MOVEMENT || pointerMode != PointerMode.POINTER, enabled = connected, onClick = {
                    onPanel(DockPanel.MOVEMENT)
                }) { Icon(AppIcons.Gesture, contentDescription = null) }
                DockButton(
                    label = if (fullRemote) "Return to trackpad" else "Remote",
                    selected = fullRemote || panel == DockPanel.REMOTE,
                    enabled = connected,
                    onClick = { onPanel(DockPanel.REMOTE) }
                ) {
                    if (fullRemote) {
                        FullRemoteIcon()
                    } else {
                        Icon(AppIcons.RemoteControl, contentDescription = null)
                    }
                }
                DockButton("Trackpad settings", onClick = onSettings) { Icon(Icons.Rounded.Tune, contentDescription = null) }
            }
        }
    }
}

@Composable
private fun ConnectionPanel(hostName: String, onDisconnect: () -> Unit) {
    val feedback = LocalTrackpadButtonFeedback.current
    Row(
        Modifier.widthIn(max = 310.dp).padding(start = 16.dp, end = 6.dp, top = 2.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            hostName.ifBlank { "Connected Mac" },
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )
        TextButton(onClick = {
            feedback()
            onDisconnect()
        }) { Text("Disconnect") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MovementPanel(
    pointerMode: PointerMode,
    onToggleMode: (PointerMode) -> Unit,
    onArrow: (ArrowKey) -> Unit,
    onClickMouse: (MouseAction) -> Unit
) {
    val swipeArrows = pointerMode == PointerMode.SWIPE_ARROWS
    val scroll = pointerMode == PointerMode.SCROLL
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        FlowRow(
            Modifier.padding(3.dp),
            horizontalArrangement = Arrangement.Center,
            itemVerticalAlignment = Alignment.CenterVertically
        ) {
            DockButton("Left click", onClick = { onClickMouse(MouseAction.MOUSE_CLICK_LEFT) }) {
                MouseButtonIcon(left = true)
            }
            DockButton("Right click", onClick = { onClickMouse(MouseAction.MOUSE_CLICK_RIGHT) }) {
                MouseButtonIcon(left = false)
            }
            ButtonDivider()
            DockButton(
                label = if (swipeArrows) "Turn off swipe arrows" else "Turn on swipe arrows",
                selected = swipeArrows,
                onClick = { onToggleMode(PointerMode.SWIPE_ARROWS) }
            ) { Icon(Icons.Rounded.Swipe, contentDescription = null) }
            DockButton(
                label = if (scroll) "Turn off one-finger scrolling" else "Turn on one-finger scrolling",
                selected = scroll,
                onClick = { onToggleMode(PointerMode.SCROLL) }
            ) { Icon(Icons.Rounded.SwapVert, contentDescription = null) }
            AnimatedVisibility(
                visible = !swipeArrows,
                enter = expandHorizontally(tween(200), expandFrom = Alignment.Start) + fadeIn(tween(150)),
                exit = shrinkHorizontally(tween(180), shrinkTowards = Alignment.Start) + fadeOut(tween(120))
            ) {
                Row {
                    DockIcon("Left arrow", AppIcons.KeyboardArrowLeft) { onArrow(ArrowKey.LEFT) }
                    DockIcon("Up arrow", AppIcons.KeyboardArrowUp) { onArrow(ArrowKey.UP) }
                    DockIcon("Down arrow", AppIcons.KeyboardArrowDown) { onArrow(ArrowKey.DOWN) }
                    DockIcon("Right arrow", AppIcons.KeyboardArrowRight) { onArrow(ArrowKey.RIGHT) }
                }
            }
        }
    }
}

@Composable
private fun RemotePanel(onMedia: (Int) -> Unit, onKeyboard: () -> Unit, onFullRemote: () -> Unit) {
    Column(Modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DockIcon("Brightness down", AppIcons.BrightnessDown) { onMedia(0x70) }
            DockIcon("Brightness up", AppIcons.BrightnessUp) { onMedia(0x6F) }
            ButtonDivider()
            DockIcon("Volume down", AppIcons.VolumeDown) { onMedia(0xEA) }
            DockIcon("Mute", AppIcons.Mute) { onMedia(0xE2) }
            DockIcon("Volume up", AppIcons.VolumeUp) { onMedia(0xE9) }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            DockIcon("Previous track", AppIcons.PreviousTrack) { onMedia(0xB6) }
            DockIcon("Play or pause", AppIcons.PlayPause) { onMedia(0xCD) }
            DockIcon("Next track", AppIcons.NextTrack) { onMedia(0xB5) }
            ButtonDivider()
            DockIcon("Keyboard and dictation", AppIcons.Keyboard, onKeyboard)
            DockButton("Open full remote", onClick = onFullRemote) { FullRemoteIcon() }
        }
    }
}

@Composable
private fun ButtonDivider() {
    VerticalDivider(Modifier.height(18.dp).padding(horizontal = 1.dp))
}

@Composable
internal fun DockIcon(label: String, icon: ImageVector, onClick: () -> Unit) {
    DockButton(label, onClick = onClick) { Icon(icon, contentDescription = null) }
}

@Composable
private fun DockButton(
    label: String,
    selected: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val feedback = LocalTrackpadButtonFeedback.current
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val fill by animateColorAsState(
        targetValue = if (pressed || selected) colors.primaryContainer else Color.Transparent,
        animationSpec = tween(120),
        label = "Dock button press"
    )
    IconButton(
        onClick = {
            feedback()
            onClick()
        },
        enabled = enabled,
        interactionSource = source,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = fill,
            contentColor = if (selected) colors.onPrimaryContainer else colors.onSurface
        ),
        modifier = Modifier.semantics {
            contentDescription = label
            role = Role.Button
            if (selected) this.selected = true
        },
        content = content
    )
}

@Composable
private fun FullRemoteIcon() {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.size(26.dp)) {
        val stroke = 1.55.dp.toPx()
        val centerX = size.width / 2f
        val buttonRadius = 1.1.dp.toPx()
        drawRoundRect(
            color = ink,
            topLeft = Offset(size.width * .27f, size.height * .07f),
            size = Size(size.width * .46f, size.height * .86f),
            cornerRadius = CornerRadius(3.1.dp.toPx()),
            style = Stroke(stroke)
        )
        drawCircle(
            ink,
            radius = 2.7.dp.toPx(),
            center = Offset(centerX, size.height * .34f),
            style = Stroke(stroke)
        )
        for (row in listOf(.58f, .72f)) {
            drawCircle(ink, buttonRadius, Offset(size.width * .41f, size.height * row))
            drawCircle(ink, buttonRadius, Offset(size.width * .59f, size.height * row))
        }
    }
}

@Composable
private fun MouseButtonIcon(left: Boolean) {
    val ink = MaterialTheme.colorScheme.onSurface
    Canvas(Modifier.size(22.dp)) {
        val stroke = 1.45.dp.toPx()
        val start = size.width * .20f
        val end = size.width * .80f
        val middle = size.width * .50f
        val top = size.height * .10f
        val seam = size.height * .43f
        drawRoundRect(
            ink, Offset(start, top), Size(end - start, size.height * .80f),
            CornerRadius(4.dp.toPx()), style = Stroke(stroke)
        )
        drawLine(ink, Offset(start, seam), Offset(end, seam), stroke)
        drawLine(ink, Offset(middle, top), Offset(middle, seam), stroke)
        drawCircle(ink, radius = 1.8.dp.toPx(), center = Offset(if (left) (start + middle) / 2f else (middle + end) / 2f, (top + seam) / 2f))
    }
}
