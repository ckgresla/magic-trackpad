package io.github.ckgresla.magictrackpad.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddCircleOutline
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.ckgresla.magictrackpad.common.utils.AppIcons
import io.github.ckgresla.magictrackpad.common.utils.getKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.RemoteNavigationEntity
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.MouseAction
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.PhysicalVolumeButtonAction
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.KeyboardLanguage
import io.github.ckgresla.magictrackpad.domain.entities.remoteInput.keyboard.virtualKeyboard.VirtualKeyboardLayout
import io.github.ckgresla.magictrackpad.domain.entities.settings.RemoteSettings
import io.github.ckgresla.magictrackpad.presentation.viewmodel.RemoteViewModel
import io.github.ckgresla.magictrackpad.ui.components.FadeAnimatedContent
import io.github.ckgresla.magictrackpad.ui.components.PhysicalVolumeButtonsHandler
import io.github.ckgresla.magictrackpad.ui.views.keyboard.AdvancedKeyboard
import io.github.ckgresla.magictrackpad.ui.views.keyboard.AdvancedKeyboardModalBottomSheet
import io.github.ckgresla.magictrackpad.ui.views.keyboard.VirtualKeyboardModalBottomSheet
import io.github.ckgresla.magictrackpad.ui.views.mouse.MousePadLayout
import io.github.ckgresla.magictrackpad.ui.views.remote.MinimalistRemoteView
import io.github.ckgresla.magictrackpad.ui.views.remote.MoreButtonsDialog
import io.github.ckgresla.magictrackpad.ui.views.remote.RemoteView
import io.github.ckgresla.magictrackpad.ui.views.remote.TVChannelDialog
import io.github.ckgresla.magictrackpad.ui.views.remoteNavigation.RemoteDirectionalPadNavigation
import io.github.ckgresla.magictrackpad.ui.views.remoteNavigation.RemoteSwipeNavigation
import io.github.ckgresla.magictrackpad.ui.views.trackpad.DockIcon

private enum class NavigationToggle { DIRECTION, MOUSE }

@Composable
internal fun RemoteScreen(
    settings: RemoteSettings,
    onKeyboard: () -> Unit,
    onShortcuts: () -> Unit,
    remoteViewModel: RemoteViewModel,
    modifier: Modifier = Modifier
) {
    var navigation by rememberSaveable(settings.useMouseNavigationByDefault) {
        mutableStateOf(if (settings.useMouseNavigationByDefault) NavigationToggle.MOUSE else NavigationToggle.DIRECTION)
    }
    var integratedKeyboard by rememberSaveable { mutableStateOf(false) }
    var showAdditionalKeys by rememberSaveable { mutableStateOf(false) }
    val keyboardIntegrated = settings.useAdvancedKeyboard && settings.useAdvancedKeyboardIntegrated && integratedKeyboard
    val requestAdditionalKeys = { showAdditionalKeys = true }

    BackHandler(enabled = keyboardIntegrated) { integratedKeyboard = false }

    val controls: @Composable (roomy: Boolean) -> Unit = { roomy ->
        val colors = MaterialTheme.colorScheme
        Surface(
            modifier = Modifier.widthIn(max = if (roomy) 400.dp else 340.dp).fillMaxWidth(),
            color = colors.surfaceContainerLow,
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, colors.outlineVariant)
        ) {
            Column(Modifier.padding(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (navigation == NavigationToggle.MOUSE) {
                        DockIcon("Show direction pad", AppIcons.Controller) {
                            remoteViewModel.cancelInput()
                            navigation = NavigationToggle.DIRECTION
                        }
                    } else {
                        DockIcon("Show pointer pad", AppIcons.Mouse) {
                            remoteViewModel.cancelInput()
                            navigation = NavigationToggle.MOUSE
                        }
                    }
                    DockIcon("Mac shortcuts", Icons.Rounded.Bolt, onShortcuts)
                    DockIcon("Additional remote keys", Icons.Rounded.AddCircleOutline, requestAdditionalKeys)
                    DockIcon(
                        label = if (keyboardIntegrated) "Show remote buttons" else "Keyboard and dictation",
                        icon = if (keyboardIntegrated) AppIcons.RemoteControl else AppIcons.Keyboard
                    ) {
                        if (settings.useAdvancedKeyboard && settings.useAdvancedKeyboardIntegrated) {
                            integratedKeyboard = !integratedKeyboard
                        } else {
                            onKeyboard()
                        }
                    }
                }
                FadeAnimatedContent(
                    targetState = keyboardIntegrated,
                    modifier = Modifier.height(if (roomy) 322.dp else 270.dp).fillMaxWidth()
                ) { showKeyboard ->
                    if (showKeyboard) {
                        AdvancedKeyboard(
                            keyboardLanguage = settings.keyboardLanguage,
                            sendKeyboardKeyReport = remoteViewModel.sendKeyboardReport,
                            modifier = Modifier.fillMaxWidth().padding(4.dp)
                        )
                    } else {
                        RemoteButtonsLayouts(
                            useMinimalistRemote = settings.useMinimalistRemote,
                            onMoreButtonsVisibleChanged = requestAdditionalKeys,
                            sendRemoteKeyReport = remoteViewModel.sendRemoteReport,
                            sendKeyboardKeyReport = remoteViewModel.sendKeyboardReport
                        )
                    }
                }
            }
        }
    }

    val navigationPad: @Composable (roomy: Boolean) -> Unit = { roomy ->
        val padSize = when (navigation) {
            NavigationToggle.MOUSE -> if (roomy) Modifier.size(318.dp, 216.dp) else Modifier.size(252.dp, 170.dp)
            NavigationToggle.DIRECTION -> Modifier.size(if (roomy) 222.dp else 186.dp)
        }
        NavigationLayout(
            remoteSettings = settings,
            sendRemoteKeyReport = remoteViewModel.sendRemoteReport,
            sendKeyboardKeyReport = remoteViewModel.sendKeyboardReport,
            sendMouseKeyReport = remoteViewModel.sendMouseReport,
            navigationToggle = navigation,
            modifier = padSize
        )
    }

    BoxWithConstraints(modifier, contentAlignment = Alignment.Center) {
        val scroll = rememberScrollState()
        if (maxWidth >= 600.dp && maxWidth > maxHeight) {
            Row(
                Modifier.verticalScroll(scroll).padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                navigationPad(false)
                controls(false)
            }
        } else {
            Column(
                Modifier.align(Alignment.BottomCenter)
                    .verticalScroll(scroll)
                    .padding(start = 12.dp, top = 8.dp, end = 12.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                controls(true)
                navigationPad(true)
            }
        }
    }

    if (showAdditionalKeys) {
        MoreButtonsDialog(
            sendRemoteKeyReport = remoteViewModel.sendRemoteReport,
            sendKeyboardKeyReport = remoteViewModel.sendKeyboardReport,
            onDismissRequest = { showAdditionalKeys = false }
        )
    }
}

