package io.github.ckgresla.magictrackpad.ui.views.trackpad

import android.bluetooth.BluetoothHidDevice
import android.content.Context
import android.os.Build
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BluetoothDisabled
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.ckgresla.magictrackpad.common.extensions.getActivity
import io.github.ckgresla.magictrackpad.common.extensions.setFullScreen
import io.github.ckgresla.magictrackpad.common.utils.AppIcons
import io.github.ckgresla.magictrackpad.domain.entities.DeviceHidConnectionState
import io.github.ckgresla.magictrackpad.domain.entities.settings.RemoteSettings
import io.github.ckgresla.magictrackpad.presentation.services.BluetoothHidService
import io.github.ckgresla.magictrackpad.presentation.viewmodel.RemoteViewModel
import io.github.ckgresla.magictrackpad.ui.components.LoadingDialog
import io.github.ckgresla.magictrackpad.ui.screens.PhysicalVolumeButtonsHandler
import io.github.ckgresla.magictrackpad.ui.screens.KeyboardModalBottomSheet
import io.github.ckgresla.magictrackpad.ui.screens.RemoteScreen
import org.koin.androidx.compose.koinViewModel

private enum class Panel { KEYBOARD, CONTROLS, SETTINGS }

@Composable
internal fun TrackpadScreen(
    connection: DeviceHidConnectionState,
    closeApp: () -> Unit,
    openAppSettings: () -> Unit,
    restoreFullScreen: Boolean,
    viewModel: RemoteViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("trackpad", Context.MODE_PRIVATE) }
    val settings by viewModel.remoteSettingsFlow.collectAsStateWithLifecycle(RemoteSettings())
    var options by remember(prefs) { mutableStateOf(TrackpadOptions.read(prefs)) }
    var panel by rememberSaveable { mutableStateOf<Panel?>(null) }
    var legacyRemote by rememberSaveable { mutableStateOf(false) }
    val connected = connection.state == BluetoothHidDevice.STATE_CONNECTED

    if (legacyRemote) {
        RemoteScreen(
            bluetoothDeviceHidConnectionState = connection,
            closeApp = { legacyRemote = false },
            navigateToSettings = openAppSettings,
            remoteViewModel = viewModel
        )
        return
    }

    val window = context.getActivity()?.window
    DisposableEffect(window, connected, restoreFullScreen, options.dim) {
        val brightness = window?.attributes?.screenBrightness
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
                if (options.dim) screenBrightness = .10f
            }
        }
        onDispose {
            context.setFullScreen(restoreFullScreen)
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            if (window != null && brightness != null && cutoutMode != null) {
                window.attributes = window.attributes.apply {
                    screenBrightness = brightness
                    layoutInDisplayCutoutMode = cutoutMode
                }
            }
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_PAUSE) { viewModel.cancelInput() }
    BackHandler { if (panel != null) panel = null else closeApp() }

    if (panel != Panel.KEYBOARD) {
        PhysicalVolumeButtonsHandler(settings.physicalVolumeUpButtonAction, settings.physicalVolumeDownButtonAction, viewModel)
    }

    val colors = MaterialTheme.colorScheme
    val statusColor = if (colors.surface.luminance() < .3f) Color(0xFF95D7A7) else Color(0xFF4F8A67)
    Box(Modifier.fillMaxSize().background(colors.surface)) {
        if (connected && panel == null) {
            TrackpadSurface(settings, options, viewModel, Modifier.fillMaxSize())
        }

        Surface(
            modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = 10.dp, vertical = 12.dp),
            shape = RoundedCornerShape(28.dp),
            color = colors.surfaceContainer
        ) {
            Row(Modifier.padding(horizontal = 5.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.padding(start = 10.dp, end = 3.dp).size(6.dp).background(
                    if (connected) statusColor else colors.outline, CircleShape
                ))
                IconButton(onClick = { panel = Panel.KEYBOARD }, enabled = connected) {
                    Icon(AppIcons.Keyboard, contentDescription = "Keyboard and dictation")
                }
                IconButton(onClick = { panel = Panel.CONTROLS }, enabled = connected) {
                    Icon(AppIcons.RemoteControl, contentDescription = "Keyboard shortcuts and media controls")
                }
                IconButton(onClick = { panel = Panel.SETTINGS }) {
                    Icon(Icons.Rounded.Tune, contentDescription = "Trackpad settings")
                }
                IconButton(onClick = { viewModel.disconnectDevice() }, enabled = connected) {
                    Icon(Icons.Rounded.BluetoothDisabled, contentDescription = "Disconnect from ${connection.deviceName}")
                }
            }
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
        Panel.CONTROLS -> TrackpadControls(
            deviceName = connection.deviceName,
            onDismiss = { panel = null },
            onShortcut = { viewModel.sendShortcut(it.modifiers, it.key) },
            onConsumerAction = viewModel::sendConsumerAction,
            openLegacyRemote = {
                panel = null
                legacyRemote = true
            }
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
