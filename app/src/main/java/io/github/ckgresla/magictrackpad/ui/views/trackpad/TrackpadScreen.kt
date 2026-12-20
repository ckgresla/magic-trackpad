package io.github.ckgresla.magictrackpad.ui.views.trackpad

import android.bluetooth.BluetoothHidDevice
import android.content.Context
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ckgresla.magictrackpad.common.extensions.getActivity
import io.github.ckgresla.magictrackpad.common.extensions.setFullScreen
import io.github.ckgresla.magictrackpad.domain.entities.DeviceHidConnectionState
import io.github.ckgresla.magictrackpad.domain.entities.settings.RemoteSettings
import io.github.ckgresla.magictrackpad.domain.trackpad.PointerMode
import io.github.ckgresla.magictrackpad.presentation.services.BluetoothHidService
import io.github.ckgresla.magictrackpad.presentation.viewmodel.RemoteViewModel
import io.github.ckgresla.magictrackpad.ui.components.LoadingDialog
import io.github.ckgresla.magictrackpad.ui.screens.PhysicalVolumeButtonsHandler
import io.github.ckgresla.magictrackpad.ui.screens.KeyboardModalBottomSheet
import io.github.ckgresla.magictrackpad.ui.screens.RemoteScreen
import org.koin.androidx.compose.koinViewModel

private enum class Panel { KEYBOARD, SHORTCUTS, SETTINGS }

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun TrackpadScreen(
    connection: DeviceHidConnectionState,
    closeApp: () -> Unit,
    openAppSettings: () -> Unit,
    openConnections: () -> Unit,
    restoreFullScreen: Boolean,
    viewModel: RemoteViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("trackpad", Context.MODE_PRIVATE) }
    val settings by viewModel.remoteSettingsFlow.collectAsStateWithLifecycle(RemoteSettings())
    var options by remember(prefs) { mutableStateOf(TrackpadOptions.read(prefs)) }
    var panel by rememberSaveable { mutableStateOf<Panel?>(null) }
    var dockPanel by rememberSaveable { mutableStateOf<DockPanel?>(null) }
    var pointerMode by rememberSaveable { mutableStateOf(PointerMode.POINTER) }
    val haptics = remember(context) { TrackpadHaptics(context) }
    var fullRemote by rememberSaveable { mutableStateOf(false) }
    val connected = connection.state == BluetoothHidDevice.STATE_CONNECTED

    LaunchedEffect(connected) {
        if (!connected) {
            dockPanel = null
            pointerMode = PointerMode.POINTER
            if (panel != Panel.SETTINGS) panel = null
            fullRemote = false
        }
    }

    val window = context.getActivity()?.window
    DisposableEffect(window, connected, restoreFullScreen) {
        val cutoutMode = window?.attributes?.layoutInDisplayCutoutMode
        context.setFullScreen(connected || restoreFullScreen)
        if (window != null && connected) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window.attributes = window.attributes.apply {
                layoutInDisplayCutoutMode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
                } else {
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
                }
            }
        }
        onDispose {
            context.setFullScreen(restoreFullScreen)
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (window != null && cutoutMode != null) {
                window.attributes = window.attributes.apply {
                    layoutInDisplayCutoutMode = cutoutMode
                }
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { viewModel.cancelInput() }
    BackHandler {
        when {
            panel != null -> panel = null
            dockPanel != null -> dockPanel = null
            fullRemote -> {
                viewModel.cancelInput()
                fullRemote = false
            }
            pointerMode != PointerMode.POINTER -> pointerMode = PointerMode.POINTER
            else -> closeApp()
        }
    }

    if (panel != Panel.KEYBOARD) {
        PhysicalVolumeButtonsHandler(settings.physicalVolumeUpButtonAction, settings.physicalVolumeDownButtonAction, viewModel)
    }

    CompositionLocalProvider(LocalTrackpadButtonFeedback provides {
        if (options.haptics) haptics.click()
    }) {
        Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
            if (connected && !fullRemote && panel == null) {
                TrackpadSurface(settings, options, viewModel, pointerMode, Modifier.fillMaxSize())
            }

            Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    if (connected && fullRemote) {
                        RemoteScreen(
                            settings = settings,
                            options = options,
                            onKeyboard = { panel = Panel.KEYBOARD },
                            onShortcuts = { panel = Panel.SHORTCUTS },
                            remoteViewModel = viewModel,
                            modifier = Modifier.fillMaxSize().windowInsetsPadding(
                                WindowInsets.displayCutout.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                            )
                        )
                    }
                }

                TrackpadDock(
                    panel = dockPanel.takeIf { panel == null },
                    connected = connected,
                    hostName = connection.deviceName,
                    fullRemote = fullRemote,
                    pointerMode = pointerMode,
                    onToggleMode = { mode ->
                        pointerMode = if (pointerMode == mode) PointerMode.POINTER else mode
                    },
                    onConnection = {
                        if (connected) {
                            dockPanel = DockPanel.CONNECTION.takeUnless { dockPanel == it }
                        } else {
                            dockPanel = null
                            openConnections()
                        }
                    },
                    onPanel = { next ->
                        if (fullRemote) {
                            viewModel.cancelInput()
                            fullRemote = false
                            dockPanel = next
                        } else {
                            dockPanel = next.takeUnless { dockPanel == it }
                        }
                    },
                    onSettings = { panel = Panel.SETTINGS },
                    onDisconnect = {
                        dockPanel = null
                        viewModel.disconnectDevice()
                    },
                    onArrow = { key -> if (connected) viewModel.sendShortcut(0, key.usage) },
                    onClickMouse = { action -> if (connected) viewModel.sendMouseClick(action) },
                    onMedia = { usage -> if (connected) viewModel.sendConsumerAction(usage) },
                    onKeyboard = { if (connected) panel = Panel.KEYBOARD },
                    onFullRemote = {
                        if (connected) {
                            viewModel.cancelInput()
                            dockPanel = null
                            fullRemote = true
                        }
                    },
                    modifier = Modifier
                        .windowInsetsPadding(WindowInsets.navigationBarsIgnoringVisibility.only(WindowInsetsSides.Bottom))
                        .padding(horizontal = 8.dp, vertical = 16.dp)
                )
            }
        }

        if (connection.state == BluetoothHidDevice.STATE_DISCONNECTING) {
            LoadingDialog(
                title = "Disconnecting",
                message = connection.deviceName,
                buttonText = "Stop Bluetooth session",
                onButtonClick = { BluetoothHidService.stop(context) }
            )
        }

        when (panel) {
            Panel.KEYBOARD -> KeyboardModalBottomSheet(
                useAdvancedKeyboard = settings.useAdvancedKeyboard,
                keyboardLanguage = settings.keyboardLanguage,
                mustClearInputField = settings.mustClearInputField,
                sendKeyboardKeyReport = viewModel.sendKeyboardReport,
                sendTextReport = viewModel.sendTextReport,
                onShowKeyboardChanged = { if (!it) panel = null }
            )
            Panel.SHORTCUTS -> MacShortcuts(
                onDismiss = { panel = null },
                onShortcut = { viewModel.sendShortcut(it.modifiers, it.key) }
            )
            Panel.SETTINGS -> TrackpadSettings(
                options = options,
                onOptions = {
                    options = it
                    it.save(prefs)
                },
                onDismiss = { panel = null },
                onOpenAppSettings = {
                    panel = null
                    openAppSettings()
                }
            )
            null -> Unit
        }
    }
}