@Composable
private fun RemoteButtonsLayouts(
    useMinimalistRemote: Boolean,
    onMoreButtonsVisibleChanged: () -> Unit,
    sendRemoteKeyReport: (ByteArray) -> Unit,
    sendKeyboardKeyReport: (ByteArray) -> Unit
) {
    if (useMinimalistRemote) {
        var isTVChannelButtonsVisible: Boolean by remember { mutableStateOf(false) }

        MinimalistRemoteView(
            sendRemoteKeyReport = sendRemoteKeyReport,
            onTVChannelButtonsChanged = {
                isTVChannelButtonsVisible = !isTVChannelButtonsVisible
            },
            onMoreButtonsVisibleChanged = onMoreButtonsVisibleChanged,
            modifier = Modifier.padding(2.dp)
        )

        if (isTVChannelButtonsVisible) {
            TVChannelDialog(
                sendRemoteKeyReport = sendRemoteKeyReport,
                sendKeyboardKeyReport = sendKeyboardKeyReport,
                onDismissRequest = {
                    isTVChannelButtonsVisible = false
                }
            )
        }
    } else {
        RemoteView(
            sendRemoteKeyReport = sendRemoteKeyReport,
            sendKeyboardKeyReport = sendKeyboardKeyReport,
            modifier = Modifier.padding(2.dp)
        )
    }
}

@Composable
private fun NavigationLayout(
    remoteSettings: RemoteSettings,
    sendRemoteKeyReport: (ByteArray) -> Unit,
    sendKeyboardKeyReport: (ByteArray) -> Unit,
    sendMouseKeyReport: (input: MouseAction, x: Float, y: Float, wheel: Float) -> Unit,
    navigationToggle: NavigationToggle,
    modifier: Modifier
) {
    FadeAnimatedContent(targetState = navigationToggle, modifier = modifier) {
        when(it) {
            NavigationToggle.DIRECTION -> {
                RemotePadLayout(
                    remoteNavigationMode = remoteSettings.remoteNavigationEntity,
                    sendRemoteKeyReport = sendRemoteKeyReport,
                    sendKeyboardKeyReport = sendKeyboardKeyReport,
                    useEnterForSelection = remoteSettings.useEnterForSelection,
                )
            }

            NavigationToggle.MOUSE -> {
                MousePadLayout(
                    mouseSpeed = remoteSettings.mouseSpeed,
                    scrollSpeed = remoteSettings.mouseScrollSpeed,
                    shouldInvertMouseScrollingDirection = remoteSettings.shouldInvertMouseScrollingDirection,
                    useGyroscope = remoteSettings.useGyroscope,
                    sendMouseInput = sendMouseKeyReport,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }
}

@Composable
private fun RemotePadLayout(
    remoteNavigationMode: RemoteNavigationEntity,
    sendRemoteKeyReport: (ByteArray) -> Unit,
    sendKeyboardKeyReport: (ByteArray) -> Unit,
    useEnterForSelection: Boolean
) {
    if(remoteNavigationMode == RemoteNavigationEntity.D_PAD) {
        RemoteDirectionalPadNavigation(
            sendRemoteKeyReport = sendRemoteKeyReport,
            sendKeyboardKeyReport = sendKeyboardKeyReport,
            useEnterForSelection = useEnterForSelection,
            modifier = Modifier.aspectRatio(1f),
            shadowElevation = 0.dp
        )
    } else {
        RemoteSwipeNavigation(
            sendRemoteKeyReport = sendRemoteKeyReport,
            sendKeyboardKeyReport = sendKeyboardKeyReport,
            useEnterForSelection = useEnterForSelection,
            modifier = Modifier
        )
    }
}

@Composable
internal fun KeyboardModalBottomSheet(
    useAdvancedKeyboard: Boolean,
    keyboardLanguage: KeyboardLanguage,
    mustClearInputField: Boolean,
    sendKeyboardKeyReport: (ByteArray) -> Unit,
    sendTextReport: (String, VirtualKeyboardLayout, Boolean) -> Unit,
    onShowKeyboardChanged: (Boolean) -> Unit,
) {
    if (useAdvancedKeyboard) {
        AdvancedKeyboardModalBottomSheet(
            keyboardLanguage = keyboardLanguage,
            sendKeyboardKeyReport = sendKeyboardKeyReport,
            onShowKeyboardBottomSheetChanged = onShowKeyboardChanged
        )
    } else {
        var virtualKeyboardLayout: VirtualKeyboardLayout by remember {
            mutableStateOf(getKeyboardLayout(keyboardLanguage))
        }

        LaunchedEffect(keyboardLanguage) {
            virtualKeyboardLayout = getKeyboardLayout(keyboardLanguage)
        }

        VirtualKeyboardModalBottomSheet(
            mustClearInputField = mustClearInputField,
            sendKeyboardKeyReport = sendKeyboardKeyReport,
            sendTextReport = { text: String, shouldSendEnter: Boolean ->
                sendTextReport(text, virtualKeyboardLayout, shouldSendEnter)
            },
            onShowKeyboardBottomSheetChanged = onShowKeyboardChanged,
            virtualKeyboardLayout = virtualKeyboardLayout
        )
    }
}

@Composable
internal fun PhysicalVolumeButtonsHandler(
    upAction: PhysicalVolumeButtonAction,
    downAction: PhysicalVolumeButtonAction,
    remoteViewModel: RemoteViewModel
) {
    if(upAction != PhysicalVolumeButtonAction.DEFAULT || downAction != PhysicalVolumeButtonAction.DEFAULT) {
        PhysicalVolumeButtonsHandler(
            onVolumeUpPressed = {
                upAction.doPhysicalVolumeAction {
                    remoteViewModel.sendReport(it.hidReportId, it.pressedBytes)
                }
            },
            onVolumeUpReleased = {
                upAction.doPhysicalVolumeAction {
                    remoteViewModel.sendReport(it.hidReportId, it.releasedBytes)
                }
            },
            onVolumeDownPressed = {
                downAction.doPhysicalVolumeAction {
                    remoteViewModel.sendReport(it.hidReportId, it.pressedBytes)
                }
            },
            onVolumeDownReleased = {
                downAction.doPhysicalVolumeAction {
                    remoteViewModel.sendReport(it.hidReportId, it.releasedBytes)
                }
            }
        )
    }
}

private fun PhysicalVolumeButtonAction.doPhysicalVolumeAction(
    sendReport: (PhysicalVolumeButtonAction) -> Unit
): Boolean {
    return when (this) {
        PhysicalVolumeButtonAction.DEFAULT -> false
        else -> { sendReport(this); true }
    }
}
